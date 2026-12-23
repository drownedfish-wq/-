package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * &#064;Title:  AddressMapper
 * &#064;Author  cxx
 * &#064;Package  com.cxx.mapper
 * &#064;Date  2024/5/11 12:18
 * &#064;description:
 */
@Mapper
public interface AddressMapper extends BaseMapper<Address> {
    @Update("update address set is_default= #{isDefault} where id = #{id} and user_id=#{userId}")
    void updateDefault(@Param("is_default") Boolean isDefault, @Param("id") Long id, @Param("userId") Long userId);

    @Update("update address set is_default= #{isDefault} where user_id=#{userId}")
    void updateDefaultByUserId(@Param("is_default") Boolean isDefault, @Param("userId") Long userId);
}
