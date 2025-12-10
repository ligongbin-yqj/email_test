package org.jeecg.modules.demo.erpWarning.erpWarningRule.entity;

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
 * @Description: erp_warning_rule
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Data
@TableName("erp_warning_rule")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="erp_warning_rule对象", description="erp_warning_rule")
public class ErpWarningRule implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID，UUID格式*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键ID，UUID格式")
    private java.lang.String id;
	/**规则名称*/
	@Excel(name = "规则名称", width = 15)
    @ApiModelProperty(value = "规则名称")
    private java.lang.String ruleName;
	/**产品类型*/
	@Excel(name = "产品类型", width = 15, dicCode = "productType")
	@Dict(dicCode = "productType")
    @ApiModelProperty(value = "产品类型")
    private java.lang.String inventoryType;
	/**产品范围*/
	@Excel(name = "产品范围", width = 15)
    @ApiModelProperty(value = "产品范围")
    private java.lang.String products;
	/**监控指标*/
	@Excel(name = "监控指标", width = 15)
    @ApiModelProperty(value = "监控指标")
    private java.lang.String metric;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date createTime;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "更新时间")
    private java.util.Date updateTime;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**接收人*/
	@Excel(name = "接收人", width = 15)
    @ApiModelProperty(value = "接收人")
    private java.lang.String recipientId;
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "rulestatus")
	@Dict(dicCode = "rulestatus")
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**逻辑删除标志，0未删除，1已删除*/
	@Excel(name = "逻辑删除标志，0未删除，1已删除", width = 15)
    @ApiModelProperty(value = "逻辑删除标志，0未删除，1已删除")
    private java.lang.Integer delFlag;
	/**租户ID，支持多租户*/
	@Excel(name = "租户ID，支持多租户", width = 15)
    @ApiModelProperty(value = "租户ID，支持多租户")
    private java.lang.String tenantId;
}
