package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * &#064;Title:  Prize
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/5/6 15:00
 * &#064;description:幸运大转盘
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Prize {
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    //名字
    private String name;
    //图片
    private String image;
    //概率
    private Integer percentage;
    //索引
    private Integer indexNum;
}
