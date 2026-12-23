package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * 节假日配置实体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("节假日配置")
@TableName("holiday_config")
public class HolidayConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @ApiModelProperty("节假日日期")
    private Date holidayDate;

    @ApiModelProperty("节假日名称，如五一、国庆")
    private String holidayName;

    @ApiModelProperty("1=节假日 0=调休工作日")
    private Boolean isHoliday;

    @ApiModelProperty("出行高峰等级 1=一般 2=高峰 3=超高峰")
    private Integer peakLevel;

    @ApiModelProperty("出行建议")
    private String tip;

    @ApiModelProperty("所属年份")
    private Integer year;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty("创建时间")
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty("更新时间")
    private Date updateTime;
}
