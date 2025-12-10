package org.jeecg.modules.demo.erpWarning.invSupplierInventory.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.entity.InvSupplierInventory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.entity.InvSupplierInventoryDTO;

/**
 * @Description: inv_supplier_inventory
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Mapper
public interface InvSupplierInventoryMapper extends BaseMapper<InvSupplierInventory> {

    IPage<InvSupplierInventoryDTO> buildpage(Page<InvSupplierInventory> page, @Param("supplierId") String supplierId,
                                             @Param("sellerSku") String sellerSku, @Param("skuName") String skuName, @Param("tenantId") String tenantId);
}
