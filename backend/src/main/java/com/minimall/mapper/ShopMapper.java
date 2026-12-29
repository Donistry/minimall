package com.minimall.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ShopMapper {

    @Select("SELECT id FROM shops WHERE user_id = #{userId}")
    Long findShopIdByUserId(Long userId);
}
