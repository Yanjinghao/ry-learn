package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import com.sky.annotation.AutoFill;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.SetmealVO;
import com.sky.dto.SetmealPageQueryDTO;
import com.github.pagehelper.Page;
import java.util.List;

@Mapper
public interface SetmealMapper {

    @Select("select count(*) from setmeal_dish sd " +
            "join setmeal s on sd.setmeal_id = s.id " +
            "where sd.dish_id = #{dishId} and s.status = 1")
    Integer countSetmealOnSaleByDishId(Long dishId);

    @AutoFill(value = OperationType.INSERT)
    void insert(Setmeal setmeal);

    @AutoFill(value = OperationType.UPDATE)
    void update(Setmeal setmeal);

    Page<SetmealVO> pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    @Select("select * from setmeal where id = #{id}")
    Setmeal getById(Long id);

    void deleteByIds(@Param("ids") List<Long> ids);

    @Select("select * from setmeal where status = 1 and category_id = #{categoryId}")
    List<Setmeal> listByCategoryId(Long categoryId);

    /** 按起售/停售统计套餐数量。1 起售，0 停售。 */
    @Select("select count(*) from setmeal where status = #{status}")
    Integer countByStatus(Integer status);
}