package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * 司机信息表
 */
@Data
@TableName("driver")
public class Driver {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 手机号（登录账号）
     */
    private String phone;
    
    /**
     * 密码（密文）
     */
    private String password;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 身份证号
     */
    private String idCard;
    
    /**
     * 驾驶证号
     */
    private String driverLicense;
    
    /**
     * 车牌号
     */
    private String plateNo;
    
    /**
     * 车型
     */
    private String carType;
    
    /**
     * 司机状态：1-正常 0-冻结
     */
    private Integer status;
    
    /**
     * 逻辑删除：0-正常 1-删除
     */
    @TableLogic
    private Integer deleted;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}