package org.jeecg.modules.demo.erpWarning.invSupplierInventory.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.common.api.vo.Result;
import org.jeecg.config.mybatis.TenantContext;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleProducts.service.IErpWarningRuleProductsService;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.entity.InvSupplierInventory;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.service.IInvSupplierInventoryService;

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
 * @Description: inv_supplier_inventory
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Api(tags="inv_supplier_inventory")
@RestController
@RequestMapping("/invSupplierInventory")
@Slf4j
public class InvSupplierInventoryController extends JeecgController<InvSupplierInventory, IInvSupplierInventoryService> {
	@Autowired
	private IInvSupplierInventoryService invSupplierInventoryService;
	@Autowired
	private IErpWarningRuleProductsService erpWarningRuleProductsService;
	/**
	 * 分页列表查询
	 *
	 * @param invSupplierInventory
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "inv_supplier_inventory-分页列表查询")
	@ApiOperation(value="inv_supplier_inventory-分页列表查询", notes="inv_supplier_inventory-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(InvSupplierInventory invSupplierInventory,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		Page<InvSupplierInventory> page = new Page<InvSupplierInventory>(pageNo, pageSize);
		invSupplierInventory.setTenantId(TenantContext.getTenant());
		return invSupplierInventoryService.buildpage(invSupplierInventory,page);
	}

}
