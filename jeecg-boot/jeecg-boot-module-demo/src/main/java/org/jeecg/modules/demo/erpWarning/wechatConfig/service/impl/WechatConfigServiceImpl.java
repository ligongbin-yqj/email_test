package org.jeecg.modules.demo.erpWarning.wechatConfig.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.mybatis.TenantContext;
import org.jeecg.common.constant.ErpWarningConstant;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.entity.ErpWarningRuleRecipients;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.mapper.ErpWarningRuleRecipientsMapper;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.service.IErpWarningRuleRecipientsService;
import org.jeecg.modules.demo.erpWarning.wechatConfig.service.IWechatConfigService;
import org.jeecg.modules.demo.erpWarning.wechatConfig.entity.WechatConfig;
import org.jeecg.modules.demo.erpWarning.wechatConfig.mapper.WechatConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * @Description: wechat_config
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Service
@Slf4j
public class WechatConfigServiceImpl extends ServiceImpl<WechatConfigMapper, WechatConfig> implements IWechatConfigService {

    @Autowired
    private IErpWarningRuleRecipientsService erpWarningRuleRecipientsService;
    @Autowired
    private ErpWarningRuleRecipientsMapper erpWarningRuleRecipientsMapper;

    @Override
    public Result<?> deleteById(String id) {
        //如果改接收人已经关联了预警规则,则不能删除
        LambdaQueryWrapper<ErpWarningRuleRecipients> eq = Wrappers.<ErpWarningRuleRecipients>lambdaQuery()
                .eq(ErpWarningRuleRecipients::getTenantId, TenantContext.getTenant())
                .eq(ErpWarningRuleRecipients::getRecipientId, id)
                .eq(ErpWarningRuleRecipients::getDelFlag, ErpWarningConstant.NOT_DELETED);
        if(erpWarningRuleRecipientsService.count(eq)>0){
            return Result.error("该接收人已经关联了预警规则,请先解除关联关系!");
        }
        LambdaUpdateWrapper<WechatConfig> updateWrapper = Wrappers.<WechatConfig>lambdaUpdate()
                .set(WechatConfig::getDelFlag, ErpWarningConstant.DELETED)
                .eq(WechatConfig::getId, id);
        this.update(updateWrapper);
        return Result.OK("删除成功!");
    }

    @Override
    public Result<?> deleteBatch(String ids) {
        List<String> list = Arrays.asList(ids.split(","));
        Set<String> names=erpWarningRuleRecipientsMapper.listForIds(list);
        if (!names.isEmpty()){
            return Result.error("接收人  "+String.join(",",names)+"  已经关联了预警规则,请先解除关联关系!");
        }
        LambdaUpdateWrapper<WechatConfig> in = Wrappers.<WechatConfig>lambdaUpdate()
                .set(WechatConfig::getDelFlag, ErpWarningConstant.DELETED)
                .in(WechatConfig::getId, list);
        this.update(in);
        return Result.OK("批量删除成功!");
    }
}
