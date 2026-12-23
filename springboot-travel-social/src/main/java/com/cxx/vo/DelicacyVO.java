package com.cxx.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
/**
 * &#064;Title:  DelicacyVO
 * &#064;Author  cxx
 * &#064;Package  com.cxx.vo
 * &#064;Date  2024/5/8 17:15
 * &#064;description:地道美食
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DelicacyVO {
    private String title;
    private List<FoodVO> classify;
}
