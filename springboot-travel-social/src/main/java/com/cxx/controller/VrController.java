package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cxx.entity.R;
import com.cxx.entity.Vr;
import com.cxx.mapper.VrMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
/**
 * &#064;Title:  VrController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/3/9 11:44
 * &#064;description:
 */
@RestController
@RequestMapping("/vr")
public class VrController {
    @Autowired
    private VrMapper vrMapper;

    @GetMapping("/getVrList")
    public R getVrList(@RequestParam Integer pageNum,@RequestParam Integer pageSize) {
        IPage<Vr> page= new Page<>(pageNum,pageSize);
        LambdaQueryWrapper<Vr> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Vr::getCreateTime);
        queryWrapper.eq(Vr::getHot,true);
        final List<Vr> list = vrMapper.selectPage(page, queryWrapper).getRecords();
        return R.success(list);
    }

    @GetMapping("/getAllVrList")
    public R getAllVrList(@RequestParam Integer pageNum,@RequestParam Integer pageSize) {
        IPage<Vr> page= new Page<>(pageNum,pageSize);
        LambdaQueryWrapper<Vr> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Vr::getCreateTime);
        final List<Vr> list = vrMapper.selectPage(page, queryWrapper).getRecords();
        return R.success(list);
    }

    @GetMapping("/get")
    public R get(){
        return R.success("success666");
    }
}
