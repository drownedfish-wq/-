package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 酒店订单实体类
 * 对应数据库表：hotel_order
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("酒店订单实体类")
@TableName("hotel_order") // 对应数据库表名
public class HotelOrder {
    private Long id;                // 订单主键ID（对应表id）
    private Long userId;            // 下单用户ID（对应表user_id）
    private Long hotelId;           // 关联酒店ID（对应表hotel_id）
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date checkinDate;       // 入住日期（对应表checkin_date）
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date checkoutDate;      // 离店日期（对应表checkout_date）
    private Integer guestNum;       // 入住人数（对应表guest_num）
    private String contactPhone;    // 联系电话（对应表contact_phone）
    private Integer totalDays;      // 预订天数（表中自动生成列，对应total_days）
    private BigDecimal totalPrice;  // 订单总价（对应表total_price）
    private Integer status;         // 订单状态（0=待支付，1=已支付，2=已取消）（对应表status）
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;        // 订单创建时间（对应表create_time）
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;        // 订单更新时间（对应表update_time）

    private String hotelName;       // 酒店名称（对应hotel.hotel_name）
    private String hotelAddress;    // 酒店地址（对应hotel.hotel_address）
    private String hotelPhone;      // 酒店电话（对应hotel.hotel_phone）
}