package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
/**
 * &#064;Title:  Admin
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/5/9 15:34
 * &#064;description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Admin {
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String avatar;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;
}
