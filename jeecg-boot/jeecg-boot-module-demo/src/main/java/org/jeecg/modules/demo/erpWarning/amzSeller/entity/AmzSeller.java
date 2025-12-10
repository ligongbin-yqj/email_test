package org.jeecg.modules.demo.erpWarning.amzSeller.entity;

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
 * @Description: amz_seller
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
@Data
@TableName("amz_seller")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="amz_seller对象", description="amz_seller")
public class AmzSeller implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private java.lang.String id;
	/**系统用户ID*/
	@Excel(name = "系统用户ID", width = 15)
    @ApiModelProperty(value = "系统用户ID")
    private java.lang.String sysUserId;
	/**亚马逊店铺授权accessToken*/
	@Excel(name = "亚马逊店铺授权accessToken", width = 15)
    @ApiModelProperty(value = "亚马逊店铺授权accessToken")
    private java.lang.String amzAccessToken;
	/**亚马逊店铺授权refreshToken*/
	@Excel(name = "亚马逊店铺授权refreshToken", width = 15)
    @ApiModelProperty(value = "亚马逊店铺授权refreshToken")
    private java.lang.String amzRefreshToken;
	/**亚马逊店铺授权过期时间*/
	@Excel(name = "亚马逊店铺授权过期时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "亚马逊店铺授权过期时间")
    private java.util.Date amzExpiresTime;
	/**亚马逊店铺sellerID*/
	@Excel(name = "亚马逊店铺sellerID", width = 15)
    @ApiModelProperty(value = "亚马逊店铺sellerID")
    private java.lang.String sellingPartnerId;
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
	/**亚马逊店铺sellerName*/
	@Excel(name = "亚马逊店铺sellerName", width = 15)
    @ApiModelProperty(value = "亚马逊店铺sellerName")
    private java.lang.String sellingName;
	/**订单最后更新日期*/
	@Excel(name = "订单最后更新日期", width = 15)
    @ApiModelProperty(value = "订单最后更新日期")
    private java.lang.String lastOrderTime;
	/**订单初始化是否完成 0：否；1：是*/
	@Excel(name = "订单初始化是否完成 0：否；1：是", width = 15)
    @ApiModelProperty(value = "订单初始化是否完成 0：否；1：是")
    private java.lang.Integer isOrderInitOver;
	/**授权日期*/
	@Excel(name = "授权日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "授权日期")
    private java.util.Date oauthTime;
	/**获取数据服务器*/
	@Excel(name = "获取数据服务器", width = 15)
    @ApiModelProperty(value = "获取数据服务器")
    private java.lang.String instanceClient;
	/**租户ID*/
	@Excel(name = "租户ID", width = 15)
    @ApiModelProperty(value = "租户ID")
    private java.lang.Integer tenantId;
	/**店铺销售计划月份*/
	@Excel(name = "店铺销售计划月份", width = 15)
    @ApiModelProperty(value = "店铺销售计划月份")
    private java.lang.String planMonthQuantity;
	/**货件初始化是否完成 0：否；1：是*/
	@Excel(name = "货件初始化是否完成 0：否；1：是", width = 15)
    @ApiModelProperty(value = "货件初始化是否完成 0：否；1：是")
    private java.lang.Integer isShipmentInit;
	/**货件最后更新日期*/
	@Excel(name = "货件最后更新日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "货件最后更新日期")
    private java.util.Date lastShipmentTime;
	/**是否取消授权 0：否；1：是*/
	@Excel(name = "是否取消授权 0：否；1：是", width = 15)
    @ApiModelProperty(value = "是否取消授权 0：否；1：是")
    private java.lang.Integer isCancelAuth;
	/**应用ID*/
	@Excel(name = "应用ID", width = 15)
    @ApiModelProperty(value = "应用ID")
    private java.lang.String applicationId;
	/**是否开启AWD仓库 0：否；1：是*/
	@Excel(name = "是否开启AWD仓库 0：否；1：是", width = 15)
    @ApiModelProperty(value = "是否开启AWD仓库 0：否；1：是")
    private java.lang.Integer isOpenAwd;
	/**AWD货件初始化是否完成 0：否；1：是*/
	@Excel(name = "AWD货件初始化是否完成 0：否；1：是", width = 15)
    @ApiModelProperty(value = "AWD货件初始化是否完成 0：否；1：是")
    private java.lang.Integer isAwdInit;
	/**AWD货件最后更新日期*/
	@Excel(name = "AWD货件最后更新日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "AWD货件最后更新日期")
    private java.util.Date lastAwdTime;
}
