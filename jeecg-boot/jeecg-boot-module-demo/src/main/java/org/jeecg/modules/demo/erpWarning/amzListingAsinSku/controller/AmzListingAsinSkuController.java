package org.jeecg.modules.demo.erpWarning.amzListingAsinSku.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.common.api.vo.Result;
import org.jeecg.config.mybatis.TenantContext;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSku;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.service.IAmzListingAsinSkuService;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.demo.erpWarning.amzSeller.service.IAmzSellerService;
import org.jeecg.modules.demo.erpWarning.erpWarningRuleProducts.service.IErpWarningRuleProductsService;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;


/**
 * @Description: amz_listing_asin_sku
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Api(tags="amz_listing_asin_sku")
@RestController
@RequestMapping("/amzListingAsinSku")
@Slf4j
public class AmzListingAsinSkuController extends JeecgController<AmzListingAsinSku, IAmzListingAsinSkuService> {
	@Autowired
	private IAmzListingAsinSkuService amzListingAsinSkuService;
	/**
	 * 分页列表查询
	 *
	 * @param amzListingAsinSku
	 * @param req
	 * @return
	 */
	@AutoLog(value = "amz_listing_asin_sku-分页列表查询")
	@ApiOperation(value="amz_listing_asin_sku-分页列表查询", notes="amz_listing_asin_sku-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(AmzListingAsinSku amzListingAsinSku,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		Page<AmzListingAsinSku> page = new Page<AmzListingAsinSku>(pageNo, pageSize);
		amzListingAsinSku.setTenantId(TenantContext.getTenant());
		return amzListingAsinSkuService.buildpage(amzListingAsinSku,page);
	}

}
