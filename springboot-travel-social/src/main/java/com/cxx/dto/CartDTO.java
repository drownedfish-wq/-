package com.cxx.dto;

import lombok.Data;

@Data
public class CartDTO {
    private Long userId;
    private Long goodsId;
    private Integer quantity;
}