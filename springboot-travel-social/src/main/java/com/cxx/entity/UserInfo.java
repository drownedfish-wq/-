package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * <p>
 * 用户信息表
 * </p>
 *
 * @author cxx
 * @since 2023-07-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("user_info")
@ApiModel("用户详情实体类")
public class UserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，用户id
     */
    @TableId
    private Long userId;

    /**
     * 用户名
     */
    @TableField(exist = false)
    private String username;

    /**
     * 用户头像
     */
    @TableField(exist = false)
    private String avatar;

    /**
     * 城市名称
     */
    private String city;

    /**
     * 个人介绍，不要超过128个字符
     */
    private String introduce;

    /**
     * 粉丝数量
     */
    private Long fans;

    /**
     * 关注的人的数量
     */
    private Long follow;

    /**
     * 性别，0：男，1：女
     */
    private String gender;
    /**
     * 学校
     */
    private String school;
    /**
     * 获赞总数
     */
    private Integer likedCount;
    /**
     * 生日
     */
    private LocalDate birthday;

    /**
     * 年龄
     */
    private Integer age;
    /**
     * 积分
     */
    private Integer credits;

    /**
     * 会员级别，0~9级,0代表未开通会员
     */
    private Integer level;

    @TableField(exist = false)
    private Long hot;//热度

}
