package com.cxx.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * &#064;Title:  FlowLimitVO
 * &#064;Author  cxx
 * &#064;Package  com.cxx.domain.vo
 * &#064;Date  2023/12/26 19:27
 * &#064;description: redis限流
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FlowLimitVO {
    private Integer code;
    private String message;
}
