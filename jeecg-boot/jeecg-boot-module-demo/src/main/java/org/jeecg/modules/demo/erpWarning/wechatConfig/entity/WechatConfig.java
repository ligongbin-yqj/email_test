package org.jeecg.modules.demo.erpWarning.wechatConfig.entity;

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
 * @Description: wechat_config
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Data
@TableName("wechat_config")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="wechat_config对象", description="wechat_config")
public class WechatConfig implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键，UUID*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键，UUID")
    private java.lang.String id;
	/**类型*/
	@Excel(name = "类型", width = 15, dicCode = "chatType")
	@Dict(dicCode = "chatType")
    @ApiModelProperty(value = "类型")
    private java.lang.Integer type;
	/**OpenID*/
	@Excel(name = "OpenID", width = 15)
    @ApiModelProperty(value = "OpenID")
    private java.lang.String openId;
	/**GroupID*/
	@Excel(name = "GroupID", width = 15)
    @ApiModelProperty(value = "GroupID")
    private java.lang.String groupId;
	/**接收人/群组*/
	@Excel(name = "接收人/群组", width = 15)
    @ApiModelProperty(value = "接收人/群组")
    private java.lang.String userName;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remarks;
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
	/**逻辑删除标志（0:未删除,1:已删除）*/
	@Excel(name = "逻辑删除标志（0:未删除,1:已删除）", width = 15)
    @ApiModelProperty(value = "逻辑删除标志（0:未删除,1:已删除）")
    private java.lang.Integer delFlag;
}
