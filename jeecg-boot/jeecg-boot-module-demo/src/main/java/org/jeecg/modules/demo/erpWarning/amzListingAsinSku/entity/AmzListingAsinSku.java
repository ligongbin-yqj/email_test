package org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity;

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
 * @Description: amz_listing_asin_sku
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Data
@TableName("amz_listing_asin_sku")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="amz_listing_asin_sku对象", description="amz_listing_asin_sku")
public class AmzListingAsinSku implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**用户ID*/
	@Excel(name = "用户ID", width = 15)
    @ApiModelProperty(value = "用户ID")
    private java.lang.String userId;
	/**AISN主键*/
	@Excel(name = "AISN主键", width = 15)
    @ApiModelProperty(value = "AISN主键")
    private java.lang.String asinId;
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
	/**国家代码*/
	@Excel(name = "国家代码", width = 15)
    @ApiModelProperty(value = "国家代码")
    private java.lang.String countryCode;
	/**国家名称*/
	@Excel(name = "国家名称", width = 15)
    @ApiModelProperty(value = "国家名称")
    private java.lang.String countryName;
	/**商品名称*/
	@Excel(name = "商品名称", width = 15)
    @ApiModelProperty(value = "商品名称")
    private java.lang.String itemName;
	/**商品长描述*/
	@Excel(name = "商品长描述", width = 15)
    @ApiModelProperty(value = "商品长描述")
    private java.lang.String itemDescription;
	/**商品编码*/
	@Excel(name = "商品编码", width = 15)
    @ApiModelProperty(value = "商品编码")
    private java.lang.String listingId;
	/**商品SKU*/
	@Excel(name = "商品SKU", width = 15)
    @ApiModelProperty(value = "商品SKU")
    private java.lang.String sellerSku;
	/**商品价格*/
	@Excel(name = "商品价格", width = 15)
    @ApiModelProperty(value = "商品价格")
    private java.math.BigDecimal price;
	/**商品库存（FBM库存）*/
	@Excel(name = "商品库存（FBM库存）", width = 15)
    @ApiModelProperty(value = "商品库存（FBM库存）")
    private java.lang.Integer quantity;
	/**商品创建日期*/
	@Excel(name = "商品创建日期", width = 15)
    @ApiModelProperty(value = "商品创建日期")
    private java.lang.String openDate;
	/**商品图片URL*/
	@Excel(name = "商品图片URL", width = 15)
    @ApiModelProperty(value = "商品图片URL")
    private java.lang.String imageUrl;
	/**商品的ASIN、ISBN、UPC、EAN*/
	@Excel(name = "商品的ASIN、ISBN、UPC、EAN", width = 15)
    @ApiModelProperty(value = "商品的ASIN、ISBN、UPC、EAN")
    private java.lang.String productId;
	/**商品编码类型 1=ASIN;2=ISBN;3:=UPC;4=EAN*/
	@Excel(name = "商品编码类型 1=ASIN;2=ISBN;3:=UPC;4=EAN", width = 15)
    @ApiModelProperty(value = "商品编码类型 1=ASIN;2=ISBN;3:=UPC;4=EAN")
    private java.lang.Integer productIdType;
	/**此字段未使用。已在此字段填入 【product-id】*/
	@Excel(name = "此字段未使用。已在此字段填入 【product-id】", width = 15)
    @ApiModelProperty(value = "此字段未使用。已在此字段填入 【product-id】")
    private java.lang.String asin1;
	/**ASIN2（未使用，向后兼容） */
	@Excel(name = "ASIN2（未使用，向后兼容） ", width = 15)
    @ApiModelProperty(value = "ASIN2（未使用，向后兼容） ")
    private java.lang.String asin2;
	/**ASIN3（未使用，向后兼容）*/
	@Excel(name = "ASIN3（未使用，向后兼容）", width = 15)
    @ApiModelProperty(value = "ASIN3（未使用，向后兼容）")
    private java.lang.String asin3;
	/**是否仅供 美国境内购买 1=仅供美国境内购买;2=可供美国境外购买*/
	@Excel(name = "是否仅供 美国境内购买 1=仅供美国境内购买;2=可供美国境外购买", width = 15)
    @ApiModelProperty(value = "是否仅供 美国境内购买 1=仅供美国境内购买;2=可供美国境外购买")
    private java.lang.Integer willShipInternationally;
	/**配送日期*/
	@Excel(name = "配送日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "配送日期")
    private java.util.Date expeditedShipping;
	/**配送渠道 AMAZON_NA =亚马逊配送;DEFAULT=卖家自行配送*/
	@Excel(name = "配送渠道 AMAZON_NA =亚马逊配送;DEFAULT=卖家自行配送", width = 15)
    @ApiModelProperty(value = "配送渠道 AMAZON_NA =亚马逊配送;DEFAULT=卖家自行配送")
    private java.lang.String fulfillmentChannel;
	/**listing评分*/
	@Excel(name = "listing评分", width = 15)
    @ApiModelProperty(value = "listing评分")
    private java.math.BigDecimal listingScore;
	/**listing评论数*/
	@Excel(name = "listing评论数", width = 15)
    @ApiModelProperty(value = "listing评论数")
    private java.lang.Integer listingReviewCount;
	/**产品状态 在售;不在售*/
	@Excel(name = "产品状态 在售;不在售", width = 15)
    @ApiModelProperty(value = "产品状态 在售;不在售")
    private java.lang.String productStatus;
	/**产品品牌*/
	@Excel(name = "产品品牌", width = 15)
    @ApiModelProperty(value = "产品品牌")
    private java.lang.String productBrand;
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
	/**父ASIN*/
	@Excel(name = "父ASIN", width = 15)
    @ApiModelProperty(value = "父ASIN")
    private java.lang.String parentAsin;
	/**订单价格*/
	@Excel(name = "订单价格", width = 15)
    @ApiModelProperty(value = "订单价格")
    private java.math.BigDecimal orderPrice;
	/**租户ID*/
	@Excel(name = "租户ID", width = 15)
    @ApiModelProperty(value = "租户ID")
    private java.lang.String tenantId;
	/**亚马逊FNSKU*/
	@Excel(name = "亚马逊FNSKU", width = 15)
    @ApiModelProperty(value = "亚马逊FNSKU")
    private java.lang.String fnSku;
	/**产品状态 在售;不在售*/
	@Excel(name = "产品状态 在售;不在售", width = 15)
    @ApiModelProperty(value = "产品状态 在售;不在售")
    private java.lang.String status;
}
