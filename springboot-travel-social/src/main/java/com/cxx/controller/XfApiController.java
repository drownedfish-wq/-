package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.utils.XfAPIUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class XfApiController {
    @Autowired
    private XfAPIUtils xfAPIUtils;
    @GetMapping("/getTagList")
    public R getTagList(String text) {
        return R.success(xfAPIUtils.getTagList(text));
    }
}
