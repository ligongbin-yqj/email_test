package org.jeecg.modules.demo.erpWarning.invSupplier.entity;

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
 * @Description: inv_supplier
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
@Data
@TableName("inv_supplier")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="inv_supplier对象", description="inv_supplier")
public class InvSupplier implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String name;
	/**联系人*/
	@Excel(name = "联系人", width = 15)
    @ApiModelProperty(value = "联系人")
    private java.lang.String contact;
	/**联系电话*/
	@Excel(name = "联系电话", width = 15)
    @ApiModelProperty(value = "联系电话")
    private java.lang.String contactNum;
	/**期初应付*/
	@Excel(name = "期初应付", width = 15)
    @ApiModelProperty(value = "期初应付")
    private java.math.BigDecimal openPayable;
	/**期末应付*/
	@Excel(name = "期末应付", width = 15)
    @ApiModelProperty(value = "期末应付")
    private java.math.BigDecimal endPayable;
	/**纳税人的识别*/
	@Excel(name = "纳税人的识别", width = 15)
    @ApiModelProperty(value = "纳税人的识别")
    private java.lang.String taxpayerNum;
	/**税率*/
	@Excel(name = "税率", width = 15)
    @ApiModelProperty(value = "税率")
    private java.math.BigDecimal taxRate;
	/**开户行*/
	@Excel(name = "开户行", width = 15)
    @ApiModelProperty(value = "开户行")
    private java.lang.String bank;
	/**账号*/
	@Excel(name = "账号", width = 15)
    @ApiModelProperty(value = "账号")
    private java.lang.String accountNum;
	/**启用 0未启用 1启用*/
	@Excel(name = "启用 0未启用 1启用", width = 15)
    @ApiModelProperty(value = "启用 0未启用 1启用")
    private java.lang.Integer isEnable;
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
    private java.lang.Integer tenantId;
	/**删除标识 0正常 1删除*/
	@Excel(name = "删除标识 0正常 1删除", width = 15)
    @ApiModelProperty(value = "删除标识 0正常 1删除")
    private java.lang.Integer delFlag;
	/**是否工厂（0：否；1：是）*/
	@Excel(name = "是否工厂（0：否；1：是）", width = 15)
    @ApiModelProperty(value = "是否工厂（0：否；1：是）")
    private java.lang.Integer isFactory;
	/**仓库id*/
	@Excel(name = "仓库id", width = 15)
    @ApiModelProperty(value = "仓库id")
    private java.lang.String warehouseId;
	/**仓库*/
	@Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private java.lang.String warehouseName;
	/**warehouseType*/
	@Excel(name = "warehouseType", width = 15)
    @ApiModelProperty(value = "warehouseType")
    private java.lang.Integer warehouseType;
}
