package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.service.ScenicService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

@RestController
@RequestMapping("/scenic")
public class ScenicController {

    @Resource
    private ScenicService scenicService;

    @GetMapping("/getAllCity")
    public R getAllCity() {
        return scenicService.getAllCity();
    }

    @GetMapping("/getHotCity")
    public R getHotCity(@RequestParam(defaultValue = "1",required = false) Long pageNum,
                        @RequestParam(defaultValue = "12",required = false) Long pageSize){
        return scenicService.getHotCity(pageNum,pageSize);
    }
}
