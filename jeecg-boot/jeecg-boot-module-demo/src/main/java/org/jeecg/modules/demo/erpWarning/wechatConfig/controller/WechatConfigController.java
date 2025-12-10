package org.jeecg.modules.demo.erpWarning.wechatConfig.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.boot.starter.lock.annotation.JRepeat;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.config.mybatis.TenantContext;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.entity.ErpWarningRuleRecipients;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleRecipients.service.IErpWarningRuleRecipientsService;
import org.jeecg.modules.demo.erpWarning.wechatConfig.entity.WechatConfig;
import org.jeecg.modules.demo.erpWarning.wechatConfig.service.IWechatConfigService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: wechat_config
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Api(tags="wechat_config")
@RestController
@RequestMapping("/wechatConfig/wechatConfig")
@Slf4j
public class WechatConfigController extends JeecgController<WechatConfig, IWechatConfigService> {
	@Autowired
	private IWechatConfigService wechatConfigService;
	
	/**
	 * 分页列表查询
	 *
	 * @param wechatConfig
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "wechat_config-分页列表查询")
	@ApiOperation(value="wechat_config-分页列表查询", notes="wechat_config-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(WechatConfig wechatConfig,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<WechatConfig> queryWrapper = QueryGenerator.initQueryWrapper(wechatConfig, req.getParameterMap());
		Page<WechatConfig> page = new Page<WechatConfig>(pageNo, pageSize);
		IPage<WechatConfig> pageList = wechatConfigService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 @AutoLog(value = "wechat_config-列表查询")
	 @ApiOperation(value="wechat_config-列表查询", notes="wechat_config-列表查询")
	 @GetMapping(value = "/listConfig")
	 public Result<?> listConfig() {
		 LambdaQueryWrapper<WechatConfig> eq = Wrappers.<WechatConfig>lambdaQuery()
				 .eq(WechatConfig::getDelFlag, 0);
		 List<WechatConfig> pageList = wechatConfigService.list(eq);
		 return Result.OK(pageList);
	 }

	/**
	 *   添加
	 *
	 * @param wechatConfig
	 * @return
	 */
	@AutoLog(value = "wechat_config-添加")
	@ApiOperation(value="wechat_config-添加", notes="wechat_config-添加")
	@JRepeat(lockKey = "wechatConfigAdd", lockTime = 3)
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody WechatConfig wechatConfig) {
		wechatConfig.setDelFlag(0);
		wechatConfigService.save(wechatConfig);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param wechatConfig
	 * @return
	 */
	@AutoLog(value = "wechat_config-编辑")
	@ApiOperation(value="wechat_config-编辑", notes="wechat_config-编辑")
	@JRepeat(lockKey = "wechatConfigEdit", lockTime = 3)
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody WechatConfig wechatConfig) {
		wechatConfigService.updateById(wechatConfig);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "wechat_config-通过id删除")
	@ApiOperation(value="wechat_config-通过id删除", notes="wechat_config-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if (StringUtils.isEmpty(id)){
			return Result.error("参数不能为空");
		}
		return wechatConfigService.deleteById(id);
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "wechat_config-批量删除")
	@ApiOperation(value="wechat_config-批量删除", notes="wechat_config-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if (StringUtils.isEmpty(ids)){
			return Result.error("参数不能为空");
		}
		return wechatConfigService.deleteBatch(ids);
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "wechat_config-通过id查询")
	@ApiOperation(value="wechat_config-通过id查询", notes="wechat_config-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		if (StringUtils.isEmpty(id)){
			return Result.error("参数不能为空");
		}
		WechatConfig wechatConfig = wechatConfigService.getById(id);
		if(wechatConfig==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(wechatConfig);
	}

}
