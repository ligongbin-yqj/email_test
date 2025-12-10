package org.jeecg.modules.demo.erpWarning.invSupplierInventory.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.entity.InvSupplierInventory;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.entity.InvSupplierInventoryDTO;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.mapper.InvSupplierInventoryMapper;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.service.IInvSupplierInventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: inv_supplier_inventory
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Service
public class InvSupplierInventoryServiceImpl extends ServiceImpl<InvSupplierInventoryMapper, InvSupplierInventory> implements IInvSupplierInventoryService {

    @Autowired
    private InvSupplierInventoryMapper invSupplierInventoryMapper;
    @Override
    public Result<?> buildpage(InvSupplierInventory invSupplierInventory, Page<InvSupplierInventory> page) {
        IPage<InvSupplierInventoryDTO> pageList =invSupplierInventoryMapper.buildpage(page,invSupplierInventory.getSupplierId(),
                invSupplierInventory.getSellerSku(),invSupplierInventory.getSkuName(),invSupplierInventory.getTenantId());
        return Result.OK(pageList);
    }
}
