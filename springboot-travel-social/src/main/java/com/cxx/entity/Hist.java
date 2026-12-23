package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * &#064;Title:  Hist
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/3/25 23:20
 * &#064;description: 浏览记录表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Hist {
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    private Integer userId; // 用户
    private Integer blogId; // 游记id
    private Double score; // 点赞
}
