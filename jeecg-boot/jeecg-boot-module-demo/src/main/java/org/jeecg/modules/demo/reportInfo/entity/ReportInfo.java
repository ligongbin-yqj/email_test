package org.jeecg.modules.demo.reportInfo.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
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
 * @Description: 付款报告
 * @Author: jeecg-boot
 * @Date:   2025-07-04
 * @Version: V1.0
 */
@Data
@Builder
@TableName("report_info")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="report_info对象", description="付款报告")
public class ReportInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    /**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
    /**创建日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
    /**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
    /**更新日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
    /**时间*/
    @Excel(name = "时间", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "时间")
    private java.util.Date date;
    /**结算id*/
    @Excel(name = "结算id", width = 15)
    @ApiModelProperty(value = "结算id")
    private java.lang.String settlementId;
    /**类型*/
    @Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private java.lang.String type;
    /**订单id*/
    @Excel(name = "订单id", width = 15)
    @ApiModelProperty(value = "订单id")
    private java.lang.String orderId;
    /**sku*/
    @Excel(name = "sku", width = 15)
    @ApiModelProperty(value = "sku")
    private java.lang.String sku;
    /**描述*/
    @Excel(name = "描述", width = 15)
    @ApiModelProperty(value = "描述")
    private java.lang.String description;
    /**数量*/
    @Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private java.lang.Integer quantity;
    /**商铺*/
    @Excel(name = "商铺", width = 15)
    @ApiModelProperty(value = "商铺")
    private java.lang.String marketplace;
    /**实现*/
    @Excel(name = "实现", width = 15)
    @ApiModelProperty(value = "实现")
    private java.lang.String fulfilment;
    /**账户类型*/
    @Excel(name = "账户类型", width = 15)
    @ApiModelProperty(value = "账户类型")
    private java.lang.String accountType;
    /**订单城市*/
    @Excel(name = "订单城市", width = 15)
    @ApiModelProperty(value = "订单城市")
    private java.lang.String orderCity;
    /**订单状态*/
    @Excel(name = "订单状态", width = 15)
    @ApiModelProperty(value = "订单状态")
    private java.lang.String orderState;
    /**订单邮政*/
    @Excel(name = "订单邮政", width = 15)
    @ApiModelProperty(value = "订单邮政")
    private java.lang.String orderPostal;
    /**税收征收模式*/
    @Excel(name = "税收征收模式", width = 15)
    @ApiModelProperty(value = "税收征收模式")
    private java.lang.String taxCollectionModel;
    /**产品价格*/
    @Excel(name = "产品价格", width = 15)
    @ApiModelProperty(value = "产品价格")
    private java.math.BigDecimal productSales;
    /**产品销售税*/
    @Excel(name = "产品销售税", width = 15)
    @ApiModelProperty(value = "产品销售税")
    private java.math.BigDecimal productSalesTax;
    /**邮资学分*/
    @Excel(name = "邮资学分", width = 15)
    @ApiModelProperty(value = "邮资学分")
    private java.math.BigDecimal postageCredits;
    /**航运抵免税*/
    @Excel(name = "航运抵免税", width = 15)
    @ApiModelProperty(value = "航运抵免税")
    private java.math.BigDecimal shippingCreditsTax;
    /**礼品包装积分*/
    @Excel(name = "礼品包装积分", width = 15)
    @ApiModelProperty(value = "礼品包装积分")
    private java.math.BigDecimal giftWrapCredits;
    /**促销折扣*/
    @Excel(name = "促销折扣", width = 15)
    @ApiModelProperty(value = "促销折扣")
    private java.math.BigDecimal promotionalRebates;
    /**促销退税率*/
    @Excel(name = "促销退税率", width = 15)
    @ApiModelProperty(value = "促销退税率")
    private java.math.BigDecimal promotionalRebatesTax;
    /**市场预扣税*/
    @Excel(name = "市场预扣税", width = 15)
    @ApiModelProperty(value = "市场预扣税")
    private java.math.BigDecimal marketplaceWithheldTax;
    /**销售费用*/
    @Excel(name = "销售费用", width = 15)
    @ApiModelProperty(value = "销售费用")
    private java.math.BigDecimal sellingFees;
    /**fba费用*/
    @Excel(name = "fba费用", width = 15)
    @ApiModelProperty(value = "fba费用")
    private java.math.BigDecimal fbaFees;
    /**其他交易费用*/
    @Excel(name = "其他交易费用", width = 15)
    @ApiModelProperty(value = "其他交易费用")
    private java.math.BigDecimal otherTransactionFees;
    /**其他*/
    @Excel(name = "其他", width = 15)
    @ApiModelProperty(value = "其他")
    private java.math.BigDecimal other;
    /**总计*/
    @Excel(name = "总计", width = 15)
    @ApiModelProperty(value = "总计")
    private java.math.BigDecimal total;
    /**店铺id*/
    @Excel(name = "店铺id", width = 15)
    @ApiModelProperty(value = "店铺id")
    private java.lang.String sellerId;
    /**国家*/
    @Excel(name = "国家", width = 15)
    @ApiModelProperty(value = "国家")
    private java.lang.String country;
    /**礼品券抵税*/
    @Excel(name = "礼品券抵税", width = 15)
    @ApiModelProperty(value = "礼品券抵税")
    private java.math.BigDecimal giftwrapCreditsTax;
    /**规管费税*/
    @Excel(name = "规管费税", width = 15)
    @ApiModelProperty(value = "规管费税")
    private java.math.BigDecimal taxOnRegulatoryFee;
    /**监管费*/
    @Excel(name = "监管费", width = 15)
    @ApiModelProperty(value = "监管费")
    private java.math.BigDecimal regulatoryFee;
    /**航运学分*/
    @Excel(name = "航运学分", width = 15)
    @ApiModelProperty(value = "航运学分")
    private java.math.BigDecimal shippingCredits;
}
