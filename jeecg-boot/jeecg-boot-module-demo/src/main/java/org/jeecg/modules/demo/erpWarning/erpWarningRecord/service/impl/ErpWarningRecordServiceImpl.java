package org.jeecg.modules.demo.erpWarning.erpWarningRecord.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.util.DateUtils;
import org.jeecg.config.mybatis.TenantContext;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSku;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSkuVO;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.service.IAmzListingAsinSkuService;
import org.jeecg.modules.demo.erpWarning.amzListingFbaInventory.entity.AmzListingFbaInventory;
import org.jeecg.modules.demo.erpWarning.amzListingFbaInventory.service.IAmzListingFbaInventoryService;
import org.jeecg.modules.demo.erpWarning.erpRuleCondition.entity.ErpRuleCondition;
import org.jeecg.modules.demo.erpWarning.erpRuleCondition.service.IErpRuleConditionService;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecord;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecordDTO;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecordVO;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.mapper.ErpWarningRecordMapper;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.service.IErpWarningRecordService;
import org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.entity.ErpWarningRecordInfo;
import org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.service.IErpWarningRecordInfoService;
import org.jeecg.common.constant.ErpWarningConstant;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.entity.ErpWarningRule;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.service.IErpWarningRuleService;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleProducts.entity.ErpWarningRuleProducts;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleProducts.service.IErpWarningRuleProductsService;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.entity.InvSupplierInventory;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.service.IInvSupplierInventoryService;
import org.jeecg.modules.demo.erpWarning.wechatConfig.entity.WechatConfig;
import org.jeecg.modules.demo.erpWarning.wechatConfig.service.IWechatConfigService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: erp_warning_record
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
@Service
@Slf4j
public class ErpWarningRecordServiceImpl extends ServiceImpl<ErpWarningRecordMapper, ErpWarningRecord> implements IErpWarningRecordService {


    @Autowired
    private IErpWarningRuleService erpWarningRuleService;
    @Autowired
    private IErpRuleConditionService erpRuleConditionService;
    @Autowired
    private IErpWarningRuleProductsService erpWarningRuleProductsService;
    @Autowired
    private IAmzListingFbaInventoryService amzListingFbaInventoryService;
    @Autowired
    private IAmzListingAsinSkuService amzListingAsinSkuService;
    @Autowired
    private IInvSupplierInventoryService invSupplierInventoryService;
    @Autowired
    private IErpWarningRecordInfoService erpWarningRecordInfoService;
    @Autowired
    private IWechatConfigService wechatConfigService;
    @Autowired
    private ErpWarningRecordMapper erpWarningRecordMapper;

    private String tenant;

    public void executeEveryDay(String tenant) {
        this.tenant = tenant;
        log.info(" --- 库存预警定时任务调度开始 --- ");
        try {
            //获取所有预警规则
            LambdaQueryWrapper<ErpWarningRule> all = Wrappers.<ErpWarningRule>lambdaQuery()
                    .eq(ErpWarningRule::getStatus, "enable")
                    .eq(ErpWarningRule::getDelFlag, ErpWarningConstant.NOT_DELETED)
                    .eq(ErpWarningRule::getTenantId, tenant);
            List<ErpWarningRule> rules = erpWarningRuleService.list(all);
            rules.forEach(this::checkByRule);
        } catch (Exception e) {
            log.error("库存预警定时任务执行异常,{}---当前时间为,{}-----------------------------------", e, DateUtils.formatDateTime());
        }
        log.info(" --- 库存预警定时任务执行完毕 --- ");
    }

