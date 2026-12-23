package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.service.HolidayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 节假日查询接口
 */
@RestController
@RequestMapping("/api/holiday")
@RequiredArgsConstructor
@Api(tags = "节假日服务")
public class HolidayController {

    private final HolidayService holidayService;

    /**
     * 查询指定日期起 N 天内的节假日情况
     *
     * @param date 起始日期，格式 yyyy-MM-dd
     * @param days 查询天数，默认 7
     */
    @GetMapping("/check")
    @ApiOperation("查询节假日情况")
    public R checkHolidays(
            @ApiParam("起始日期 yyyy-MM-dd") @RequestParam String date,
            @ApiParam("查询天数，默认7") @RequestParam(defaultValue = "7") int days) {
        Map<String, Object> data = holidayService.checkHolidays(date, days);
        return R.success(data);
    }
}
