package com.cxx.controller;

import com.cxx.dto.WxLoginDTO;
import com.cxx.entity.R;
import com.cxx.entity.WX_User;
import com.cxx.service.WxLoginService;
import com.cxx.utils.JwtUtil;
import com.cxx.vo.WxLoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/wx")
@Slf4j
public class WxLoginController {
    @Resource
    private WxLoginService wxLoginService;

    @PostMapping("/login")
    public R wxLogin(@RequestBody WxLoginDTO wxLoginDTO) throws Exception {
        log.info("微信用户登录:{}", wxLoginDTO.getCode());
        WX_User user = wxLoginService.wxLogin(wxLoginDTO);
        Map<String, Object> map = new HashMap<>();
        map.put("userId",user.getId());
        String token = JwtUtil.GenerateJwt(map);
        return R.success(WxLoginVO.builder().id(user.getId()).openId(user.getOpenId()).token(token).build());
    }
}
