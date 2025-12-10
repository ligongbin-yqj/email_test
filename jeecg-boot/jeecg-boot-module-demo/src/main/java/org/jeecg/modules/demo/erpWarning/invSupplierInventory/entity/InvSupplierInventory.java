package org.jeecg.modules.demo.erpWarning.invSupplierInventory.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: inv_supplier_inventory
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Data
@TableName("inv_supplier_inventory")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="inv_supplier_inventory对象", description="inv_supplier_inventory")
public class InvSupplierInventory implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**仓库id*/
	@Excel(name = "仓库id", width = 15)
    @ApiModelProperty(value = "仓库id")
    private java.lang.String warehouseId;
	/**仓库*/
	@Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private java.lang.String warehouseName;
	/**商品条码*/
	@Excel(name = "商品条码", width = 15)
    @ApiModelProperty(value = "商品条码")
    private java.lang.String sellerSku;
	/**商品id*/
	@Excel(name = "商品id", width = 15)
    @ApiModelProperty(value = "商品id")
    private java.lang.String goodsId;
	/**商品名称*/
	@Excel(name = "商品名称", width = 15)
    @ApiModelProperty(value = "商品名称")
    private java.lang.String goodsName;
	/**SKUID*/
	@Excel(name = "SKUID", width = 15)
    @ApiModelProperty(value = "SKUID")
    private java.lang.String skuId;
	/**SKU名称*/
	@Excel(name = "SKU名称", width = 15)
    @ApiModelProperty(value = "SKU名称")
    private java.lang.String skuName;
	/**核算单位*/
	@Excel(name = "核算单位", width = 15)
    @ApiModelProperty(value = "核算单位")
    private java.lang.String unitName;
	/**库存单价*/
	@Excel(name = "库存单价", width = 15)
    @ApiModelProperty(value = "库存单价")
    private java.math.BigDecimal inventoryPrice;
	/**库存数量*/
	@Excel(name = "库存数量", width = 15)
    @ApiModelProperty(value = "库存数量")
    private java.lang.Integer inventoryQuantity;
	/**库存金额*/
	@Excel(name = "库存金额", width = 15)
    @ApiModelProperty(value = "库存金额")
    private java.math.BigDecimal inventoryAmount;
	/**期初库存数量*/
	@Excel(name = "期初库存数量", width = 15)
    @ApiModelProperty(value = "期初库存数量")
    private java.lang.Integer initInventoryQuantity;
	/**期初库存金额*/
	@Excel(name = "期初库存金额", width = 15)
    @ApiModelProperty(value = "期初库存金额")
    private java.math.BigDecimal initInventoryAmount;
	/**删除 0未删除1删除*/
	@Excel(name = "删除 0未删除1删除", width = 15)
    @ApiModelProperty(value = "删除 0未删除1删除")
    private java.lang.Integer delFlag;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "更新时间")
    private java.util.Date updateTime;
	/**租户ID*/
	@Excel(name = "租户ID", width = 15)
    @ApiModelProperty(value = "租户ID")
    private java.lang.String tenantId;
	/**备用库存数量*/
	@Excel(name = "备用库存数量", width = 15)
    @ApiModelProperty(value = "备用库存数量")
    private java.lang.Integer reserveQty;
	/**采购备用库存数量*/
	@Excel(name = "采购备用库存数量", width = 15)
    @ApiModelProperty(value = "采购备用库存数量")
    private java.lang.Integer progressReserveQty;
	/**供应商ID*/
	@Excel(name = "供应商ID", width = 15)
    @ApiModelProperty(value = "供应商ID")
    private java.lang.String supplierId;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
	/**冻结数量*/
	@Excel(name = "冻结数量", width = 15)
    @ApiModelProperty(value = "冻结数量")
    private java.lang.Integer freezeQty;
	/**版本号*/
	@Excel(name = "版本号", width = 15)
    @ApiModelProperty(value = "版本号")
    private java.lang.Integer version;
}
