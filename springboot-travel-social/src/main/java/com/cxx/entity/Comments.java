package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * <p>
 * 用户评论表
 * </p>
 *
 * @author cxx
 * @since 2023-07-28
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@NoArgsConstructor
@ApiModel("游记评论实体类")
public class Comments implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 评论内容
     */
    @ApiModelProperty("评论内容")
    private String content;
    /**
     * 点赞
     */
    @ApiModelProperty("点赞")
    private Integer liked;

    @TableField(exist = false)
    private Boolean isLike;

    /**
     * 用户名
     */
    @TableField(exist = false)
    @ApiModelProperty("用户名")
    private String username;

    /**
     * 用户ID
     */
    @ApiModelProperty("用户id")
    private Long userId;

    @TableField(exist = false)
    @ApiModelProperty("经度")
    private String longitude;

    @TableField(exist = false)
    @ApiModelProperty("纬度")
    private String latitude;

    @ApiModelProperty("发布评论的地点")
    private String province;

    /**
     * 用户头像
     */
    @TableField(exist = false)
    @ApiModelProperty("用户头像")
    private String avatar;

    /**
     * 业务模块ID
     */
    @ApiModelProperty("业务模块ID")
    private Long foreignId;

    /**
     * 回复的对象
     */
    @ApiModelProperty("回复的对象")
    private String target;

    /**
     * 父级评论ID
     */
    @ApiModelProperty("父级评论ID")
    private Long parentId;

    /**
     * 子级评论集合
     */
    @TableField(exist = false)
    @ApiModelProperty("子级评论集合")
    private List<Comments> children;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    private Date createTime; //创建时间

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    private Date updateTime;//修改时间

}
