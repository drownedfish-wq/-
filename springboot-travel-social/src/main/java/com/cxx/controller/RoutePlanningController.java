package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.utils.RoutePlanningUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * &#064;Title:  RoutePlanningController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/3/23 10:11
 * &#064;description: 路线规划
 */
@RestController
@RequestMapping("/route")
public class RoutePlanningController {
    private final RoutePlanningUtils routePlanningUtils;
    public RoutePlanningController(RoutePlanningUtils routePlanningUtils) {
        this.routePlanningUtils = routePlanningUtils;
    }
    @GetMapping("/getRoutePlanning")
    public R getRoutePlanning(String origin, String destination) throws IOException {
        String routePlanning = routePlanningUtils.getRoutePlanning(origin,destination);
        return R.success(routePlanning);
    }
}
