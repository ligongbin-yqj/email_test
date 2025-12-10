package org.jeecg.modules.demo.erpWarning.erpWarningRule.controller;

import java.util.*;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.boot.starter.lock.annotation.JRepeat;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.mybatis.TenantContext;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.dto.ErpWarningRuleDTO;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.vo.ErpWarningRuleVO;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.entity.ErpWarningRule;
import org.jeecg.modules.demo.erpWarning.erpWarningRule.service.IErpWarningRuleService;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.entity.ErpWarningRuleRecipients;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.service.IErpWarningRuleRecipientsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: erp_warning_rule
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Api(tags="erp_warning_rule")
@RestController
@RequestMapping("/erpWarningRule/erpWarningRule")
@Slf4j
public class ErpWarningRuleController extends JeecgController<ErpWarningRule, IErpWarningRuleService> {
	@Autowired
	private IErpWarningRuleService erpWarningRuleService;
	 @Autowired
	private IErpWarningRuleRecipientsService erpWarningRuleRecipientsService;
	
	/**
	 * 分页列表查询
	 *
	 * @param erpWarningRule
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "erp_warning_rule-分页列表查询")
	@ApiOperation(value="erp_warning_rule-分页列表查询", notes="erp_warning_rule-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ErpWarningRule erpWarningRule,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		Page<ErpWarningRule> page = new Page<ErpWarningRule>(pageNo, pageSize);
		return erpWarningRuleService.queryPageList(page, erpWarningRule);
	}
	
	/**
	 *   添加
	 *
	 * @param erpWarningRule
	 * @return
	 */
	@AutoLog(value = "erp_warning_rule-添加")
	@ApiOperation(value="erp_warning_rule-添加", notes="erp_warning_rule-添加")
	@PostMapping(value = "/add")
	@JRepeat(lockKey = "erpWarningRuleAdd", lockTime = 3)
	public Result<?> add(@RequestBody ErpWarningRuleDTO erpWarningRule) {
		return erpWarningRuleService.add(erpWarningRule);

	}

	 /**
	  *   校验规则名称是否重复
	  *
	  * @param erpWarningRule
	  * @return
	  */
	 @AutoLog(value = "erp_warning_rule-校验规则名称是否重复")
	 @ApiOperation(value="erp_warning_rule-校验规则名称是否重复", notes="erp_warning_rule-校验规则名称是否重复")
	 @GetMapping(value = "/checkRuleName")
	 public Result<?> checkRuleName(@RequestParam(name="ruleName",required=true) String ruleName) {
		 return erpWarningRuleService.checkRuleName(ruleName);
	 }

	/**
	 *  编辑
	 *
	 * @param erpWarningRule
	 * @return
	 */
	@AutoLog(value = "erp_warning_rule-编辑")
	@ApiOperation(value="erp_warning_rule-编辑", notes="erp_warning_rule-编辑")
	@JRepeat(lockKey = "erpWarningRuleEdit", lockTime = 3)
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ErpWarningRuleDTO erpWarningRule) {
		return erpWarningRuleService.edit(erpWarningRule);
	}

	 /**
	  *  修改状态
	  *
	  * @param erpWarningRule
	  * @return
	  */
	 @AutoLog(value = "erp_warning_rule-修改状态")
	 @ApiOperation(value="erp_warning_rule-修改状态", notes="erp_warning_rule-修改状态")
	 @PutMapping(value = "/editStatus")
	 public Result<?> editStatus(ErpWarningRule erpWarningRule) {
		 erpWarningRuleService.updateById(erpWarningRule);
		 return Result.OK("编辑成功!");
	 }
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "erp_warning_rule-通过id删除")
	@ApiOperation(value="erp_warning_rule-通过id删除", notes="erp_warning_rule-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(StringUtils.isEmpty(id)) {
			return Result.error("参数不能为空");
		}
		return erpWarningRuleService.delete(id);
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "erp_warning_rule-批量删除")
	@ApiOperation(value="erp_warning_rule-批量删除", notes="erp_warning_rule-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if (StringUtils.isEmpty(ids)){
			return Result.error("参数不能为空");
		}
		return erpWarningRuleService.deleteBatch(ids);
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "erp_warning_rule-通过id查询")
	@ApiOperation(value="erp_warning_rule-通过id查询", notes="erp_warning_rule-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		if(StringUtils.isEmpty(id)) {
			return Result.error("参数id不能为空");
		}
		ErpWarningRule erpWarningRule = erpWarningRuleService.getById(id);
		if(erpWarningRule==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(erpWarningRule);
	}


}
