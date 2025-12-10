package org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.entity.ErpWarningRuleRecipients;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;
import java.util.Set;

/**
 * @Description: erp_warning_rule_recipients
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
@Mapper
public interface ErpWarningRuleRecipientsMapper extends BaseMapper<ErpWarningRuleRecipients> {

    Set<String> listForIds(List<String> list);
}
