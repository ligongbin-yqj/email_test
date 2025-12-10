package org.jeecg.modules.demo.feishu.categoryLabel.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lark.oapi.service.drive.v1.model.BitableTableRecordAction;
import com.lark.oapi.service.drive.v1.model.BitableTableRecordActionField;
import com.lark.oapi.service.drive.v1.model.P2FileBitableRecordChangedV1;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.jeecg.config.thirdapp.FeishuAppConfig;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.CategoryLabel;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.RecordFieldEnum;
import org.jeecg.modules.demo.feishu.categoryLabel.exception.AsycToFeishuException;
import org.jeecg.modules.demo.feishu.categoryLabel.exception.ResultUpdateException;
import org.jeecg.modules.demo.feishu.categoryLabel.service.ResultAsycService;
import org.jeecg.modules.demo.feishu.labelScene.entity.LabelScene;
import org.jeecg.modules.demo.feishu.labelScene.service.ILabelSceneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import springfox.documentation.schema.JacksonJsonViewProvider;

import java.util.*;

@Slf4j
@Service
public class ResultAsycServiceImpl implements ResultAsycService {

    @Autowired
    private FeishuAppConfig feishuAppConfig;
    @Autowired
    private ILabelSceneService labelSceneService;
    private JacksonJsonViewProvider jacksonJsonViewProvider;

    @Async("AsycFeishuExecutor")
    @Override
    @Retryable(
            maxAttempts = 5,
            backoff = @Backoff(delay = 10000, multiplier = 2, maxDelay = 320000, random = true),
            value = ResultUpdateException.class
    )
    public void resultUpdate(List<CategoryLabel> results, String accessToken, boolean isScuess, P2FileBitableRecordChangedV1 event) {
        if (CollectionUtils.isEmpty(results)){
            return;
        }
        //校验是否只修改了同步状态和同步时间
        if (event!=null&&checkIsAsycStatus(event,accessToken)){
            return;
        }
        OkHttpClient client = new OkHttpClient();
        JSONObject param = new JSONObject();
        JSONArray records= new JSONArray();
        for (CategoryLabel categoryLabel : results) {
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
            fields.put(RecordFieldEnum.ASYC_STATUS.getFieldName(), isScuess?"已同步":"未同步");
            fields.put(RecordFieldEnum.ASYC_TIME.getFieldName(), new Date().getTime());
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
                throw new RuntimeException("返回同步状态接口调用失败");
            }
        }catch (Exception e) {
            log.error("返回同步状态接口调用失败,{}", e.getMessage());
            throw new ResultUpdateException("返回同步状态接口调用失败");
        }
    }

    private boolean checkIsAsycStatus(P2FileBitableRecordChangedV1 event,String accessToken) {
        BitableTableRecordAction[] actions = event.getEvent().getActionList();
        boolean flag = true;
        try {
            String asycStatus = "";
            String asycTime = "";
            OkHttpClient client = new OkHttpClient();
            String sceneUrl = "https://open.feishu.cn/open-apis/bitable/v1/apps/" + feishuAppConfig.getAppToken() + "/tables/" + feishuAppConfig.getTableId() + "/fields";
            Request scenerequest = new Request.Builder()
                    .url(sceneUrl)
                    .addHeader("Authorization", "Bearer " + accessToken)
                    .build();
            JSONObject jsonResponse;
            try (Response scenereponse = client.newCall(scenerequest).execute()){
                jsonResponse = JSON.parseObject(scenereponse.body().string());
            }
            ObjectMapper mapper = new ObjectMapper();
            JSONObject data = jsonResponse.getJSONObject("data");
            JSONArray jsonArray = data.getJSONArray("items");
            List<String> stringFieldIds = new ArrayList<>();
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                if (jsonObject.getString("field_name").equals(RecordFieldEnum.ASYC_STATUS.getFieldName())) {
                    asycStatus = jsonObject.getString("field_id");
                }
                if (jsonObject.getString("field_name").equals(RecordFieldEnum.ASYC_TIME.getFieldName())) {
                    asycTime = jsonObject.getString("field_id");
                }
                if (jsonObject.getString("field_name").equals(RecordFieldEnum.CATEGORY.getFieldName())
                ||jsonObject.getString("field_name").equals(RecordFieldEnum.STATUS.getFieldName())) {
                    stringFieldIds.add(jsonObject.getString("field_id"));
                }
            }
            for (BitableTableRecordAction action : actions) {
                BitableTableRecordActionField[] afterValue = action.getAfterValue();
                BitableTableRecordActionField[] beforeValue = action.getBeforeValue();
                if (afterValue.length!=beforeValue.length){
                    return false;
                }
                Map<String, String> baforeMap = new HashMap<>();
                for (BitableTableRecordActionField field : beforeValue) {
                    baforeMap.put(field.getFieldId(), field.getFieldValue());
                }
                for (BitableTableRecordActionField bitableTableRecordActionField : afterValue) {
                    if (bitableTableRecordActionField.getFieldId().equals(asycStatus) || bitableTableRecordActionField.getFieldId().equals(asycTime)) {
                        continue;
                    }
                    String after = bitableTableRecordActionField.getFieldValue();
                    String before = baforeMap.get(bitableTableRecordActionField.getFieldId());
                    if (stringFieldIds.contains(bitableTableRecordActionField.getFieldId())&&!after.equals(before)){
                        return false;
                    }else if (!stringFieldIds.contains(bitableTableRecordActionField.getFieldId())){
                        JsonNode node1 = mapper.readTree(after);
                        JsonNode node2 = mapper.readTree(before);
                        boolean isEqual = node1.equals(node2);
                        if (!isEqual){
                            return false;
                        }
                    }
                }
            }
            return flag;
        } catch (Exception e) {
            log.error("获取飞书字段失败,{}", e.getMessage());
        }
        return flag;
    }

    @Async("AsycFeishuExecutor")
    @Retryable(
            maxAttempts = 5,
            backoff = @Backoff(delay = 10000, multiplier = 2, maxDelay = 320000, random = true),
            value = AsycToFeishuException.class
    )
    public void processBackgroundTask(List<CategoryLabel> total,String accessToken) {
        try {
            OkHttpClient client = new OkHttpClient();
            JSONObject param = new JSONObject();
            JSONArray records= new JSONArray();
            for (CategoryLabel categoryLabel : total) {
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
                fields.put(RecordFieldEnum.ASYC_STATUS.getFieldName(), "0".equals(categoryLabel.getAsycStatus())?"未同步":"已同步");
                fields.put(RecordFieldEnum.ASYC_TIME.getFieldName(), categoryLabel.getAsycTime().getTime());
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
                    throw new RuntimeException("同步状态覆写接口调用失败");
                }
            }catch (Exception e) {
                log.error("同步状态覆写接口调用失败,{}", e.getMessage());
                throw new AsycToFeishuException("同步状态覆写接口调用失败");
            }
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            throw new AsycToFeishuException("同步状态重试失败");
        }
    }
}
