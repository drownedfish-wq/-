package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.entity.User;
import com.cxx.service.UserService;
import com.cxx.utils.QrCodeUtils;
import com.cxx.vo.QRCodeVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * &#064;Title:  QrCodeController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/4/24 17:17
 * &#064;description:二维码名片
 * @author cxx
 */
@RestController
@RequestMapping("/QRCode")
public class QRCodeController {
    public final UserService userService;
    public QRCodeController(UserService userService) {
        this.userService = userService;
    }
    @GetMapping("/getMyQRCode/{userId}")
    public R getQRCode(@PathVariable("userId") Long userId) {
        final User user = userService.getById(userId);
        final String base64QRCode = QrCodeUtils.getBase64QRCode("userId:"+userId,user.getAvatar());
        final QRCodeVO qrCodeVO = QRCodeVO.builder().url(base64QRCode)
                .avatar(user.getAvatar())
                .username(user.getUsername()).build();
        return R.success(qrCodeVO);
    }
}
