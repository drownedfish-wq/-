package com.cxx.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("车票实体类")

public class Fare {
    private Long id;                // 车票ID
    private String departureCity;   // 出发城市
    private String arrivalCity;     // 到达城市
    private String trainNumber;     // 车次
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date departureTime;     // 出发时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date arrivalTime;       // 到达时间
    private BigDecimal price;       // 车票价格
    private String seatType;        // 座位类型
    private Integer remainingSeats; // 剩余座位数
    private String fareType;        // 票价类型
    private Integer status;         // 状态（0=有效，1=无效）
    private String remark;          // 备注
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;        // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;        // 更新时间

}