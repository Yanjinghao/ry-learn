package com.ry.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ry.shop.common.BusinessException;
import com.ry.shop.dto.cart.CartItemVO;
import com.ry.shop.dto.cart.CartVO;
import com.ry.shop.entity.CartItem;
import com.ry.shop.entity.Product;
import com.ry.shop.mapper.CartItemMapper;
import com.ry.shop.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;

    public CartService(CartItemMapper cartItemMapper, ProductMapper productMapper) {
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
    }

    @Transactional
    public CartVO add(Long userId, Long productId, Integer qty) {
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        Product product = assertCanBuy(productId);

        // 查询当前用户是否已经把某个商品加进购物车了
        // 用于后续判断是“新增一条购物车记录”还是“数量加一”
        CartItem exist = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId));

        int oldQty = exist == null ? 0 : exist.getQty();
        int newQty = oldQty + qty;
        if (newQty > product.getStock()) {
            throw new BusinessException("库存不足：" + product.getName()
                    + "（当前车内 " + oldQty + "，库存 " + product.getStock() + "）");
        }

        if (exist == null) {
            CartItem row = new CartItem();
            row.setUserId(userId);
            row.setProductId(productId);
            row.setQty(newQty);
            cartItemMapper.insert(row);
        } else {
            exist.setQty(newQty);
            cartItemMapper.updateById(exist);
        }
        return list(userId);
    }

    @Transactional
    public CartVO updateQty(Long userId, Long productId, Integer qty) {
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        Product product = assertCanBuy(productId);
        if (qty > product.getStock()) {
            throw new BusinessException("库存不足：" + product.getName());
        }

        CartItem exist = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId));
        if (exist == null) {
            throw new BusinessException("购物车中无此商品");
        }

        exist.setQty(qty);
        cartItemMapper.updateById(exist);
        return list(userId);
    }

    @Transactional
    public CartVO remove(Long userId, Long productId) {
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId));
        return list(userId);
    }

    @Transactional
    public void clear(Long userId) {
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId));
    }

    public int count(Long userId) {
        if (userId == null) {
            return 0;
        }
        return cartItemMapper.sumQtyByUserId(userId);
    }

    public CartVO list(Long userId) {
        CartVO vo = new CartVO();
        if (userId == null) {
            return vo;
        }

        List<CartItemVO> items = cartItemMapper.selectListWithProduct(userId);
        List<CartItemVO> valid = new ArrayList<>();
        int totalCount = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItemVO item : items) {
            if (item.getName() == null) {
                cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
                        .eq(CartItem::getProductId, item.getProductId()));
                continue;
            }
            valid.add(item);
            int qty = item.getQty() == null ? 0 : item.getQty();
            totalCount += qty;
            if (item.getPrice() != null) {
                totalAmount = totalAmount.add(
                        item.getPrice().multiply(BigDecimal.valueOf(qty)));
            }
        }

        vo.setItems(valid);
        vo.setTotalCount(totalCount);
        vo.setTotalAmount(totalAmount);
        return vo;
    }

    private Product assertCanBuy(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException("商品未上架：" + product.getName());
        }
        if (product.getStock() == null || product.getStock() <= 0) {
            throw new BusinessException("库存不足：" + product.getName());
        }
        return product;
    }
}