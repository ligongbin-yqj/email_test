package org.jeecg.modules.demo.erpWarning.amzMarketplace.entity;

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
 * @Description: amz_marketplace
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
@Data
@TableName("amz_marketplace")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="amz_marketplace对象", description="amz_marketplace")
public class AmzMarketplace implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private java.lang.String id;
	/**亚马逊商城*/
	@Excel(name = "亚马逊商城", width = 15)
    @ApiModelProperty(value = "亚马逊商城")
    private java.lang.String marketplace;
	/**国家代码*/
	@Excel(name = "国家代码", width = 15)
    @ApiModelProperty(value = "国家代码")
    private java.lang.String countryCode;
	/**国家名称*/
	@Excel(name = "国家名称", width = 15)
    @ApiModelProperty(value = "国家名称")
    private java.lang.String countryName;
	/**亚马逊商城ID*/
	@Excel(name = "亚马逊商城ID", width = 15)
    @ApiModelProperty(value = "亚马逊商城ID")
    private java.lang.String marketplaceId;
	/**货币代码*/
	@Excel(name = "货币代码", width = 15)
    @ApiModelProperty(value = "货币代码")
    private java.lang.String currencyCode;
	/**排序*/
	@Excel(name = "排序", width = 15)
    @ApiModelProperty(value = "排序")
    private java.lang.Integer sort;
	/**端点*/
	@Excel(name = "端点", width = 15)
    @ApiModelProperty(value = "端点")
    private java.lang.String endpoint;
	/**市场url*/
	@Excel(name = "市场url", width = 15)
    @ApiModelProperty(value = "市场url")
    private java.lang.String siteUrl;
	/**时区*/
	@Excel(name = "时区", width = 15)
    @ApiModelProperty(value = "时区")
    private java.lang.String timeZone;
	/**国家时区简写*/
	@Excel(name = "国家时区简写", width = 15)
    @ApiModelProperty(value = "国家时区简写")
    private java.lang.String timeShort;
	/**aws区域*/
	@Excel(name = "aws区域", width = 15)
    @ApiModelProperty(value = "aws区域")
    private java.lang.String awsArea;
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
	/**租户ID*/
	@Excel(name = "租户ID", width = 15)
    @ApiModelProperty(value = "租户ID")
    private java.lang.Integer tenantId;
}
