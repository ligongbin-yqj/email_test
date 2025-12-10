package org.jeecg.modules.demo.erpWarning.erpWarningRule.vo;

import lombok.Data;
import org.jeecg.modules.demo.erpWarning.erpRuleCondition.entity.ErpRuleCondition;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.entity.ErpWarningRule;

import java.util.List;

@Data
public class ErpWarningRuleVO extends ErpWarningRule {
    // 产品名称
    private String productNames;
    // 接收人名称
    private String recientNames;
    // 规则条件
    private List<ErpRuleCondition> conditionList;
}
