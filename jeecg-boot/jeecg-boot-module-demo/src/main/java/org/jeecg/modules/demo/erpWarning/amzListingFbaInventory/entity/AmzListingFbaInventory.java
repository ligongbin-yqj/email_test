package org.jeecg.modules.demo.erpWarning.amzListingFbaInventory.entity;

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
 * @Description: amz_listing_fba_inventory
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Data
@TableName("amz_listing_fba_inventory")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="amz_listing_fba_inventory对象", description="amz_listing_fba_inventory")
public class AmzListingFbaInventory implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**用户ID*/
	@Excel(name = "用户ID", width = 15)
    @ApiModelProperty(value = "用户ID")
    private java.lang.String userId;
	/**店铺表ID*/
	@Excel(name = "店铺表ID", width = 15)
    @ApiModelProperty(value = "店铺表ID")
    private java.lang.String amzSellerId;
	/**店铺SellerId*/
	@Excel(name = "店铺SellerId", width = 15)
    @ApiModelProperty(value = "店铺SellerId")
    private java.lang.String sellingPartnerId;
	/**亚马逊市场ID*/
	@Excel(name = "亚马逊市场ID", width = 15)
    @ApiModelProperty(value = "亚马逊市场ID")
    private java.lang.String marketplaceId;
	/**listing表ID*/
	@Excel(name = "listing表ID", width = 15)
    @ApiModelProperty(value = "listing表ID")
    private java.lang.String listingId;
	/**ASIN*/
	@Excel(name = "ASIN", width = 15)
    @ApiModelProperty(value = "ASIN")
    private java.lang.String asin;
	/**商品SKU*/
	@Excel(name = "商品SKU", width = 15)
    @ApiModelProperty(value = "商品SKU")
    private java.lang.String sellerSku;
	/**FNSKU*/
	@Excel(name = "FNSKU", width = 15)
    @ApiModelProperty(value = "FNSKU")
    private java.lang.String fnSku;
	/**可售库存*/
	@Excel(name = "可售库存", width = 15)
    @ApiModelProperty(value = "可售库存")
    private java.lang.Integer fulfillableQuantity;
	/**在途库存-已创建*/
	@Excel(name = "在途库存-已创建", width = 15)
    @ApiModelProperty(value = "在途库存-已创建")
    private java.lang.Integer inboundWorkingQuantity;
	/**在途库存-已发货*/
	@Excel(name = "在途库存-已发货", width = 15)
    @ApiModelProperty(value = "在途库存-已发货")
    private java.lang.Integer inboundShippedQuantity;
	/**在途库存-接收中*/
	@Excel(name = "在途库存-接收中", width = 15)
    @ApiModelProperty(value = "在途库存-接收中")
    private java.lang.Integer inboundReceivingQuantity;
	/**预留库存*/
	@Excel(name = "预留库存", width = 15)
    @ApiModelProperty(value = "预留库存")
    private java.lang.Integer totalReservedQuantity;
	/**预留订单*/
	@Excel(name = "预留订单", width = 15)
    @ApiModelProperty(value = "预留订单")
    private java.lang.Integer pendingCustomerOrderQuantity;
	/**运转中库存*/
	@Excel(name = "运转中库存", width = 15)
    @ApiModelProperty(value = "运转中库存")
    private java.lang.Integer pendingTransshipmentQuantity;
	/**处理中库存*/
	@Excel(name = "处理中库存", width = 15)
    @ApiModelProperty(value = "处理中库存")
    private java.lang.Integer fcProcessingQuantity;
	/**不可售库存*/
	@Excel(name = "不可售库存", width = 15)
    @ApiModelProperty(value = "不可售库存")
    private java.lang.Integer totalUnfulfillableQuantity;
	/**最后更新时间*/
	@Excel(name = "最后更新时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "最后更新时间")
    private java.util.Date lastUpdatedTime;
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
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private java.lang.String updateBy;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "修改时间")
    private java.util.Date updateTime;
	/**0 否 1是 最新标识*/
	@Excel(name = "0 否 1是 最新标识", width = 15)
    @ApiModelProperty(value = "0 否 1是 最新标识")
    private java.lang.Integer isLast;
	/**租户ID*/
	@Excel(name = "租户ID", width = 15)
    @ApiModelProperty(value = "租户ID")
    private java.lang.Integer tenantId;
	/**amzListingId*/
	@Excel(name = "amzListingId", width = 15)
    @ApiModelProperty(value = "amzListingId")
    private java.lang.String amzListingId;
}
