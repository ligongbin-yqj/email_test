package org.jeecg.modules.demo.emailTest.entity;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 邮件记录表
 * @Author: jeecg-boot
 * @Date: 2025-01-XX
 * @Version: V1.0
 */
@Data
@TableName("email_record")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "email_record对象", description = "邮件记录表")
public class EmailRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    /**邮件Message-ID*/
    @ApiModelProperty(value = "邮件Message-ID")
    private String messageId;

    /**父邮件Message-ID（回复邮件的原始邮件ID）*/
    @ApiModelProperty(value = "父邮件Message-ID")
    private String parentMessageId;

    /**邮件类型：1-发送的邮件，2-接收的回复*/
    @ApiModelProperty(value = "邮件类型：1-发送的邮件，2-接收的回复")
    private Integer emailType;

    /**发件人地址*/
    @ApiModelProperty(value = "发件人地址")
    private String fromAddress;

    /**收件人地址*/
    @ApiModelProperty(value = "收件人地址")
    private String toAddress;

    /**邮件主题*/
    @ApiModelProperty(value = "邮件主题")
    private String subject;

    /**邮件内容*/
    @ApiModelProperty(value = "邮件内容")
    private String content;

    /**发送时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "发送时间")
    private Date sentTime;

    /**接收时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "接收时间")
    private Date receivedTime;

    /**In-Reply-To头*/
    @ApiModelProperty(value = "In-Reply-To头")
    private String inReplyTo;

    /**References头（邮件链）*/
    @ApiModelProperty(value = "References头（邮件链）")
    private String references;

    /**是否有回复：0-无，1-有*/
    @ApiModelProperty(value = "是否有回复")
    private Integer hasReply;

    /**邮件配置标识（用于区分不同邮箱账号）*/
    @ApiModelProperty(value = "邮件配置标识")
    private String emailConfigId;

    /**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;

    /**创建时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;

    /**更新时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    /**
     * 邮件类型枚举
     */
    public static class EmailType {
        public static final int SENT = 1;      // 发送的邮件
        public static final int RECEIVED = 2;  // 接收的回复
    }
}

