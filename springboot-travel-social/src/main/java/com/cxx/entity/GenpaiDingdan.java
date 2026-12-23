package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 跟拍订单实体类
 */
@Data
@TableName("genpai_dingdan")
public class GenpaiDingdan {

    /**
     * 主键id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String ddBh;

    /**
     * 用户id
     */
    private Long yhId;

    /**
     * 拍摄日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date rq;

    /**
     * 拍摄时间 09:00
     */
    private String sj;

    /**
     * 拍摄地点
     */
    private String dd;

    /**
     * 套餐 1基础 2标准 3高级
     */
    private Integer tcId;

    /**
     * 人数
     */
    private Integer rs;

    /**
     * 金额(分)
     */
    private Integer je;

    /**
     * 状态 1已预约 2已完成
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