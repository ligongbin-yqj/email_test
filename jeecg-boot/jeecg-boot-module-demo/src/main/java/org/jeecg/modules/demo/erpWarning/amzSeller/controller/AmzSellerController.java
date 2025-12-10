package org.jeecg.modules.demo.erpWarning.amzSeller.controller;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Api(tags="amz_seller")
@RestController
@RequestMapping("/amzSeller")
@Slf4j
public class AmzSellerController extends JeecgController<AmzSeller, IAmzSellerService> {

    @Autowired
    private IAmzSellerService amzSellerService;

    @AutoLog(value = "amz_seller-列表查询")
    @ApiOperation(value="amz_seller-列表查询", notes="amz_seller-列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(HttpServletRequest req) {
        QueryWrapper<AmzSeller> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("tenant_id", TenantContext.getTenant());
        List<AmzSeller> pageList = amzSellerService.list(queryWrapper);
        return Result.OK(pageList);
    }
}
