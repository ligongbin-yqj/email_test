package org.jeecg.modules.demo.feishu.categoryLabel.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lark.oapi.service.drive.v1.model.BitableTableRecordAction;
import com.lark.oapi.service.drive.v1.model.BitableTableRecordActionField;
import com.lark.oapi.service.drive.v1.model.P2FileBitableRecordChangedV1;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.jeecg.config.thirdapp.FeishuAppConfig;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.CategoryLabel;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.RecordFieldEnum;
import org.jeecg.modules.demo.feishu.categoryLabel.exception.EventException;
import org.jeecg.modules.demo.feishu.categoryLabel.exception.SubscribeException;
import org.jeecg.modules.demo.feishu.categoryLabel.service.EventAsycService;
import org.jeecg.modules.demo.feishu.categoryLabel.service.ICategoryLabelService;
import org.jeecg.modules.demo.feishu.categoryLabel.service.ResultAsycService;
import org.jeecg.modules.demo.feishu.labelScene.service.ILabelSceneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class EventAsycServiceImpl implements EventAsycService {

    @Autowired
    private ICategoryLabelService categoryLabelService;
    @Autowired
    private ILabelSceneService labelSceneService;
    @Autowired
    private FeishuAppConfig feishuAppConfig;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private ResultAsycService resultAsycService;

    @Override
    @Retryable(
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 32000, random = true),
            value = EventException.class
    )
    @Transactional(rollbackFor = EventException.class)
    public void asycForTable(P2FileBitableRecordChangedV1 event) throws EventException {
        //校验幂等性
        String eventId = event.getHeader().getEventId();
        String eventKey = "incident:event:" + eventId;
        if (Boolean.FALSE.equals(redisTemplate.opsForValue().setIfAbsent(eventKey, "LOCK", 10, TimeUnit.MINUTES))) {
            return ;
        }
        BitableTableRecordAction[] actionList = event.getEvent().getActionList();
        boolean isUpdate = false;
        boolean issave = false;
        List<String> recordids = new ArrayList<>();
        List<CategoryLabel> categoryLabels = new ArrayList<>();
        List<CategoryLabel> results = new ArrayList<>();
        BitableTableRecordAction action = null;
        OkHttpClient client = new OkHttpClient();
        String accessToken = "";
        try {
            for (BitableTableRecordAction bitableTableRecordAction : actionList) {
                action = bitableTableRecordAction;
                String recordId = bitableTableRecordAction.getRecordId();
                if ("record_edited".equals(bitableTableRecordAction.getAction())){
                    isUpdate = true;
                }else if ("record_added".equals(bitableTableRecordAction.getAction())){
                    issave = true;
                }
                recordids.add(recordId);
            }
            if (isUpdate) {
                JSONObject jsonBody = new JSONObject();
                jsonBody.put("record_ids", recordids);
                accessToken = categoryLabelService.getAccessToken(feishuAppConfig);
                String url = "https://open.feishu.cn/open-apis/bitable/v1/apps/" + feishuAppConfig.getAppToken() + "/tables/" + feishuAppConfig.getTableId() + "/records/batch_get";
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
                    boolean needResult = false;
                    JSONObject record = jsonArray.getJSONObject(i);
                    String recordId = record.getString("record_id");
                    LambdaQueryWrapper<CategoryLabel> eq = Wrappers.<CategoryLabel>lambdaQuery().eq(CategoryLabel::getRecordId, recordId);
                    CategoryLabel categoryLabel = categoryLabelService.getOne(eq);
                    if (categoryLabel == null){
                        categoryLabel = new CategoryLabel();
                        categoryLabel.setRecordId(recordId);
                    }
                    JSONObject fields = record.getJSONObject("fields");
                    JSONArray label = fields.getJSONArray(RecordFieldEnum.LABEL.getFieldName());
                    if (label!=null&& !label.isEmpty()){
                        //获取标签,判断标签是否已经存在
                        String labelvalue = JSON.parseObject(label.get(0).toString()).getString("text");
                        LambdaQueryWrapper<CategoryLabel> wrapper = Wrappers.<CategoryLabel>lambdaQuery()
                                .eq(CategoryLabel::getLablel, labelvalue)
                                .ne(CategoryLabel::getId, categoryLabel.getId());
                        if (categoryLabelService.count(wrapper)>0){
                            needResult = true;
                        };
                    }
                    categoryLabel = categoryLabelService.getCategoryLabels(categoryLabel, fields);
                    if (needResult){
                        results.add(categoryLabel);
                    }else {
                        categoryLabels.add(categoryLabel);
                    }
                }
                categoryLabelService.updateBatchById(categoryLabels);
                resultAsycService.resultUpdate(results,accessToken,false,event);
                resultAsycService.resultUpdate(categoryLabels,accessToken,true,event);
            }
        }catch (Exception e) {
            log.error("飞书事件同步数据失败,{}", e.getMessage());
            throw new EventException("飞书事件同步数据失败");
        }finally {
            redisTemplate.delete(eventKey);
        }
        //进行场景的覆写,先判断是否是类目修改
        if (checkCategory(feishuAppConfig,action,accessToken)&&(isUpdate||issave)) {
            categoryLabelService.sceneUpdate(categoryLabels,accessToken);
        }
    }

    @Override
    @Retryable(
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 32000, random = true),
            value = SubscribeException.class
    )
    public void subscribeTable() {
        String accessToken = null;
        try {
            accessToken = categoryLabelService.getAccessToken(feishuAppConfig);
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url("https://open.feishu.cn/open-apis/drive/v1/files/"+feishuAppConfig.getAppToken()+"/subscribe?file_type=bitable")
                    .post(RequestBody.create("{}", MediaType.parse("application/json")))
                    .addHeader("Authorization", "Bearer " + accessToken)
                    .build();
            JSONObject jsonResponse;
            try (Response response = client.newCall(request).execute()) {
                jsonResponse = JSON.parseObject(response.body().string());
                if (jsonResponse.getInteger("code") != 0){
                    log.error("订阅失败,{}", jsonResponse.getString("msg"));
                    throw new SubscribeException("订阅失败");
                }
            }
            } catch (Exception e) {
                throw new SubscribeException(e.getMessage());
        }
    }


    private boolean checkCategory(FeishuAppConfig feishuAppConfig1, BitableTableRecordAction action,String accessToken) {
        boolean flag = false;
        try {
            String fielid = "";
            String afterCategory = "";
            String beforeCategory = "";
            OkHttpClient client = new OkHttpClient();
            String sceneUrl = "https://open.feishu.cn/open-apis/bitable/v1/apps/" + feishuAppConfig1.getAppToken() + "/tables/" + feishuAppConfig1.getTableId() + "/fields";
            Request scenerequest = new Request.Builder()
                    .url(sceneUrl)
                    .addHeader("Authorization", "Bearer " + accessToken)
                    .build();
            JSONObject jsonResponse;
            try (Response scenereponse = client.newCall(scenerequest).execute()){
                jsonResponse = JSON.parseObject(scenereponse.body().string());
            }
            JSONObject data = jsonResponse.getJSONObject("data");
            JSONArray jsonArray = data.getJSONArray("items");
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                if (jsonObject.getString("field_name").equals(RecordFieldEnum.CATEGORY.getFieldName())) {
                    fielid = jsonObject.getString("field_id");
                }
            }
            if (StringUtils.isNotBlank(fielid)){
                BitableTableRecordActionField[] afterValue = action.getAfterValue();
                BitableTableRecordActionField[] beforeValue = action.getBeforeValue();
                for (BitableTableRecordActionField bitableTableRecordActionField : afterValue) {
                    if (bitableTableRecordActionField.getFieldId().equals(fielid)) {
                        afterCategory = bitableTableRecordActionField.getFieldValue();
                    }
                }
                for (BitableTableRecordActionField bitableTableRecordActionField : beforeValue) {
                    if (bitableTableRecordActionField.getFieldId().equals(fielid)) {
                        beforeCategory = bitableTableRecordActionField.getFieldValue();
                    }
                }
                flag = !beforeCategory.equals(afterCategory);
            }
            return flag;
        } catch (Exception e) {
            log.error("获取飞书字段失败,{}", e.getMessage());
        }
        return flag;
    }

}
