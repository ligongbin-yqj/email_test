package org.jeecg.modules.demo.erpWarning.erpRuleCondition.entity;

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
 * @Description: erp_rule_condition
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Data
@TableName("erp_rule_condition")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="erp_rule_condition对象", description="erp_rule_condition")
public class ErpRuleCondition implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID，UUID格式*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键ID，UUID格式")
    private java.lang.String id;
	/**关联预警规则ID*/
	@Excel(name = "关联预警规则ID", width = 15)
    @ApiModelProperty(value = "关联预警规则ID")
    private java.lang.String ruleId;
	/**条件类型：GREATER_THAN（>）, LESS_THAN（<）*/
	@Excel(name = "条件类型：GREATER_THAN（>）, LESS_THAN（<）", width = 15)
    @ApiModelProperty(value = "条件类型：GREATER_THAN（>）, LESS_THAN（<）")
    private java.lang.String conditionType;
	/**阈值，如100*/
	@Excel(name = "阈值，如100", width = 15)
    @ApiModelProperty(value = "阈值，如100")
    private java.lang.Integer thresholdValue;
	/**逻辑运算符：AND（和）, OR（或），第一个条件可为空*/
	@Excel(name = "逻辑运算符：AND（和）, OR（或），第一个条件可为空", width = 15)
    @ApiModelProperty(value = "逻辑运算符：AND（和）, OR（或），第一个条件可为空")
    private java.lang.String logicOperator;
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
	/**逻辑删除标志，0未删除，1已删除*/
	@Excel(name = "逻辑删除标志，0未删除，1已删除", width = 15)
    @ApiModelProperty(value = "逻辑删除标志，0未删除，1已删除")
    private java.lang.Integer delFlag;
	/**租户ID，支持多租户*/
	@Excel(name = "租户ID，支持多租户", width = 15)
    @ApiModelProperty(value = "租户ID，支持多租户")
    private java.lang.String tenantId;
}
