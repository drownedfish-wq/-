package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
/**
 * &#064;Title:  Winning
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/5/6 15:54
 * &#064;description: 中奖记录表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Winning {
    @TableId(value = "id", type = IdType.AUTO)
    @JsonIgnore
    private Long id;
    @JsonIgnore
    private Long userId;//用户id
    @JsonIgnore
    private Long prizeId;//奖品id
    @TableField(exist = false)
    private String message;
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;//获奖时间
}
