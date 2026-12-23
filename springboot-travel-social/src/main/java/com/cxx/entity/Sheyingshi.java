package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 摄影师实体类
 */
@Data
@TableName("sheyingshi")
public class Sheyingshi {

    /**
     * 主键id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 姓名
     */
    private String xm;

    /**
     * 手机号
     */
    private String dh;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像url
     */
    private String tx;

    /**
     * 级别 1普通 2高级 3首席
     */
    private Integer jb;

    /**
     * 价格描述，如“500元/天”
     */
    private String priceDesc;

    /**
     * 服务城市，NULL表示全国
     */
    private String city;

    /**
     * 综合评分
     */
    private java.math.BigDecimal rating;

    /**
     * 状态 1在岗 0休息
     */
    private Integer zt;

    /**
     * 软删 0正常 1删除
     */
    private Integer scbz;

    /**
     * 创建时间
     */
    private Date cjsj;

    /**
     * 更新时间
     */
    private Date gxsj;
}