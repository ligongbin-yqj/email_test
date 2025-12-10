package org.jeecg.modules.demo.erpWarning.erpWarningRule.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.dto.ErpWarningRuleDTO;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.vo.ErpWarningRuleVO;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.entity.ErpWarningRule;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: erp_warning_rule
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
public interface IErpWarningRuleService extends IService<ErpWarningRule> {

    Result<?> add(ErpWarningRuleDTO erpWarningRule);

    Result<?> checkRuleName(String ruleName);

    void buildVO(IPage<ErpWarningRuleVO> pageList);

    Result<?> edit(ErpWarningRuleDTO erpWarningRule);

    Result<?> delete(String id);

    Result<?> queryPageList(Page<ErpWarningRule> page, ErpWarningRule erpWarningRule);

    Result<?> deleteBatch(String ids);
}
