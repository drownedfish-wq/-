package com.cxx.controller;

import com.cxx.entity.Permission;
import com.cxx.entity.R;
import com.cxx.mapper.PermissionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * &#064;Title:  PermissionController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/5/10 20:58
 * &#064;description:
 */
@RestController
@RequestMapping("/permission")
public class PermissionController {
    @Autowired
    private PermissionMapper permissionMapper;

    @GetMapping("/getStatus")
    public R getStatus(){
        final Permission permission = permissionMapper.selectById(1);
        if(permission.getStatus().equals(true)){
            return R.success();
        }
        return R.error("权限暂未开放！");
    }
}
