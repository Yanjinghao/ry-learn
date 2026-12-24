package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

import java.util.List;
import java.util.ArrayList;

@Service
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealMapper setmealMapper;


    /**
     * 管理端新增菜品和口味。
     * 写库成功后清空 dishCache，用户端下次查询会重新加载。
     */
    @Override
    @Transactional
    @CacheEvict(cacheNames = "dishCache", allEntries = true)
    public void saveWithFlavor(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.insert(dish);

        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors == null || flavors.isEmpty()) {
            return;
        }
        for (DishFlavor flavor : flavors) {
            flavor.setDishId(dish.getId());
        }
        dishFlavorMapper.insertBatch(flavors);
    }

    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public DishVO getByIdWithFlavor(Long id) {
        Dish dish = dishMapper.getById(id);
        List<DishFlavor> flavors = dishFlavorMapper.getByDishId(id);

        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish, dishVO);
        dishVO.setFlavors(flavors);
        return dishVO;
    }

    /**
     * 管理端修改菜品和口味。
     * 分类可能被改掉，所以清空整个 dishCache。
     */
    @Override
    @Transactional
    @CacheEvict(cacheNames = "dishCache", allEntries = true)
    public void updateWithFlavor(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.update(dish);

        // 先删旧口味，再插新口味（不做差分）
        dishFlavorMapper.deleteByDishId(dishDTO.getId());

        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors == null || flavors.isEmpty()) {
            return;
        }
        for (DishFlavor flavor : flavors) {
            flavor.setDishId(dishDTO.getId());
        }
        dishFlavorMapper.insertBatch(flavors);
    }

    /**
     * 管理端删除菜品。
     * 起售中的菜会抛异常，方法失败时缓存不会被清。
     */
    @Override
    @Transactional
    @CacheEvict(cacheNames = "dishCache", allEntries = true)
    public void deleteBatch(List<Long> ids) {
        // 1. 先整批检查：任意起售则整批不删
        for (Long id : ids) {
            Dish dish = dishMapper.getById(id);
            if (dish.getStatus() == StatusConstant.ENABLE) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }

        // 2. 通过检查后再删口味和菜品
        dishFlavorMapper.deleteByDishIds(ids);
        dishMapper.deleteByIds(ids);
    }

    /**
     * 管理端起售或停售。
     * 停售后用户端列表不能再出现这道菜，所以必须清缓存。
     */
    @Override
    @CacheEvict(cacheNames = "dishCache", allEntries = true)
    public void startOrStop(Integer status, Long id) {
        // 停售时：被起售套餐引用则拒绝
        if (StatusConstant.DISABLE.equals(status)) {
            Integer count = setmealMapper.countSetmealOnSaleByDishId(id);
            if (count != null && count > 0) {
                throw new DeletionNotAllowedException("菜品被起售套餐关联，不能停售");
            }
        }

        Dish dish = Dish.builder()
                .id(id)
                .status(status)
                .build();
        dishMapper.update(dish);
    }

    @Override
    public List<Dish> list(Long categoryId, String name) {
        return dishMapper.list(categoryId, name);
    }

    /**
     * 用户端按分类查询起售菜品，并带上口味。
     * 页面：用户端首页点某个分类。
     * 同一个 categoryId 第二次查询时走 Redis，不再打 SQL。
     */
    @Override
    @Cacheable(cacheNames = "dishCache", key = "#categoryId", condition = "#categoryId != null")
    public List<DishVO> listWithFlavor(Long categoryId) {
        List<Dish> dishList = dishMapper.list(categoryId, null);
        List<DishVO> dishVOList = new ArrayList<>();
        for (Dish dish : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(dish, dishVO);
            dishVO.setFlavors(dishFlavorMapper.getByDishId(dish.getId()));
            dishVOList.add(dishVO);
        }
        return dishVOList;
    }
}