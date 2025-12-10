package org.jeecg.modules.demo.feishu.categoryLabel.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lark.oapi.core.utils.Jsons;
import com.lark.oapi.event.EventDispatcher;

import com.lark.oapi.service.drive.DriveService;
import com.lark.oapi.service.drive.v1.model.P2FileBitableRecordChangedV1;
import com.lark.oapi.ws.Client;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.thirdapp.FeishuAppConfig;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.CategoryLabel;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.RecordFieldEnum;
import org.jeecg.modules.demo.feishu.categoryLabel.exception.AsycToFeishuException;
import org.jeecg.modules.demo.feishu.categoryLabel.exception.AsycToTableException;
import org.jeecg.modules.demo.feishu.categoryLabel.exception.EventException;
import org.jeecg.modules.demo.feishu.categoryLabel.exception.SceneUpdateException;
import org.jeecg.modules.demo.feishu.categoryLabel.mapper.CategoryLabelMapper;
import org.jeecg.modules.demo.feishu.categoryLabel.service.EventAsycService;
import org.jeecg.modules.demo.feishu.categoryLabel.service.ICategoryLabelService;
import org.jeecg.modules.demo.feishu.categoryLabel.service.ResultAsycService;
import org.jeecg.modules.demo.feishu.labelScene.entity.LabelScene;
import org.jeecg.modules.demo.feishu.labelScene.service.ILabelSceneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @Description: 标签类目表
 * @Author: jeecg-boot
 * @Date:   2025-06-23
 * @Version: V1.0
 */
@Slf4j
@Service
public class CategoryLabelServiceImpl extends ServiceImpl<CategoryLabelMapper, CategoryLabel> implements ICategoryLabelService, CommandLineRunner {

    @Autowired
    private FeishuAppConfig feishuAppConfig;
    @Autowired
    private ILabelSceneService labelSceneService;
    @Autowired
    private CategoryLabelMapper categoryLabelMapper;
    @Lazy
    @Autowired
    private EventAsycService eventAsycService;
    @Autowired
    private RedisTemplate<String , Object> redisTemplate;
    @Autowired
    private ResultAsycService resultAsycService;
    private long tokenExpireTime = 0;

