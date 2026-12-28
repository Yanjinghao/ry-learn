package com.hmdp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tb_blog")
@ApiModel(description = "探店笔记")
public class Blog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;
    /**
     * 商户id
     */
    @ApiModelProperty("商户id")
    private Long shopId;
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    private Long userId;
    /**
     * 用户图标
     */
    @TableField(exist = false)
    @ApiModelProperty("用户图标")
    private String icon;
    /**
     * 用户姓名
     */
    @TableField(exist = false)
    @ApiModelProperty("用户姓名")
    private String name;
    /**
     * 是否点赞过了
     */
    @TableField(exist = false)
    @ApiModelProperty("是否点赞过了")
    private Boolean isLike;

    /**
     * 标题
     */
    @ApiModelProperty("标题")
    private String title;

    /**
     * 探店的照片，最多9张，多张以","隔开
     */
    @ApiModelProperty("探店的照片，最多9张，多张以\",\"隔开")
    private String images;

    /**
     * 探店的文字描述
     */
    @ApiModelProperty("探店的文字描述")
    private String content;

    /**
     * 点赞数量
     */
    @ApiModelProperty("点赞数量")
    private Integer liked;

    /**
     * 评论数量
     */
    @ApiModelProperty("评论数量")
    private Integer comments;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;


}
