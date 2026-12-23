package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

/**
 * <p>
 * 游记表
 * </p>
 *
 * @author cxx
 * @since 2023-07-26
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("游记实体类")
public class Blog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;
    /**
     * 用户id
     */
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 用户头像
     */
    @TableField(exist = false)
    @ApiModelProperty("用户头像")
    private String avatar;
    /**
     * 用户名
     */
    @TableField(exist = false)
    @ApiModelProperty("用户名")
    private String username;
    /**
     * 博客浏览量
     */
    @TableField(exist = false)
    @ApiModelProperty("博客浏览量")
    private Long browse;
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
     * 游记照片，最多9张，多张以","隔开
     */
    @ApiModelProperty("游记照片")
    private String images;

    /**
     * 游记的文字描述
     */
    @ApiModelProperty("游记的文字描述")
    private String content;
    @ApiModelProperty("游记拍摄地点")
    private String location;
    /**
     * 点赞数量
     */
    @ApiModelProperty("点赞数量")
    private Integer liked;

    /**
     * 游记标签最多5个，多个以","隔开
     */
    @ApiModelProperty("游记标签")
    private String tag;

    @ApiModelProperty("游记背景音乐")
    private String musicUrl;

    @ApiModelProperty("游记状态")
    private boolean status;
    /**
     * 类型
     */
    @ApiModelProperty("类型")
    private String type;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime; //创建时间
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("修改时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;//修改时间
    @TableLogic
    @ApiModelProperty("逻辑删除")
    private Integer deleted;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Blog blog = (Blog) o;
        return Objects.equals(location, blog.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(location);
    }
}
