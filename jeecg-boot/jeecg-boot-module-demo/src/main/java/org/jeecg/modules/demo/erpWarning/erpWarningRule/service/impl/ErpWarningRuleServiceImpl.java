package org.jeecg.modules.demo.erpWarning.erpWarningRule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.mybatis.TenantContext;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.service.IAmzListingAsinSkuService;
import org.jeecg.modules.demo.erpWarning.erpRuleCondition.entity.ErpRuleCondition;
import org.jeecg.modules.demo.erpWarning.erpRuleCondition.service.IErpRuleConditionService;
import org.jeecg.common.constant.ErpWarningConstant;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.dto.ErpWarningRuleDTO;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.vo.ErpWarningRuleVO;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.entity.ErpWarningRule;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.mapper.ErpWarningRuleMapper;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.service.IErpWarningRuleService;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleProducts.entity.ErpWarningRuleProducts;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleProducts.service.IErpWarningRuleProductsService;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.entity.ErpWarningRuleRecipients;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.service.IErpWarningRuleRecipientsService;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.entity.InvSupplierInventory;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.service.IInvSupplierInventoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: erp_warning_rule
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Service
public class ErpWarningRuleServiceImpl extends ServiceImpl<ErpWarningRuleMapper, ErpWarningRule> implements IErpWarningRuleService {
    @Autowired
    private IErpRuleConditionService erpRuleConditionService;
    @Autowired
    private ErpWarningRuleMapper erpWarningRuleMapper;
    @Autowired
    private IAmzListingAsinSkuService amzListingAsinSkuService;
    @Autowired
    private IErpWarningRuleProductsService erpWarningRuleProductsService;
    @Autowired
    private IErpWarningRuleRecipientsService erpWarningRuleRecipientsService;
    @Autowired
    private IInvSupplierInventoryService invSupplierInventoryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> add(ErpWarningRuleDTO erpWarningRule) {
        //校验规则条件
        List<ErpRuleCondition> conditionList = erpWarningRule.getConditionList();
        if (CollectionUtils.isEmpty(conditionList)){
            return Result.error("请添加规则条件");
        }
        if (conditionList.size() > 2){
            return Result.error("不能同时存在两条及以上大于或者小于的规则条件");
        }
        Set<String> collect = conditionList.stream().map(ErpRuleCondition::getConditionType).collect(Collectors.toSet());
        if (conditionList.size()>1&&collect.size() == 1){
            return Result.error("不能同时存在两条及以上大于或者小于的规则条件");
        }
        //校验产品是否已经关联规则
        String products = erpWarningRule.getProducts();
        String contextTenantId = TenantContext.getTenant();
        if (StringUtils.isBlank(products)) {
            return Result.error("请选择产品");
        }
        List<String> list = Arrays.asList(products.split(","));
        LambdaQueryWrapper<ErpWarningRuleProducts> eq1 = Wrappers.<ErpWarningRuleProducts>lambdaQuery()
                .eq(ErpWarningRuleProducts::getTenantId, contextTenantId)
                .in(ErpWarningRuleProducts::getProductInfoId, list)
                .eq(ErpWarningRuleProducts::getDelFlag, "0");
        List<ErpWarningRuleProducts> erpWarningRuleProducts = erpWarningRuleProductsService.list(eq1);
        if (CollectionUtils.isNotEmpty(erpWarningRuleProducts)) {
            return Result.error("选择的产品已经关联了规则");
        }
        ErpWarningRule rule = new ErpWarningRule();
        BeanUtils.copyProperties(erpWarningRule, rule);
        rule.setTenantId(contextTenantId);
        rule.setDelFlag(0);
        String ruleId = UUID.randomUUID().toString();
        rule.setId(ruleId);
        this.save(rule);
        conditionList.forEach(condition -> {
            condition.setRuleId(ruleId);
            condition.setTenantId(contextTenantId);
            condition.setDelFlag(0);
        });
        erpRuleConditionService.saveBatch(conditionList);
        String recipientId = erpWarningRule.getRecipientId();
        if (StringUtils.isNotBlank(recipientId)){
            List<ErpWarningRuleRecipients> recipients = new ArrayList<>();
            String[] list1 = recipientId.split(",");
            for (String id : list1) {
                ErpWarningRuleRecipients recipient = new ErpWarningRuleRecipients();
                recipient.setRuleId(ruleId);
                recipient.setRecipientId(id);
                recipient.setTenantId(contextTenantId);
                recipient.setDelFlag(0);
                recipients.add(recipient);
            }
            erpWarningRuleRecipientsService.saveBatch(recipients);
        }
        List<ErpWarningRuleProducts> erpWarningRuleProductsList = new ArrayList<>();
        for (String productId : list) {
            ErpWarningRuleProducts erpWarningRuleProduct = new ErpWarningRuleProducts();
            erpWarningRuleProduct.setRuleId(ruleId);
            erpWarningRuleProduct.setProductInfoId(productId);
            erpWarningRuleProduct.setInventoryType(erpWarningRule.getInventoryType());
            erpWarningRuleProduct.setTenantId(contextTenantId);
            erpWarningRuleProduct.setDelFlag(0);
            erpWarningRuleProductsList.add(erpWarningRuleProduct);
        }
        erpWarningRuleProductsService.saveBatch(erpWarningRuleProductsList);
        return Result.OK("添加成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> edit(ErpWarningRuleDTO erpWarningRule) {
        //校验产品是否已经关联规则
        String products = erpWarningRule.getProducts();
        String contextTenantId = TenantContext.getTenant();
        if (StringUtils.isBlank(products)) {
            return Result.error("请选择产品");
        }
        List<String> list = Arrays.asList(products.split(","));
        LambdaQueryWrapper<ErpWarningRuleProducts> eq1 = Wrappers.<ErpWarningRuleProducts>lambdaQuery()
                .eq(ErpWarningRuleProducts::getTenantId, contextTenantId)
                .in(ErpWarningRuleProducts::getProductInfoId, list)
                .eq(ErpWarningRuleProducts::getDelFlag, ErpWarningConstant.NOT_DELETED);
        List<ErpWarningRuleProducts> erpWarningRuleProducts = erpWarningRuleProductsService.list(eq1);
        if (CollectionUtils.isNotEmpty(erpWarningRuleProducts)) {
            return Result.error("选择的产品已经关联了规则");
        }
        LambdaQueryWrapper<ErpRuleCondition> delete = Wrappers.<ErpRuleCondition>lambdaQuery()
                .eq(ErpRuleCondition::getRuleId, erpWarningRule.getId())
                .eq(ErpRuleCondition::getTenantId, contextTenantId);
        erpRuleConditionService.remove(delete);
        List<ErpRuleCondition> conditionList = erpWarningRule.getConditionList();
        conditionList.forEach(condition -> {
            condition.setRuleId(erpWarningRule.getId());
            condition.setTenantId(contextTenantId);
            condition.setDelFlag(ErpWarningConstant.NOT_DELETED);
        });
        erpRuleConditionService.saveBatch(conditionList);
        String recipientId = erpWarningRule.getRecipientId();
        if (StringUtils.isNotBlank(recipientId)){
            LambdaQueryWrapper<ErpWarningRuleRecipients> delete1 = Wrappers.<ErpWarningRuleRecipients>lambdaQuery()
                    .eq(ErpWarningRuleRecipients::getRuleId, erpWarningRule.getId())
                    .eq(ErpWarningRuleRecipients::getTenantId, contextTenantId);
            erpWarningRuleRecipientsService.remove(delete1);
            List<ErpWarningRuleRecipients> recipients = new ArrayList<>();
            String[] list1 = recipientId.split(",");
            for (String id : list1) {
                ErpWarningRuleRecipients recipient = new ErpWarningRuleRecipients();
                recipient.setRuleId(erpWarningRule.getId());
                recipient.setRecipientId(id);
                recipient.setTenantId(contextTenantId);
                recipient.setDelFlag(ErpWarningConstant.NOT_DELETED);
                recipients.add(recipient);
            }
            erpWarningRuleRecipientsService.saveBatch(recipients);
        }
        List<ErpWarningRuleProducts> erpWarningRuleProductsList = new ArrayList<>();
        LambdaQueryWrapper<ErpWarningRuleProducts> delete2 = Wrappers.<ErpWarningRuleProducts>lambdaQuery()
                .eq(ErpWarningRuleProducts::getRuleId, erpWarningRule.getId())
                .eq(ErpWarningRuleProducts::getTenantId, contextTenantId);
        erpWarningRuleProductsService.remove(delete2);
        for (String productId : list) {
            ErpWarningRuleProducts erpWarningRuleProduct = new ErpWarningRuleProducts();
            erpWarningRuleProduct.setRuleId(erpWarningRule.getId());
            erpWarningRuleProduct.setProductInfoId(productId);
            erpWarningRuleProduct.setInventoryType(erpWarningRule.getInventoryType());
            erpWarningRuleProduct.setTenantId(contextTenantId);
            erpWarningRuleProduct.setDelFlag(ErpWarningConstant.NOT_DELETED);
            erpWarningRuleProductsList.add(erpWarningRuleProduct);
        }
        erpWarningRuleProductsService.saveBatch(erpWarningRuleProductsList);
        this.updateById(erpWarningRule);
        return Result.OK("编辑成功");
    }

    @Override
    public Result<?> delete(String id) {
        ErpWarningRule byId = this.getById(id);
        if (ErpWarningConstant.ENABLED.equals(byId.getStatus())){
            return Result.error("规则已启用，不能删除");
        }
        String contextTenantId = TenantContext.getTenant();
        LambdaUpdateWrapper<ErpRuleCondition> delete = Wrappers.<ErpRuleCondition>lambdaUpdate()
                .set(ErpRuleCondition::getDelFlag, ErpWarningConstant.DELETED)
                .eq(ErpRuleCondition::getRuleId, id)
                .eq(ErpRuleCondition::getTenantId, contextTenantId);
        erpRuleConditionService.update(delete);
        LambdaUpdateWrapper<ErpWarningRuleRecipients> delete1 = Wrappers.<ErpWarningRuleRecipients>lambdaUpdate()
                .set(ErpWarningRuleRecipients::getDelFlag, ErpWarningConstant.DELETED)
                .eq(ErpWarningRuleRecipients::getRuleId, id)
                .eq(ErpWarningRuleRecipients::getTenantId, contextTenantId);
        erpWarningRuleRecipientsService.update(delete1);
        LambdaUpdateWrapper<ErpWarningRuleProducts> delete2 = Wrappers.<ErpWarningRuleProducts>lambdaUpdate()
                .set(ErpWarningRuleProducts::getDelFlag, ErpWarningConstant.DELETED)
                .eq(ErpWarningRuleProducts::getRuleId, id)
                .eq(ErpWarningRuleProducts::getTenantId, contextTenantId);
        erpWarningRuleProductsService.update(delete2);
        LambdaUpdateWrapper<ErpWarningRule> set = Wrappers.<ErpWarningRule>lambdaUpdate()
                .eq(ErpWarningRule::getTenantId, contextTenantId)
                .eq(ErpWarningRule::getId, id)
                .set(ErpWarningRule::getDelFlag, ErpWarningConstant.DELETED);
        this.update(set);
        return Result.OK("删除成功!");
    }

    @Override
    public Result<?> queryPageList(Page<ErpWarningRule> page, ErpWarningRule erpWarningRule) {
        IPage<ErpWarningRuleVO> pageList =erpWarningRuleMapper.listPage(page, erpWarningRule.getRuleName(),
                erpWarningRule.getInventoryType(), erpWarningRule.getStatus(),erpWarningRule.getCreateBy(),TenantContext.getTenant());
        buildVO(pageList);
        return Result.OK(pageList);
    }

    @Override
    public Result<?> deleteBatch(String ids) {
        List<String> list = Arrays.asList(ids.split(","));
        LambdaQueryWrapper<ErpWarningRule> queryWrapper = Wrappers.<ErpWarningRule>lambdaQuery()
                .in(ErpWarningRule::getId, list)
                .eq(ErpWarningRule::getStatus, ErpWarningConstant.ENABLED)
                .eq(ErpWarningRule::getTenantId, TenantContext.getTenant());
        if (this.count(queryWrapper)>0){
            return Result.error("规则已启用，不能删除");
        };
        String contextTenantId = TenantContext.getTenant();
        LambdaUpdateWrapper<ErpRuleCondition> delete = Wrappers.<ErpRuleCondition>lambdaUpdate()
                .set(ErpRuleCondition::getDelFlag, ErpWarningConstant.DELETED)
                .in(ErpRuleCondition::getRuleId, list)
                .eq(ErpRuleCondition::getTenantId, contextTenantId);
        erpRuleConditionService.update(delete);
        LambdaUpdateWrapper<ErpWarningRuleRecipients> delete1 = Wrappers.<ErpWarningRuleRecipients>lambdaUpdate()
                .set(ErpWarningRuleRecipients::getDelFlag, ErpWarningConstant.DELETED)
                .in(ErpWarningRuleRecipients::getRuleId, list)
                .eq(ErpWarningRuleRecipients::getTenantId, contextTenantId);
        erpWarningRuleRecipientsService.update(delete1);
        LambdaUpdateWrapper<ErpWarningRuleProducts> delete2 = Wrappers.<ErpWarningRuleProducts>lambdaUpdate()
                .set(ErpWarningRuleProducts::getDelFlag, ErpWarningConstant.DELETED)
                .in(ErpWarningRuleProducts::getRuleId, list)
                .eq(ErpWarningRuleProducts::getTenantId, contextTenantId);
        erpWarningRuleProductsService.update(delete2);
        LambdaUpdateWrapper<ErpWarningRule> set = Wrappers.<ErpWarningRule>lambdaUpdate()
                .eq(ErpWarningRule::getTenantId, contextTenantId)
                .in(ErpWarningRule::getId, list)
                .set(ErpWarningRule::getDelFlag, ErpWarningConstant.DELETED);
        this.update(set);
        return Result.OK("批量删除成功!");
    }

    @Override
    public Result<?> checkRuleName(String ruleName) {
        if(this.count(Wrappers.<ErpWarningRule>lambdaQuery()
                .eq(ErpWarningRule::getRuleName, ruleName)
                .eq(ErpWarningRule::getDelFlag, ErpWarningConstant.NOT_DELETED)
                .eq(ErpWarningRule::getTenantId, TenantContext.getTenant())) > 0){
            return Result.error("规则名称重复");
        }
        return Result.OK();
    }

    @Override
    public void buildVO(IPage<ErpWarningRuleVO> pageList) {
        List<ErpWarningRuleVO> records = pageList.getRecords();
        for (ErpWarningRuleVO record : records) {
            String products = record.getProducts();
            if(StringUtils.isNotBlank(products)){
                List<String> list = Arrays.asList(products.split(","));
                List<String> names =new ArrayList<>();
                if (ErpWarningConstant.AMAZON.equals(record.getInventoryType())) {
                    names =amzListingAsinSkuService.selectNames(list);
                }else {
                    List<InvSupplierInventory> invSupplierInventories = invSupplierInventoryService.listByIds(list);
                    names = invSupplierInventories.stream().map(InvSupplierInventory::getSkuName).collect(Collectors.toList());
                }
                if (CollectionUtils.isNotEmpty(names)) {
                    record.setProductNames(String.join(",", names));
                }
            }
            record.setConditionList(erpRuleConditionService.list(Wrappers.<ErpRuleCondition>lambdaQuery()
                    .eq(ErpRuleCondition::getRuleId, record.getId())
                    .eq(ErpRuleCondition::getDelFlag, ErpWarningConstant.NOT_DELETED)
                    .eq(ErpRuleCondition::getTenantId, TenantContext.getTenant())));
        }
        pageList.setRecords(records);
    }

}
