package com.sky.mapper;

import com.sky.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

import com.github.pagehelper.Page;
import com.sky.dto.CategoryPageQueryDTO;

import com.sky.annotation.AutoFill;
import com.sky.enumeration.OperationType;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @AutoFill(value = OperationType.INSERT)
    void insert(Category category);

    Page<Category> pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

    @AutoFill(value = OperationType.UPDATE)
    void update(Category category);

    @Select("select * from category where id = #{id}")
    Category getById(Long id);

    @Delete("delete from category where id = #{id}")
    void deleteById(Long id);

    List<Category> list(Integer type);

    // 两个 count 用来在删除前检查这个分类下面还有没有菜或套餐

    @Select("select count(*) from dish where category_id = #{categoryId}")
    Integer countDishByCategoryId(Long categoryId);

    @Select("select count(*) from setmeal where category_id = #{categoryId}")
    Integer countSetmealByCategoryId(Long categoryId);
}