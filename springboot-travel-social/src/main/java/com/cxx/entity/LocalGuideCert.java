package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("local_guide_cert")
public class LocalGuideCert {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String city;
    private String intro;
    /** 认证等级：1=本地达人 2=资深向导 3=官方推荐 */
    private Integer certLevel;
    /** 认证状态：0=审核中 1=已认证 2=已撤销 */
    private Integer status;
    private Date applyTime;
    private Date certTime;
}
