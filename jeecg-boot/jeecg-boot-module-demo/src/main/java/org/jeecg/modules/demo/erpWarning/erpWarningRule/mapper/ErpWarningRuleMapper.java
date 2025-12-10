package org.jeecg.modules.demo.erpWarning.erpWarningRule.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.entity.ErpWarningRule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.vo.ErpWarningRuleVO;

/**
 * @Description: erp_warning_rule
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Mapper
public interface ErpWarningRuleMapper extends BaseMapper<ErpWarningRule> {

    IPage<ErpWarningRuleVO> listPage(Page<ErpWarningRule> page, @Param("ruleName") String ruleName, @Param("inventoryType") String inventoryType,
                                     @Param("status") String status, @Param("recipientId") String recipientId, @Param("tenant") String tenant);
}
