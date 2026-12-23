package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("景点实体类")
public class Attractions {
    @TableId(value = "id",type = IdType.AUTO)
    @ApiModelProperty("主键id")
    private Long id;
    @ApiModelProperty("景点省份")
    @JsonIgnore
    private String province;
    @ApiModelProperty("景点名称")
    private String name;
    @ApiModelProperty("景点图片")
    private String image;
    @ApiModelProperty("景点地址")
    private String address;
    @ApiModelProperty("景点参考价")
    private String price;
    @ApiModelProperty("景点介绍")
    private String introduce;
    @ApiModelProperty("景点经纬度")
    private String location;
    @ApiModelProperty("景点评分")
    private Integer rate;
    @ApiModelProperty("景点状态")
    @JsonIgnore
    private Integer status;
}
