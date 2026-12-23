package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * &#064;Title:  Permission
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/5/10 20:56
 * &#064;description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Permission {
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    private String name;
    private Boolean status;
}
