package com.cxx.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * &#064;Title:  ActiveVO
 * &#064;Author  cxx
 * &#064;Package  com.cxx.vo
 * &#064;Date  2024/4/29 10:47
 * &#064;description:排行榜单
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RankingVO {
    private Long userId;
    private String username;
    private String avatar;
    private Long likedCount;
}
