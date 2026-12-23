package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.service.CreditsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

@RestController
@RequestMapping("/credits")
@Api("积分模块")
//积分记录
public class CreditsController {
    @Resource
    private CreditsService creditsService;

    @GetMapping("/getCreditsInfoById/{userId}")
    @ApiOperation("获取用户积分")
    public R getCreditsInfoById(@PathVariable Long userId) {
        return creditsService.getCreditsInfoById(userId);
    }
}
