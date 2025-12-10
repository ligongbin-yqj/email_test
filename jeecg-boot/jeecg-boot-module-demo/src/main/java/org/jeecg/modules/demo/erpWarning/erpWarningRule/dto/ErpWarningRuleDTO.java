package org.jeecg.modules.demo.erpWarning.erpWarningRule.dto;

import lombok.Data;
import org.jeecg.modules.demo.erpWarning.erpRuleCondition.entity.ErpRuleCondition;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.entity.ErpWarningRule;

import java.util.List;

@Data
public class ErpWarningRuleDTO extends ErpWarningRule {

    // 条件列表
    private List<ErpRuleCondition> conditionList;

}
