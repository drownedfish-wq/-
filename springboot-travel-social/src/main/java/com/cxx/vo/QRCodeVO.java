package com.cxx.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * &#064;Title:  QRCodeVO
 * &#064;Author  cxx
 * &#064;Package  com.cxx.vo
 * &#064;Date  2024/4/26 17:55
 * &#064;description:二维码
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QRCodeVO {
    private String url;
    private String username;
    private String avatar;
}