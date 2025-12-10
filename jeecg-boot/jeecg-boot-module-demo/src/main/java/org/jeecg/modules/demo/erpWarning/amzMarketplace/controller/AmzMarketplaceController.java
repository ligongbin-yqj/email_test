package org.jeecg.modules.demo.erpWarning.amzMarketplace.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.config.mybatis.TenantContext;
import org.jeecg.modules.demo.erpWarning.amzMarketplace.entity.AmzMarketplace;
import org.jeecg.modules.demo.erpWarning.amzMarketplace.service.IAmzMarketplaceService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: amz_marketplace
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
@Api(tags="amz_marketplace")
@RestController
@RequestMapping("/amzMarketplace")
@Slf4j
public class AmzMarketplaceController extends JeecgController<AmzMarketplace, IAmzMarketplaceService> {
	@Autowired
	private IAmzMarketplaceService amzMarketplaceService;
	
	/**
	 * 分页列表查询
	 *
	 * @param amzMarketplace
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "amz_marketplace-分页列表查询")
	@ApiOperation(value="amz_marketplace-分页列表查询", notes="amz_marketplace-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(AmzMarketplace amzMarketplace,HttpServletRequest req) {
		QueryWrapper<AmzMarketplace> queryWrapper = QueryGenerator.initQueryWrapper(amzMarketplace, req.getParameterMap());
		queryWrapper.eq("tenant_id", TenantContext.getTenant());
		List<AmzMarketplace> pageList = amzMarketplaceService.list(queryWrapper);
		return Result.OK(pageList);
	}

}
