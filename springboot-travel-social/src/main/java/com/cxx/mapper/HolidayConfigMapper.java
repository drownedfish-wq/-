package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.HolidayConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 节假日配置 Mapper
 */
public interface HolidayConfigMapper extends BaseMapper<HolidayConfig> {

    /**
     * 查询指定日期范围内的节假日列表
     *
     * @param startDate 开始日期 yyyy-MM-dd
     * @param endDate   结束日期 yyyy-MM-dd
     * @return 节假日列表
     */
    List<HolidayConfig> selectByDateRange(@Param("startDate") String startDate,
                                          @Param("endDate") String endDate);
}