    private final Map<String, String> tokenCache = new ConcurrentHashMap<>();
    @Override
    @Retryable(
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 32000, random = true),
            value = EventException.class
    )
    @Transactional(rollbackFor = AsycToFeishuException.class)
    public Result<?> getResultMaps() {
        OkHttpClient client = new OkHttpClient();
        try {
        String accessToken = null;
        try {
            accessToken = getAccessToken(feishuAppConfig);
        } catch (IOException e) {
            throw new AsycToFeishuException(e.getMessage());
        }
        if (org.apache.commons.lang3.StringUtils.isEmpty(accessToken)) {
                return null;
            }
            boolean hasMore = true;
            String pageToken = "";
            JSONArray jsonArray = new JSONArray();
            while (hasMore) {
                String url = "https://open.feishu.cn/open-apis/bitable/v1/apps/"
                        + feishuAppConfig.getAppToken() + "/tables/" + feishuAppConfig.getTableId() + "/records/search?page_size=500&page_token=";
                if (org.apache.commons.lang3.StringUtils.isNotBlank(pageToken)){
                    url+=pageToken;
                }
                Request request = new Request.Builder()
                        .url(url)
                        .post(RequestBody.create("{}", MediaType.parse("application/json")))
                        .addHeader("Authorization", "Bearer " + accessToken)
                        .build();
                JSONObject jsonResponse;
                try (Response response = client.newCall(request).execute()){
                    jsonResponse = JSON.parseObject(response.body().string());
                }catch (Exception e){
                    throw new AsycToFeishuException("分页获取飞书表格数据失败");
                }
                JSONObject data = jsonResponse.getJSONObject("data");
                hasMore = data.getBooleanValue("has_more");
                if (data.containsKey("page_token")) {
                    pageToken = data.getString("page_token");
                }
                JSONArray items = data.getJSONArray("items");
                if (items == null || items.isEmpty()) {
                    break;
                }
                jsonArray.addAll(items);
            }
            List<CategoryLabel> values = new ArrayList<>();
            List<CategoryLabel> updates = new ArrayList<>();
            //查询现存数据所有标签数据
            List<CategoryLabel> labels=this.list();
            List<String> recordids = labels.stream().map(CategoryLabel::getRecordId).collect(Collectors.toList());
            Map<String, String> idMap = labels.stream().collect(Collectors.toMap(CategoryLabel::getLablel, CategoryLabel::getId));
            Map<String, CategoryLabel> checks=new HashMap<>();
            List<String> labelNames=new ArrayList<>();
            for (int i = 0; i < jsonArray.size(); i++) {
                CategoryLabel categoryLabel = new CategoryLabel();
                JSONObject value = jsonArray.getJSONObject(i);
                String id = UUID.randomUUID().toString();
                String recordId = value.getString("record_id");
                JSONObject fields = value.getJSONObject("fields");
                categoryLabel.setId(id);
                categoryLabel.setRecordId(recordId);
                categoryLabel.setAsycStatus("1");
                categoryLabel.setAsycTime(new Date());
                buildCategoryLabel(fields, categoryLabel,values,updates,idMap,recordids,labelNames,checks,i);
            }
            List<CategoryLabel> total = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(values)) {
                total.addAll(values);
            }
            if (CollectionUtils.isNotEmpty(updates)) {
                total.addAll(updates);
            }
            List<String> collect = total.stream().map(CategoryLabel::getRecordId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(collect)){
                return Result.OK();
            }
            if (CollectionUtils.isNotEmpty(checks)){
                return Result.error("第 "+String.join(",",checks.keySet())+" 行标签重复，请检查文档数据");
            }
            List<CategoryLabel> updatesList = new ArrayList<>(updates);
            List<CategoryLabel> valuesList = new ArrayList<>(values);
            if (CollectionUtils.isNotEmpty(updatesList)){
                this.updateBatchById(updatesList);
            }
            if (CollectionUtils.isNotEmpty(valuesList)) {
                this.saveBatch(valuesList);
            }
            Collection<CategoryLabel> values1 = checks.values();
            List<CategoryLabel> objects = new ArrayList<>(values1);
            resultAsycService.resultUpdate(total,accessToken,true,null);
            resultAsycService.resultUpdate(objects,accessToken,false,null);
        } catch (Exception e) {
            log.error("同步飞书表格数据失败：---------------------------------------------"+e);
            throw new AsycToFeishuException("同步飞书表格数据失败");
        }
        return Result.OK("同步飞书表格数据成功");
    }

    @Override
    @Retryable(
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 32000, random = true),
            value = EventException.class
    )
    public void sceneUpdate(List<CategoryLabel> categoryLabels,String accessToken) {
        OkHttpClient client = new OkHttpClient();
        JSONObject param = new JSONObject();
        JSONArray records= new JSONArray();
        for (CategoryLabel categoryLabel : categoryLabels) {
            JSONObject record = new JSONObject();
            LambdaQueryWrapper<LabelScene> eq = Wrappers.<LabelScene>lambdaQuery()
                    .eq(LabelScene::getLalbel, categoryLabel.getCategory());
            LabelScene labelScene = labelSceneService.getOne(eq);
            if (labelScene == null) {
                return;
            }
            String recordId = categoryLabel.getRecordId();
            record.put("record_id", recordId);
            String scene = labelScene.getScene();
            List<String> scenes = Arrays.asList(scene.split(","));
            JSONObject fields = new JSONObject();
            fields.put(RecordFieldEnum.SCENE.getFieldName(), scenes);
            JSONObject link = new JSONObject();
            link.put("link", StringUtils.isBlank(categoryLabel.getVideoLink())?"    " :categoryLabel.getVideoLink());
            link.put("text", "");
            fields.put(RecordFieldEnum.VIDEO_LINK.getFieldName(), link);
            fields.put(RecordFieldEnum.CATEGORY.getFieldName(), categoryLabel.getCategory());
            fields.put(RecordFieldEnum.STATUS.getFieldName(), categoryLabel.getStatus());
            fields.put(RecordFieldEnum.LABEL_TYPE.getFieldName(), categoryLabel.getLabelType());
            fields.put(RecordFieldEnum.EXPERT_TYPES.getFieldName(), categoryLabel.getExpertTypes());
            fields.put(RecordFieldEnum.OTHERS.getFieldName(), categoryLabel.getOthers());
            fields.put(RecordFieldEnum.AUDIENCE_GROUP.getFieldName(), categoryLabel.getAudienceGroup());
            fields.put(RecordFieldEnum.SUITABLE_PRODUCT.getFieldName(), categoryLabel.getSuitableProduct());
            fields.put(RecordFieldEnum.BRAND.getFieldName(), categoryLabel.getBrand());
            fields.put(RecordFieldEnum.SORT_NUM.getFieldName(), categoryLabel.getSortNum());
            fields.put(RecordFieldEnum.LABEL.getFieldName(), categoryLabel.getLablel());
            fields.put(RecordFieldEnum.ASYC_STATUS.getFieldName(),"0".equals(categoryLabel.getAsycStatus())?"未同步":"已同步");
            fields.put(RecordFieldEnum.ASYC_TIME.getFieldName(), categoryLabel.getAsycTime());
            record.put("fields", fields);
            records.add(record);
        }
        param.put("records", records);
        String sceneUrl = "https://open.feishu.cn/open-apis/bitable/v1/apps/" + feishuAppConfig.getAppToken() + "/tables/" + feishuAppConfig.getTableId() + "/records/batch_update";
        String scenejson = param.toJSONString();
        Request scenerequest = new Request.Builder()
                .url(sceneUrl)
                .post(RequestBody.create(scenejson, MediaType.parse("application/json")))
                .addHeader("Authorization", "Bearer " + accessToken)
                .build();
        try (Response sceneresponse = client.newCall(scenerequest).execute()){
            if (sceneresponse.code()!=200){
                throw new RuntimeException("场景覆写接口调用失败");
            }
        }catch (Exception e) {
            log.error("场景覆写接口调用失败,{}", e.getMessage());
            throw new SceneUpdateException("场景覆写接口调用失败");
        }
    }


    @Recover
    public Result<?> handleToFeishuFailure(AsycToFeishuException ex) {
        log.error("飞书同步数据重试次数耗尽仍失败", ex);
        return Result.error("飞书同步数据失败");
    }

    /*@Override
    @Retryable(
            maxAttempts = 5,
            backoff = @Backoff(delay = 10000, multiplier = 2, maxDelay = 320000, random = true),
            value = AsycToTableException.class
    )
    @Transactional(rollbackFor = AsycToTableException.class)
    public Result<?> asycToTable() {
        try {
            //查询所有数据
            String accessToken = getAccessToken(feishuAppConfig);
            List<CategoryLabel> categoryLabels = this.list();
            JSONObject requestBody = new JSONObject();
            JSONArray records=new JSONArray();
            categoryLabels.forEach(categoryLabel -> {
                JSONObject record = buildRuqestBody(categoryLabel);
                records.add(record);
            });
            requestBody.put("records", records);
            OkHttpClient client = new OkHttpClient();
            String url = "https://open.feishu.cn/open-apis/bitable/v1/apps/"
                    + feishuAppConfig.getAppToken() + "/tables/" + feishuAppConfig.getTableId() + "/records/batch_update";
            Request request = new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(requestBody.toJSONString(), MediaType.parse("application/json")))
                    .addHeader("Authorization", "Bearer " + accessToken)
                    .build();
            Response response = client.newCall(request).execute();
            JSONObject jsonResponse = JSON.parseObject(response.body().string());
        }catch (Exception e){
            //retryService.addToRetryQueue(event);
            log.error("飞书同步数据失败,{}", e.getMessage());
            throw new AsycToTableException("重试失败");
        }
        return Result.OK("同步飞书表格数据成功");
    }*/

    private JSONObject buildRuqestBody(CategoryLabel categoryLabel) {
        JSONObject param = new JSONObject();
        JSONObject fields = new JSONObject();
        param.put("record_id", categoryLabel.getRecordId());
        LambdaQueryWrapper<LabelScene> eq = Wrappers.<LabelScene>lambdaQuery()
                .eq(LabelScene::getLalbel, categoryLabel.getCategory());
        LabelScene labelScene = labelSceneService.getOne(eq);
        String scene = labelScene.getScene();
        List<String> scenes = Arrays.asList(scene.split(","));
        fields.put(RecordFieldEnum.SCENE.getFieldName(), scenes);
        JSONObject link = new JSONObject();
        link.put("link", StringUtils.isBlank(categoryLabel.getVideoLink())?"    " :categoryLabel.getVideoLink());
        link.put("text", "");
        fields.put(RecordFieldEnum.VIDEO_LINK.getFieldName(), link);
        fields.put(RecordFieldEnum.CATEGORY.getFieldName(), categoryLabel.getCategory());
        fields.put(RecordFieldEnum.STATUS.getFieldName(), categoryLabel.getStatus());
        fields.put(RecordFieldEnum.LABEL_TYPE.getFieldName(), categoryLabel.getLabelType());
        fields.put(RecordFieldEnum.EXPERT_TYPES.getFieldName(), categoryLabel.getExpertTypes());
        fields.put(RecordFieldEnum.OTHERS.getFieldName(), categoryLabel.getOthers());
        fields.put(RecordFieldEnum.AUDIENCE_GROUP.getFieldName(), categoryLabel.getAudienceGroup());
        fields.put(RecordFieldEnum.SUITABLE_PRODUCT.getFieldName(), categoryLabel.getSuitableProduct());
        fields.put(RecordFieldEnum.BRAND.getFieldName(), categoryLabel.getBrand());
        fields.put(RecordFieldEnum.SORT_NUM.getFieldName(), categoryLabel.getSortNum());
        fields.put(RecordFieldEnum.LABEL.getFieldName(), categoryLabel.getLablel());
        fields.put(RecordFieldEnum.TABLE_ID.getFieldName(), categoryLabel.getId());
        param.put("fields", fields);
        return param;
    }

    @Recover
    public Result<?> handleProcessFailure(AsycToTableException ex) {
        log.error("飞书同步数据重试次数耗尽仍失败", ex);
        return Result.error("飞书同步数据失败");
    }

    private void buildCategoryLabel(JSONObject fields, CategoryLabel categoryLabel, List<CategoryLabel> values, List<CategoryLabel> updates,
                                    Map<String, String> idMap,List<String> recordids,List<String> labelNames,Map<String, CategoryLabel> checks,int i) {
        JSONArray sortNum = fields.getJSONArray(RecordFieldEnum.SORT_NUM.getFieldName());
        if (sortNum == null || sortNum.isEmpty()){
            categoryLabel.setSortNum(null);
        }else {
            String sortvalue = JSON.parseObject(sortNum.get(0).toString()).getString("text");
            categoryLabel.setSortNum(sortvalue);
        }
        JSONArray brand = fields.getJSONArray(RecordFieldEnum.BRAND.getFieldName());
        if (brand == null || brand.isEmpty()){
            categoryLabel.setBrand(null);
        }else {
            String brandvalue = JSON.parseObject(brand.get(0).toString()).getString("text");
            categoryLabel.setBrand(brandvalue);
        }
        JSONArray suitableProduct = fields.getJSONArray(RecordFieldEnum.SUITABLE_PRODUCT.getFieldName());
        if (suitableProduct == null || suitableProduct.isEmpty()){
            categoryLabel.setSuitableProduct(null);
        }else {
            String suitableProductvalue = JSON.parseObject(suitableProduct.get(0).toString()).getString("text");
            categoryLabel.setSuitableProduct(suitableProductvalue);
        }
        JSONArray audienceGroup = fields.getJSONArray(RecordFieldEnum.AUDIENCE_GROUP.getFieldName());
        if (audienceGroup == null || audienceGroup.isEmpty()){
            categoryLabel.setAudienceGroup(null);
        }else {
            String audienceGroupvalue = JSON.parseObject(audienceGroup.get(0).toString()).getString("text");
            categoryLabel.setAudienceGroup(audienceGroupvalue);
        }

        JSONArray labelType = fields.getJSONArray(RecordFieldEnum.LABEL_TYPE.getFieldName());
        if (labelType == null || labelType.isEmpty()){
            categoryLabel.setLabelType(null);
        }else {
            String labelTypevalue = JSON.parseObject(labelType.get(0).toString()).getString("text");
            categoryLabel.setLabelType(labelTypevalue);
        }
        JSONArray others = fields.getJSONArray(RecordFieldEnum.OTHERS.getFieldName());
        if (others == null || others.isEmpty()){
            categoryLabel.setOthers(null);
        }else {
            String othersvalue = JSON.parseObject(others.get(0).toString()).getString("text");
            categoryLabel.setOthers(othersvalue);
        }
        JSONArray expertTypes = fields.getJSONArray(RecordFieldEnum.EXPERT_TYPES.getFieldName());
        if (expertTypes == null || expertTypes.isEmpty()){
            categoryLabel.setExpertTypes(null);
        }else {
            String expertTypesvalue = JSON.parseObject(expertTypes.get(0).toString()).getString("text");
            categoryLabel.setExpertTypes(expertTypesvalue);
        }
        JSONArray scene = fields.getJSONArray(RecordFieldEnum.SCENE.getFieldName());
        if (scene == null || scene.isEmpty()){
            categoryLabel.setScene(null);
        }else {
            List<String> sceneList = new ArrayList<>();
            scene.forEach(item -> {
                sceneList.add(item.toString());
            });
            String scenevalue = String.join(",", sceneList);
            categoryLabel.setScene(scenevalue);
        }
        JSONObject videoLink = fields.getJSONObject(RecordFieldEnum.VIDEO_LINK.getFieldName());
        if (videoLink == null || videoLink.isEmpty()){
            categoryLabel.setVideoLink(null);
        }else {
            String videoLinkvalue = videoLink.getString("link");
            categoryLabel.setVideoLink(videoLinkvalue);
        }
        String category = fields.getString(RecordFieldEnum.CATEGORY.getFieldName());
        if (category == null || category.isEmpty()){
            categoryLabel.setCategory(null);
        }else {
            categoryLabel.setCategory(category);
        }
        String status = fields.getString(RecordFieldEnum.STATUS.getFieldName());
        if (status == null || status.isEmpty()){
            categoryLabel.setStatus(null);
        }else {
            categoryLabel.setStatus(status);
        }
        JSONArray label = fields.getJSONArray(RecordFieldEnum.LABEL.getFieldName());
        if (label == null || label.isEmpty()){
            categoryLabel.setLablel(null);
        }else {
            String labelvalue = JSON.parseObject(label.get(0).toString()).getString("text");
            categoryLabel.setLablel(labelvalue);
            if (labelNames.contains(labelvalue)){
                checks.put(String.valueOf(i+1),categoryLabel);
                return;
            }
            labelNames.add(labelvalue);
        }
        if (CollectionUtils.isNotEmpty(idMap)&&idMap.containsKey(categoryLabel.getLablel())){
            String categoryLabelId = idMap.get(categoryLabel.getLablel());
            categoryLabel.setId(categoryLabelId);
            updates.add(categoryLabel);
        }else if (recordids.contains(categoryLabel.getRecordId())){
            String categoryLabelId = idMap.get(categoryLabel.getLablel());
            categoryLabel.setId(categoryLabelId);
            updates.add(categoryLabel);
        } else {
            values.add(categoryLabel);
        }
    }


    /*public void syncToDatabase(P2FileBitableRecordChangedV1 event) throws IOException {
        ICategoryLabelService categoryLabelService = SpringContextHolder.getBean(ICategoryLabelService.class);
        FeishuAppConfig feishuAppConfig1 = SpringContextHolder.getBean(FeishuAppConfig.class);
        BitableTableRecordAction[] actionList = event.getEvent().getActionList();
        boolean isUpdate = true;
        List<String> recordids = new ArrayList<>();
        List<CategoryLabel> categoryLabels = new ArrayList<>();
        BitableTableRecordAction action = null;
        OkHttpClient client = new OkHttpClient();
        String accessToken = "";
        for (BitableTableRecordAction bitableTableRecordAction : actionList) {
            action = bitableTableRecordAction;
            String recordId = bitableTableRecordAction.getRecordId();
            if (!"record_edited".equals(bitableTableRecordAction.getAction())){
                isUpdate = false;
            }
            recordids.add(recordId);
        }
        JSONObject jsonBody = new JSONObject();
        jsonBody.put("record_ids", recordids);
        accessToken = getAccessToken(feishuAppConfig1);
        String url ="https://open.feishu.cn/open-apis/bitable/v1/apps/"+feishuAppConfig1.getAppToken()+"/tables/"+feishuAppConfig1.getTableId()+"/records/batch_get";
        String json = jsonBody.toJSONString();
        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(json, MediaType.parse("application/json")))
                .addHeader("Authorization", "Bearer " + accessToken)
                .build();
        Response response = client.newCall(request).execute();
        JSONObject jsonResponse = JSON.parseObject(response.body().string());
        jsonResponse = JSON.parseObject(jsonResponse.get("data").toString());
        JSONArray jsonArray = JSON.parseArray(jsonResponse.get("records").toString());
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject record = jsonArray.getJSONObject(i);
            String recordId = record.getString("record_id");
            LambdaQueryWrapper<CategoryLabel> eq = Wrappers.<CategoryLabel>lambdaQuery().eq(CategoryLabel::getRecordId, recordId);
            CategoryLabel categoryLabel = categoryLabelService.getOne(eq);
            JSONObject fields = record.getJSONObject("fields");
            categoryLabels.add(getCategoryLabels(categoryLabel,fields));
        }
        categoryLabelService.updateBatchById(categoryLabels);
    }*/

    // 注册事件 Register event
    private final EventDispatcher EVENT_HANDLER = EventDispatcher.newBuilder("", "")
            .onP2FileBitableRecordChangedV1(new DriveService.P2FileBitableRecordChangedV1Handler() {
                @Override
                public void handle(P2FileBitableRecordChangedV1 event) throws Exception {
                    log.info("接收到文件记录更新事件: {}", Jsons.DEFAULT.toJson(event.getEvent()));
                    //接收到文件字段更新事件后，根据所选的类目填充相应的场景数据
                    eventAsycService.asycForTable(event);
                }
            })
            .build();

    public CategoryLabel getCategoryLabels(CategoryLabel categoryLabel,JSONObject fields) {
        JSONArray sortNum = fields.getJSONArray(RecordFieldEnum.SORT_NUM.getFieldName());
        if (sortNum == null || sortNum.isEmpty()){
            categoryLabel.setSortNum(null);
        }else {
            String sortvalue = JSON.parseObject(sortNum.get(0).toString()).getString("text");
            categoryLabel.setSortNum(sortvalue);
        }
        JSONArray label = fields.getJSONArray(RecordFieldEnum.LABEL.getFieldName());
        if (label == null || label.isEmpty()){
            categoryLabel.setLablel(null);
        }else {
            //获取标签,判断标签是否已经存在
            String labelvalue = JSON.parseObject(label.get(0).toString()).getString("text");
            categoryLabel.setLablel(labelvalue);
        }
        JSONArray brand = fields.getJSONArray(RecordFieldEnum.BRAND.getFieldName());
        if (brand == null || brand.isEmpty()){
            categoryLabel.setBrand(null);
        }else {
            String brandvalue = JSON.parseObject(brand.get(0).toString()).getString("text");
            categoryLabel.setBrand(brandvalue);
        }
        JSONArray suitableProduct = fields.getJSONArray(RecordFieldEnum.SUITABLE_PRODUCT.getFieldName());
        if (suitableProduct == null || suitableProduct.isEmpty()){
            categoryLabel.setSuitableProduct(null);
        }else {
            String suitableProductvalue = JSON.parseObject(suitableProduct.get(0).toString()).getString("text");
            categoryLabel.setSuitableProduct(suitableProductvalue);
        }
        JSONArray audienceGroup = fields.getJSONArray(RecordFieldEnum.AUDIENCE_GROUP.getFieldName());
        if (audienceGroup == null || audienceGroup.isEmpty()){
            categoryLabel.setAudienceGroup(null);
        }else {
            String audienceGroupvalue = JSON.parseObject(audienceGroup.get(0).toString()).getString("text");
            categoryLabel.setAudienceGroup(audienceGroupvalue);
        }

        JSONArray labelType = fields.getJSONArray(RecordFieldEnum.LABEL_TYPE.getFieldName());
        if (labelType == null || labelType.isEmpty()){
            categoryLabel.setLabelType(null);
        }else {
            String labelTypevalue = JSON.parseObject(labelType.get(0).toString()).getString("text");
            categoryLabel.setLabelType(labelTypevalue);
        }
        JSONArray others = fields.getJSONArray(RecordFieldEnum.OTHERS.getFieldName());
        if (others == null || others.isEmpty()){
            categoryLabel.setOthers(null);
        }else {
            String othersvalue = JSON.parseObject(others.get(0).toString()).getString("text");
            categoryLabel.setOthers(othersvalue);
        }
        JSONArray expertTypes = fields.getJSONArray(RecordFieldEnum.EXPERT_TYPES.getFieldName());
        if (expertTypes == null || expertTypes.isEmpty()){
            categoryLabel.setExpertTypes(null);
        }else {
            String expertTypesvalue = JSON.parseObject(expertTypes.get(0).toString()).getString("text");
            categoryLabel.setExpertTypes(expertTypesvalue);
        }
        JSONArray scene = fields.getJSONArray(RecordFieldEnum.SCENE.getFieldName());
        if (scene == null || scene.isEmpty()){
            categoryLabel.setScene(null);
        }else {
            List<String> sceneList = new ArrayList<>();
            scene.forEach(item -> {
                sceneList.add(item.toString());
            });
            String scenevalue = String.join(",", sceneList);
            categoryLabel.setScene(scenevalue);
        }
        JSONObject videoLink = fields.getJSONObject(RecordFieldEnum.VIDEO_LINK.getFieldName());
        if (videoLink == null || videoLink.isEmpty()){
            categoryLabel.setVideoLink(null);
        }else {
            String videoLinkvalue = videoLink.getString("link");
            categoryLabel.setVideoLink(videoLinkvalue);
        }
        String category = fields.getString(RecordFieldEnum.CATEGORY.getFieldName());
        if (category == null || category.isEmpty()){
            categoryLabel.setCategory(null);
        }else {
            categoryLabel.setCategory(category);
        }
        String status = fields.getString(RecordFieldEnum.STATUS.getFieldName());
        if (status == null || status.isEmpty()){
            categoryLabel.setStatus(null);
        }else {
            categoryLabel.setStatus(status);
        }
        return categoryLabel;
    }

    public String getAccessToken(FeishuAppConfig feishuAppConfig) throws IOException {
        long now = System.currentTimeMillis();
        // 缓存有效则直接返回
        if (tokenCache.containsKey("access_token") && now < tokenExpireTime) {
            return tokenCache.get("access_token");
        }
        OkHttpClient client = new OkHttpClient();
        String json = String.format("{\"app_id\":\"%s\",\"app_secret\":\"%s\"}",
                feishuAppConfig.getAppId(), feishuAppConfig.getAppSecret());

        Request request = new Request.Builder()
                .url("https://open.feishu.cn/open-apis/auth/v3/tenant_access_token/internal/")
                .post(RequestBody.create(json, MediaType.parse("application/json")))
                .build();
        JSONObject jsonResponse;
        try (Response response = client.newCall(request).execute()) {
            jsonResponse = JSON.parseObject(response.body().string());
        }catch (Exception e) {
            log.error("获取飞书访问令牌失败,{}", e.getMessage());
            return null;
        }
        String tenantAccessToken = jsonResponse.getString("tenant_access_token");
        tokenCache.put("access_token", tenantAccessToken);
        tokenExpireTime = now + jsonResponse.getIntValue("expire") * 1000L;
        return tenantAccessToken;

    }
    @Override
    public void run(String... args) {
          Client client = new Client.Builder(feishuAppConfig.getAppId(), feishuAppConfig.getAppSecret())
                  .eventHandler(EVENT_HANDLER)
                  .build();
          client.start();
          //对配置的表格进行订阅
          eventAsycService.subscribeTable();
    }

    @Override
    public Result<?> queryByLabel(String label) {
        LambdaQueryWrapper<LabelScene> eq = Wrappers.<LabelScene>lambdaQuery()
                .eq(LabelScene::getLalbel, label);
        LabelScene one = labelSceneService.getOne(eq);
        List<String> scenes = new ArrayList<>();
        if (one!=null&& StringUtils.isNotBlank(one.getScene())){
            scenes = Arrays.asList(one.getScene().split(","));
        }
        return Result.OK(scenes);
    }

    @Override
    public void updateAsyc(CategoryLabel categoryLabel) {
        CategoryLabel oldData = this.getById(categoryLabel.getId());
        this.updateById(categoryLabel);
        /*String accessToken = null;
        try {
            accessToken = getAccessToken(feishuAppConfig);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        OkHttpClient client = new OkHttpClient();
            String recordId = oldData.getRecordId();
            List<String> scenes = Arrays.asList(categoryLabel.getScene().split(","));
            JSONObject param = new JSONObject();
            JSONObject fields = new JSONObject();
            fields.put(RecordFieldEnum.SCENE.getFieldName(), scenes);
            JSONObject link = new JSONObject();
            link.put("link", categoryLabel.getVideoLink());
            link.put("text", "");
            fields.put(RecordFieldEnum.VIDEO_LINK.getFieldName(), link);
            fields.put(RecordFieldEnum.CATEGORY.getFieldName(), categoryLabel.getCategory());
            fields.put(RecordFieldEnum.STATUS.getFieldName(), categoryLabel.getStatus());
            fields.put(RecordFieldEnum.LABEL_TYPE.getFieldName(), categoryLabel.getLabelType());
            fields.put(RecordFieldEnum.EXPERT_TYPES.getFieldName(), categoryLabel.getExpertTypes());
            fields.put(RecordFieldEnum.OTHERS.getFieldName(), categoryLabel.getOthers());
            fields.put(RecordFieldEnum.AUDIENCE_GROUP.getFieldName(), categoryLabel.getAudienceGroup());
            fields.put(RecordFieldEnum.SUITABLE_PRODUCT.getFieldName(), categoryLabel.getSuitableProduct());
            fields.put(RecordFieldEnum.BRAND.getFieldName(), categoryLabel.getBrand());
            fields.put(RecordFieldEnum.SORT_NUM.getFieldName(), categoryLabel.getSortNum());
            fields.put(RecordFieldEnum.LABEL.getFieldName(), categoryLabel.getLablel());
            param.put("fields", fields);

            String sceneUrl = "https://open.feishu.cn/open-apis/bitable/v1/apps/" + feishuAppConfig.getAppToken() + "/tables/" + feishuAppConfig.getTableId() + "/records/" + recordId;
            String scenejson = param.toJSONString();
            Request scenerequest = new Request.Builder()
                    .url(sceneUrl)
                    .put(RequestBody.create(scenejson, MediaType.parse("application/json")))
                    .addHeader("Authorization", "Bearer " + accessToken)
                    .build();
        try (Response response = client.newCall(scenerequest).execute()){
            String string = response.body().string();
        } catch (Exception e) {
            log.error("飞书同步数据失败,{}", e.getMessage());
        }*/
    }

    @Override
    public List<String> listLabels() {
        return categoryLabelMapper.listLabels();
    }
}
