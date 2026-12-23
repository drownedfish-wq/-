package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.WX_User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WxUserMapper extends BaseMapper<WX_User> {
    @Select("select * from wx_user where open_id=#{openid}")
    WX_User getByOpenId(String openid);
}
