package org.jeecg.modules.demo.erpWarning.invSupplier.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.config.mybatis.TenantContext;
import org.jeecg.modules.demo.erpWarning.amzSeller.entity.AmzSeller;
import org.jeecg.modules.demo.erpWarning.amzSeller.service.IAmzSellerService;
import org.jeecg.modules.demo.erpWarning.invSupplier.entity.InvSupplier;
import org.jeecg.modules.demo.erpWarning.invSupplier.service.IInvSupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Api(tags="inv_supplier")
@RestController
@RequestMapping("/invSupplier")
@Slf4j
public class InvSupplierController extends JeecgController<InvSupplier, IInvSupplierService> {

    @Autowired
    private IInvSupplierService invSupplierService;

    @AutoLog(value = "inv_supplier-列表查询")
    @ApiOperation(value="inv_supplier-列表查询", notes="inv_supplier-列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(HttpServletRequest req) {
        QueryWrapper<InvSupplier> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("tenant_id", TenantContext.getTenant());
        queryWrapper.eq("is_enable", 1);
        queryWrapper.eq("del_flag", 0);
        List<InvSupplier> pageList = invSupplierService.list(queryWrapper);
        return Result.OK(pageList);
    }
}