    @Override
    public Result<?> buildPageList(ErpWarningRecordDTO erpWarningRecord, Integer pageNo, Integer pageSize) {
        Page<ErpWarningRecord> page = new Page<ErpWarningRecord>(pageNo, pageSize);
        IPage<ErpWarningRecordVO> pageList =erpWarningRecordMapper.buildPageList(page, erpWarningRecord.getInventoryType(), erpWarningRecord.getStatus(),TenantContext.getTenant(),
                 erpWarningRecord.getProductInfoKey(), erpWarningRecord.getRuleName(), erpWarningRecord.getStartTime(), erpWarningRecord.getEndTime());
        List<ErpWarningRecordVO> vos = pageList.getRecords().stream().map(this::buildVO).collect(Collectors.toList());
        IPage<ErpWarningRecordVO> page1 = new Page<>(pageList.getCurrent(), pageList.getSize());
        page1.setRecords(vos);
        page1.setTotal(pageList.getTotal());
        return Result.OK(page1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> batchPocessed(String ids,String status) {
        if (org.apache.commons.lang3.StringUtils.isBlank(ids)){
            return Result.error("请选择要处理的数据");
        }
        List<String> list = Arrays.asList(ids.split(","));
        LambdaUpdateWrapper<ErpWarningRecord> processed = Wrappers.<ErpWarningRecord>lambdaUpdate().
                set(ErpWarningRecord::getStatus, status).
                in(ErpWarningRecord::getId, list);
        this.update(processed);
        LambdaUpdateWrapper<ErpWarningRecordInfo> eq = Wrappers.<ErpWarningRecordInfo>lambdaUpdate().
                set(ErpWarningRecordInfo::getStatus, status).
                in(ErpWarningRecordInfo::getRecordId, list);
        erpWarningRecordInfoService.update(eq);
        return Result.OK("处理成功");
    }

    @Override
    public ErpWarningRecordVO queryById(String id) {
        ErpWarningRecord byId = this.getById(id);
        ErpWarningRecordVO vo = new ErpWarningRecordVO();
        BeanUtils.copyProperties(byId, vo);
        if (ErpWarningConstant.LOCAL.equals(byId.getInventoryType())){
            InvSupplierInventory invSupplierInventory = invSupplierInventoryService.getById(byId.getProductInfoId());
            vo.setInvSupplierInventory(invSupplierInventory);
        }else if(ErpWarningConstant.AMAZON.equals(byId.getInventoryType())){
            AmzListingAsinSkuVO amzListingAsinSku =amzListingAsinSkuService.getdetail(byId.getProductInfoId());
            vo.setAmzListingAsinSku(amzListingAsinSku);
        }
        return vo;
        //return erpWarningRecordMapper.queryById(id,TenantContext.getTenant());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> edit(ErpWarningRecord erpWarningRecord) {
        this.updateById(erpWarningRecord);
        LambdaUpdateWrapper<ErpWarningRecordInfo> eq = Wrappers.<ErpWarningRecordInfo>lambdaUpdate()
                .set(ErpWarningRecordInfo::getStatus, erpWarningRecord.getStatus())
                .eq(ErpWarningRecordInfo::getRecordId, erpWarningRecord.getId())
                .eq(ErpWarningRecordInfo::getTenantId, TenantContext.getTenant());
        erpWarningRecordInfoService.update(eq);
        return Result.OK("编辑成功!");
    }

    private ErpWarningRecordVO buildVO(ErpWarningRecordVO vo) {
        String tenant = TenantContext.getTenant();
        LambdaQueryWrapper<ErpRuleCondition> conditonWrapper = Wrappers.<ErpRuleCondition>lambdaQuery()
                .eq(ErpRuleCondition::getRuleId, vo.getRuleId())
                .eq(ErpRuleCondition::getTenantId, tenant)
                .eq(ErpRuleCondition::getDelFlag, "0");
        List<ErpRuleCondition> conditions = erpRuleConditionService.list(conditonWrapper);
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < conditions.size(); i++) {
            ErpRuleCondition condition = conditions.get(i);
            if (i > 0){
                builder.append(",");
            }
            String conditionType = condition.getConditionType();
            if (ErpWarningConstant.GREATER_THAN.equals(conditionType)){
                builder.append(">");
            }else if(ErpWarningConstant.LESS_THAN.equals(conditionType)){
                builder.append("<");
            }
            builder.append(condition.getThresholdValue());
        }
        String conditionsStr = builder.toString();
        vo.setConditions(conditionsStr);
        List<ErpWarningRecordInfo> infos =erpWarningRecordInfoService.listByRecordId(vo.getId(),TenantContext.getTenant());
        vo.setInfos(infos);
        return vo;
    }

    private void checkByRule(ErpWarningRule rule) {
        String tenantId = this.tenant;
        //获取所有条件
        LambdaQueryWrapper<ErpRuleCondition> all = Wrappers.<ErpRuleCondition>lambdaQuery()
                .eq(ErpRuleCondition::getRuleId, rule.getId())
                .eq(ErpRuleCondition::getTenantId, tenantId)
                .eq(ErpRuleCondition::getDelFlag, ErpWarningConstant.NOT_DELETED);
        List<ErpRuleCondition> conditions = erpRuleConditionService.list(all);
        if (CollectionUtils.isEmpty(conditions)){
            return;
        }
        //获取所有产品
        LambdaQueryWrapper<ErpWarningRuleProducts> all1 = Wrappers.<ErpWarningRuleProducts>lambdaQuery()
                .eq(ErpWarningRuleProducts::getRuleId, rule.getId())
                .eq(ErpWarningRuleProducts::getTenantId, tenantId)
                .eq(ErpWarningRuleProducts::getDelFlag, ErpWarningConstant.NOT_DELETED);
        List<ErpWarningRuleProducts> products = erpWarningRuleProductsService.list(all1);
        if (CollectionUtils.isEmpty(products)){
            return;
        }
        for (ErpWarningRuleProducts product : products) {
            if ("0".equals(rule.getMetric())) {
                Integer initInventoryQuantity = 0;
                if (ErpWarningConstant.LOCAL.equals(product.getInventoryType())) {
                    InvSupplierInventory byId = invSupplierInventoryService.getById(product.getProductInfoId());
                    if (byId == null) {
                        continue;
                    }
                    initInventoryQuantity = byId.getInventoryQuantity();
                } else {
                    AmzListingAsinSku amzListingAsinSku = amzListingAsinSkuService.getById(product.getProductInfoId());
                    LambdaQueryWrapper<AmzListingFbaInventory> eq = Wrappers.<AmzListingFbaInventory>lambdaQuery()
                            .eq(AmzListingFbaInventory::getAsin, amzListingAsinSku.getAsin1())
                            .eq(AmzListingFbaInventory::getSellerSku, amzListingAsinSku.getSellerSku())
                            .eq(AmzListingFbaInventory::getTenantId, tenantId)
                            .eq(AmzListingFbaInventory::getIsLast, "1")
                            .eq(AmzListingFbaInventory::getMarketplaceId, amzListingAsinSku.getMarketplaceId())
                            .eq(AmzListingFbaInventory::getAmzSellerId, amzListingAsinSku.getAmzSellerId());
                    List<AmzListingFbaInventory> inventories = amzListingFbaInventoryService.list(eq);
                    if (CollectionUtils.isEmpty(inventories)) {
                        continue;
                    }
                    initInventoryQuantity = inventories.get(0).getFulfillableQuantity();
                }
                checkAndBuildWarningRecord(conditions, initInventoryQuantity, rule, product);
            }
        }
    }

    private void checkAndBuildWarningRecord(List<ErpRuleCondition> conditions,Integer initInventoryQuantity,ErpWarningRule rule, ErpWarningRuleProducts product) {
        String tenant = this.tenant;
        boolean flag = false;
        String description = null;
        String conditionId = null;
        for (ErpRuleCondition condition : conditions) {
            switch (condition.getConditionType()){
                case ErpWarningConstant.GREATER_THAN:
                    if (initInventoryQuantity>condition.getThresholdValue()){
                        description = "可用库存高于设定阈值"+condition.getThresholdValue()+"件";
                        conditionId = condition.getId();
                        flag = true;
                    }
                    break;
                case ErpWarningConstant.LESS_THAN:
                    if (initInventoryQuantity<condition.getThresholdValue()){
                        description = "可用库存低于设定阈值"+condition.getThresholdValue()+"件";
                        conditionId = condition.getId();
                        flag = true;
                    }
                    break;
            }
        }
        if (flag) {
            ErpWarningRecord erpWarningRecord = new ErpWarningRecord();
            long time = new Date().getTime();
            String code = "WR" + time;
            String randId = UUID.randomUUID().toString();
            erpWarningRecord.setId(randId);
            erpWarningRecord.setRecordId(code);
            erpWarningRecord.setRuleId(rule.getId());
            erpWarningRecord.setTriggerTime(new Date());
            erpWarningRecord.setInventoryType(rule.getInventoryType());
            erpWarningRecord.setProductInfoId(product.getProductInfoId());
            erpWarningRecord.setMetricValue(initInventoryQuantity);
            erpWarningRecord.setConditionId(conditionId);
            erpWarningRecord.setStatus(ErpWarningConstant.UNPROCESSED);
            erpWarningRecord.setRecipientId(rule.getRecipientId());
            erpWarningRecord.setDescription(description);
            erpWarningRecord.setTenantId(tenant);
            erpWarningRecord.setDelFlag(ErpWarningConstant.NOT_DELETED);
            this.save(erpWarningRecord);
            String[] list = rule.getRecipientId().split(",");
            for (String id : list) {
                WechatConfig wechatConfig = wechatConfigService.getById(id);
                ErpWarningRecordInfo erpWarningRecordInfo = new ErpWarningRecordInfo();
                erpWarningRecordInfo.setRecordId(randId);
                erpWarningRecordInfo.setRecientId(id);
                erpWarningRecordInfo.setRecientName(wechatConfig.getUserName());
                erpWarningRecordInfo.setTenantId(tenant);
                erpWarningRecordInfo.setDelFlag(ErpWarningConstant.NOT_DELETED);
                erpWarningRecordInfo.setStatus(ErpWarningConstant.UNPROCESSED);
                erpWarningRecordInfoService.save(erpWarningRecordInfo);
            }
        }
    }
}
