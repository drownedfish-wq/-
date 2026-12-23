package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Fare;

import java.util.List;

/**
 * 票务业务逻辑层接口（继承 MyBatis-Plus IService 扩展业务能力）
 */
public interface FareService extends IService<Fare> {

    /**
     * 根据出发城市和到达城市查询有效车票（与控制器接口功能一致）
     * @param departureCity 出发城市
     * @param arrivalCity 到达城市
     * @return 有效车票列表（按价格升序）
     */
    List<Fare> getFareByCities(String departureCity, String arrivalCity);
}