package com.cxx.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * &#064;Title:  FriendListVO
 * &#064;Author  cxx
 * &#064;Package  com.cxx.domain.vo
 * &#064;Date  2024/4/24 16:22
 * &#064;description:通讯录好友列表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FriendListVO implements Serializable {
    private Long id;
    private String name;
    private String img;
}
