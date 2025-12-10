package org.jeecg.modules.demo.erpWarning.invSupplierInventory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSku;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.entity.InvSupplierInventory;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: inv_supplier_inventory
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
public interface IInvSupplierInventoryService extends IService<InvSupplierInventory> {

    Result<?> buildpage(InvSupplierInventory invSupplierInventory, Page<InvSupplierInventory> page);
}
