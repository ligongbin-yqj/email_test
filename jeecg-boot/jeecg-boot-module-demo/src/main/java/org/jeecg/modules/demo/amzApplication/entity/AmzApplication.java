package org.jeecg.modules.demo.amzApplication.entity;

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
 * @Description: amz_application
 * @Author: jeecg-boot
 * @Date:   2025-06-27
 * @Version: V1.0
 */
@Data
@TableName("amz_application")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="amz_application对象", description="amz_application")
public class AmzApplication implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**亚马逊应用名称*/
	@Excel(name = "亚马逊应用名称", width = 15)
    @ApiModelProperty(value = "亚马逊应用名称")
    private java.lang.String appName;
	/**应用client-id*/
	@Excel(name = "应用client-id", width = 15)
    @ApiModelProperty(value = "应用client-id")
    private java.lang.String clientId;
	/**应用client-secret*/
	@Excel(name = "应用client-secret", width = 15)
    @ApiModelProperty(value = "应用client-secret")
    private java.lang.String clientSecret;
	/**应用回调地址*/
	@Excel(name = "应用回调地址", width = 15)
    @ApiModelProperty(value = "应用回调地址")
    private java.lang.String redirectUri;
	/**grant-type*/
	@Excel(name = "grant-type", width = 15)
    @ApiModelProperty(value = "grant-type")
    private java.lang.String grantType;
	/**access-key-id*/
	@Excel(name = "access-key-id", width = 15)
    @ApiModelProperty(value = "access-key-id")
    private java.lang.String accessKeyId;
	/**secret-key*/
	@Excel(name = "secret-key", width = 15)
    @ApiModelProperty(value = "secret-key")
    private java.lang.String secretKey;
	/**role-arn*/
	@Excel(name = "role-arn", width = 15)
    @ApiModelProperty(value = "role-arn")
    private java.lang.String roleArn;
	/**roleSessionName*/
	@Excel(name = "roleSessionName", width = 15)
    @ApiModelProperty(value = "roleSessionName")
    private java.lang.String roleSessionName;
	/**auth-endpoint*/
	@Excel(name = "auth-endpoint", width = 15)
    @ApiModelProperty(value = "auth-endpoint")
    private java.lang.String authEndpoint;
	/**application_id*/
	@Excel(name = "application_id", width = 15)
    @ApiModelProperty(value = "application_id")
    private java.lang.String applicationId;
	/**base_url*/
	@Excel(name = "base_url", width = 15)
    @ApiModelProperty(value = "base_url")
    private java.lang.String baseUrl;
	/**网站地址*/
	@Excel(name = "网站地址", width = 15)
    @ApiModelProperty(value = "网站地址")
    private java.lang.String webUrl;
	/**IP地址*/
	@Excel(name = "IP地址", width = 15)
    @ApiModelProperty(value = "IP地址")
    private java.lang.String ip;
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
	/**应用域名*/
	@Excel(name = "应用域名", width = 15)
    @ApiModelProperty(value = "应用域名")
    private java.lang.String domain;
	/**AWS账号ID*/
	@Excel(name = "AWS账号ID", width = 15)
    @ApiModelProperty(value = "AWS账号ID")
    private java.lang.String accountId;
	/**AWSRegion*/
	@Excel(name = "AWSRegion", width = 15)
    @ApiModelProperty(value = "AWSRegion")
    private java.lang.String awsRegion;
	/**AWSArn*/
	@Excel(name = "AWSArn", width = 15)
    @ApiModelProperty(value = "AWSArn")
    private java.lang.String awsArn;
}
