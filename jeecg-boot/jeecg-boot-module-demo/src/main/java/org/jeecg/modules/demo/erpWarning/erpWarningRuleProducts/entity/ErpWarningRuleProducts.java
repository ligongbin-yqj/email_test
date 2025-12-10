package org.jeecg.modules.demo.erpWarning.erpWarningRuleProducts.entity;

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
 * @Description: erp_warning_rule_products
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Data
@TableName("erp_warning_rule_products")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="erp_warning_rule_products对象", description="erp_warning_rule_products")
public class ErpWarningRuleProducts implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID，UUID格式*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键ID，UUID格式")
    private java.lang.String id;
	/**关联预警规则ID*/
	@Excel(name = "关联预警规则ID", width = 15)
    @ApiModelProperty(value = "关联预警规则ID")
    private java.lang.String ruleId;
	/**关联产品信息ID*/
	@Excel(name = "关联产品信息ID", width = 15)
    @ApiModelProperty(value = "关联产品信息ID")
    private java.lang.String productInfoId;
	/**库存类型：LOCAL_GOODS（本地商品库存）, AMAZON（亚马逊库存）*/
	@Excel(name = "库存类型：LOCAL_GOODS（本地商品库存）, AMAZON（亚马逊库存）", width = 15)
    @ApiModelProperty(value = "库存类型：LOCAL_GOODS（本地商品库存）, AMAZON（亚马逊库存）")
    private java.lang.String inventoryType;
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
