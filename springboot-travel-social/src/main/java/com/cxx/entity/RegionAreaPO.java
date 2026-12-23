package com.cxx.entity;

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author: wangzh
 * @Version: 1.0
 * @Description:
 */
@TableName(value = "sys_region_area")
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RegionAreaPO {
    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 区级行政区划代码
     */
    private String areaCode;
    /**
     * 区级名称
     */
    private String areaName;
    /**
     * 区所属层级,1:省级，2:市级，3:区县级
     */
    private Integer areaLevel;
    /**
     * 市级行政区划代码
     */
    private String cityCode;
    /**
     * 市级名称
     */
    private String cityName;
    /**
     * 省级行政区划代码
     */
    private String provinceCode;
    /**
     * 省级名称
     */
    private String provinceName;
    /**
     * 是否禁用
     */
    private Boolean disabled;

    private Integer parentId;

    @TableField(exist = false)
    private Long caseCount;

    @TableField(exist = false)
    private List<Tree<Integer>> children;
    /**
     * 是否删除
     */
    @TableLogic
    @TableField(fill = FieldFill.INSERT_UPDATE, select = false)
    @JsonIgnore
    private Boolean deleted;
}
