package org.jeecg.modules.demo.amzUserMarketplace.entity;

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
 * @Description: amz_user_marketplace
 * @Author: jeecg-boot
 * @Date:   2025-07-04
 * @Version: V1.0
 */
@Data
@TableName("amz_user_marketplace")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="amz_user_marketplace对象", description="amz_user_marketplace")
public class AmzUserMarketplace implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private java.lang.String id;
	/**父账号ID*/
	@Excel(name = "父账号ID", width = 15)
    @ApiModelProperty(value = "父账号ID")
    private java.lang.String parentId;
	/**系统用户ID*/
	@Excel(name = "系统用户ID", width = 15)
    @ApiModelProperty(value = "系统用户ID")
    private java.lang.String sysUserId;
	/**亚马逊店铺表ID*/
	@Excel(name = "亚马逊店铺表ID", width = 15)
    @ApiModelProperty(value = "亚马逊店铺表ID")
    private java.lang.String amzSellerId;
	/**亚马逊店铺sellerID*/
	@Excel(name = "亚马逊店铺sellerID", width = 15)
    @ApiModelProperty(value = "亚马逊店铺sellerID")
    private java.lang.String sellingPartnerId;
	/**亚马逊站点ID*/
	@Excel(name = "亚马逊站点ID", width = 15)
    @ApiModelProperty(value = "亚马逊站点ID")
    private java.lang.String marketplaceId;
	/**国家代码*/
	@Excel(name = "国家代码", width = 15)
    @ApiModelProperty(value = "国家代码")
    private java.lang.String countryCode;
	/**国家名称*/
	@Excel(name = "国家名称", width = 15)
    @ApiModelProperty(value = "国家名称")
    private java.lang.String countryName;
	/**货币代码*/
	@Excel(name = "货币代码", width = 15)
    @ApiModelProperty(value = "货币代码")
    private java.lang.String currencyCode;
	/**时区*/
	@Excel(name = "时区", width = 15)
    @ApiModelProperty(value = "时区")
    private java.lang.String timeZone;
	/**国家时区简写*/
	@Excel(name = "国家时区简写", width = 15)
    @ApiModelProperty(value = "国家时区简写")
    private java.lang.String timeShort;
	/**区域市场是否已暂停 0：否 1：是*/
	@Excel(name = "区域市场是否已暂停 0：否 1：是", width = 15)
    @ApiModelProperty(value = "区域市场是否已暂停 0：否 1：是")
    private java.lang.Integer hassuspendedlistings;
	/**市场url*/
	@Excel(name = "市场url", width = 15)
    @ApiModelProperty(value = "市场url")
    private java.lang.String siteUrl;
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
	/**是否默认 0：否 1：是*/
	@Excel(name = "是否默认 0：否 1：是", width = 15)
    @ApiModelProperty(value = "是否默认 0：否 1：是")
    private java.lang.Integer isDefault;
	/**是否包含listing 0：否 1：是*/
	@Excel(name = "是否包含listing 0：否 1：是", width = 15)
    @ApiModelProperty(value = "是否包含listing 0：否 1：是")
    private java.lang.Integer isExistListing;
	/**区域代码*/
	@Excel(name = "区域代码", width = 15)
    @ApiModelProperty(value = "区域代码")
    private java.lang.String awsArea;
	/**区域endpoint*/
	@Excel(name = "区域endpoint", width = 15)
    @ApiModelProperty(value = "区域endpoint")
    private java.lang.String endpoint;
	/**排序*/
	@Excel(name = "排序", width = 15)
    @ApiModelProperty(value = "排序")
    private java.lang.Integer sort;
	/**租户ID*/
	@Excel(name = "租户ID", width = 15)
    @ApiModelProperty(value = "租户ID")
    private java.lang.Integer tenantId;
	/**是否展示 0：否；1：是*/
	@Excel(name = "是否展示 0：否；1：是", width = 15)
    @ApiModelProperty(value = "是否展示 0：否；1：是")
    private java.lang.Integer isShow;
	/**是否已经排单 0：否；1：是*/
	@Excel(name = "是否已经排单 0：否；1：是", width = 15)
    @ApiModelProperty(value = "是否已经排单 0：否；1：是")
    private java.lang.Integer isPlanOrder;
}
