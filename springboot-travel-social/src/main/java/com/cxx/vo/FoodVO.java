package com.cxx.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * &#064;Title:  FoodVO
 * &#064;Author  cxx
 * &#064;Package  com.cxx.vo
 * &#064;Date  2024/5/8 19:37
 * &#064;description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FoodVO {
    private String image;
    private String title;
}
