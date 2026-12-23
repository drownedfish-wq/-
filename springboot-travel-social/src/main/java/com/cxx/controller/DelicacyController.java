package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.service.DelicacyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * &#064;Title:  DelicacyController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/5/8 15:53
 * &#064;description:地道美食相关控制器
 */
@RestController
@RequestMapping("/delicacy")
public class DelicacyController {
    private final DelicacyService delicacyService;

    public DelicacyController(DelicacyService delicacyService) {
        this.delicacyService = delicacyService;
    }
    /**
     * 获取所有省份的信息。
     * <p>该接口不需要任何请求参数，调用后返回所有省份的信息。
     * @return R 返回类型为泛型R，具体类型依赖于delicacyService.getAllProvince()的实现。
     */
    @GetMapping("/getAllProvince")
    public R getAllProvince() {
        // 调用服务层方法，获取所有省份信息并返回
        return delicacyService.getAllProvince();
    }

    @GetMapping("/getDelicacyByProvince")
    public R getDelicacyByProvince(@RequestParam String province) {
        return delicacyService.getDelicacyByProvince(province);
    }
}
