package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SetmealMapper {

    @Select("select count(*) from setmeal_dish sd " +
            "join setmeal s on sd.setmeal_id = s.id " +
            "where sd.dish_id = #{dishId} and s.status = 1")
    Integer countSetmealOnSaleByDishId(Long dishId);
}