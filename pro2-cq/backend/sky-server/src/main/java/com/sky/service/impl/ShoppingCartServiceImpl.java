package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.exception.BaseException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    @Override
    public void add(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart cart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, cart);
        cart.setUserId(BaseContext.getCurrentId());

        // 1. 看有没有「同一件」：用户 + 菜/套餐 + 口味
        List<ShoppingCart> list = shoppingCartMapper.list(cart);
        if (list != null && !list.isEmpty()) {
            ShoppingCart exist = list.get(0);
            exist.setNumber(exist.getNumber() + 1);
            shoppingCartMapper.updateNumberById(exist);
            return;
        }

        // 2. 没有则新建一行
        Long dishId = shoppingCartDTO.getDishId();
        // dishId是否为空来区分是菜品还是套餐
        if (dishId != null) {
            Dish dish = dishMapper.getById(dishId);
            cart.setName(dish.getName());
            cart.setImage(dish.getImage());
            cart.setAmount(dish.getPrice()); // 单价
            // dishFlavor 已从 DTO 拷过来
        } else {
            Long setmealId = shoppingCartDTO.getSetmealId();
            Setmeal setmeal = setmealMapper.getById(setmealId);
            cart.setName(setmeal.getName());
            cart.setImage(setmeal.getImage());
            cart.setAmount(setmeal.getPrice());
            // 套餐：dishId、dishFlavor 保持空
        }

        cart.setNumber(1);
        cart.setCreateTime(LocalDateTime.now());
        shoppingCartMapper.insert(cart);
    }

    @Override
    public List<ShoppingCart> list() {
        return shoppingCartMapper.list(
                ShoppingCart.builder()
                        .userId(BaseContext.getCurrentId())
                        .build()
        );
    }

    @Override
    public void sub(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart cart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, cart);
        cart.setUserId(BaseContext.getCurrentId());

        List<ShoppingCart> list = shoppingCartMapper.list(cart);
        if (list == null || list.isEmpty()) {
            throw new BaseException("购物车中没有该商品");
        }

        ShoppingCart exist = list.get(0);
        if (exist.getNumber() > 1) {
            exist.setNumber(exist.getNumber() - 1);
            shoppingCartMapper.updateNumberById(exist);
        } else {
            shoppingCartMapper.deleteById(exist.getId());
        }
    }

    @Override
    public void clean() {
        shoppingCartMapper.deleteByUserId(BaseContext.getCurrentId());
    }
}