package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("local_spot")
public class LocalSpot {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String city;
    private String province;
    private String address;
    private String description;
    private String tips;
    private String bestSeason;
    private String imageUrl;
    private Long sourceBlogId;
    private Long sourceUserId;
    private String category;
    private BigDecimal qualityScore;
    private Integer viewCount;
    private Integer isActive;
    private Integer isFeatured;
    private Integer isVerified;
    private Date createTime;
    private Date updateTime;
}


