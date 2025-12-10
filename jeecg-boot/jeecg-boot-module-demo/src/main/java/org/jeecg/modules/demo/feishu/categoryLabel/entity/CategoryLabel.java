package org.jeecg.modules.demo.feishu.categoryLabel.entity;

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
 * @Description: 标签类目表
 * @Author: jeecg-boot
 * @Date:   2025-06-25
 * @Version: V1.0
 */
@Data
@TableName("category_label")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="category_label对象", description="标签类目表")
public class CategoryLabel implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    /**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
    /**创建日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
    /**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
    /**更新日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
    /**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
    /**排序*/
    @Excel(name = "排序", width = 15)
    @ApiModelProperty(value = "排序")
    private java.lang.String sortNum;
    /**标签*/
    @Excel(name = "标签", width = 15)
    @ApiModelProperty(value = "标签")
    private java.lang.String lablel;
    /**品牌*/
    @Excel(name = "品牌", width = 15)
    @ApiModelProperty(value = "品牌")
    private java.lang.String brand;
    /**适合产品*/
    @Excel(name = "适合产品", width = 15)
    @ApiModelProperty(value = "适合产品")
    private java.lang.String suitableProduct;
    /**受众*/
    @Excel(name = "受众", width = 15)
    @ApiModelProperty(value = "受众")
    private java.lang.String audienceGroup;
    /**类目*/
    @Excel(name = "类目", width = 15)
    @ApiModelProperty(value = "类目")
    private java.lang.String category;
    /**标签类型*/
    @Excel(name = "标签类型", width = 15)
    @ApiModelProperty(value = "标签类型")
    private java.lang.String labelType;
    /**视频链接*/
    @Excel(name = "视频链接", width = 15)
    @ApiModelProperty(value = "视频链接")
    private java.lang.String videoLink;
    /**强制更新标签状态*/
    @Excel(name = "强制更新标签状态", width = 15)
    @ApiModelProperty(value = "强制更新标签状态")
    private java.lang.String status;
    /**场景*/
    @Excel(name = "场景", width = 15)
    @ApiModelProperty(value = "场景")
    private java.lang.String scene;
    /**达人类型*/
    @Excel(name = "达人类型", width = 15)
    @ApiModelProperty(value = "达人类型")
    private java.lang.String expertTypes;
    /**其他*/
    @Excel(name = "其他", width = 15)
    @ApiModelProperty(value = "其他")
    private java.lang.String others;
    /**表格记录id*/
    @Excel(name = "表格记录id", width = 15)
    @ApiModelProperty(value = "表格记录id")
    private java.lang.String recordId;
    /**同步时间*/
    @Excel(name = "同步时间", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "同步时间")
    private java.util.Date asycTime;
    /**同步状态*/
    @Excel(name = "同步状态", width = 15)
    @ApiModelProperty(value = "同步状态")
    private java.lang.String asycStatus;
}
