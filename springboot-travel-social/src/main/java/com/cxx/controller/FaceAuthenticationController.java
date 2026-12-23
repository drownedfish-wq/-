package com.cxx.controller;

import com.cxx.entity.RealNameAuthentication;
import com.cxx.entity.R;
import com.cxx.service.FaceAuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * &#064;Title:  FaceAuthenticationController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/3/2 13:07
 * &#064;description: 实名认证控制器
 */
@RestController
@RequestMapping("/face")
public class FaceAuthenticationController {

    @Autowired
    private FaceAuthenticationService faceAuthenticationService;

    @GetMapping("/selectUserIsFace")
    public R selectUserIsFace(){
        return faceAuthenticationService.selectUserIsFace();
    }
    @PostMapping("/addFaceAuthenticationInfo")
    public R addFaceAuthentication(@RequestBody RealNameAuthentication realNameAuthentication) {
      return faceAuthenticationService.addFaceInfo(realNameAuthentication);
    }
}
