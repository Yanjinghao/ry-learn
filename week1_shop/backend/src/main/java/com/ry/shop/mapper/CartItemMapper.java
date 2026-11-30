package com.ry.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ry.shop.dto.cart.CartItemVO;
import com.ry.shop.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {

    @Select("SELECT COALESCE(SUM(qty), 0) FROM cart_item WHERE user_id = #{userId}")
    int sumQtyByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT
              c.product_id AS productId,
              p.name       AS name,
              p.price      AS price,
              p.stock      AS stock,
              c.qty        AS qty,
              p.cover_url  AS coverUrl,
              p.status     AS status
            FROM cart_item c
            LEFT JOIN product p ON p.id = c.product_id
            WHERE c.user_id = #{userId}
            ORDER BY c.id ASC
            """)
    List<CartItemVO> selectListWithProduct(@Param("userId") Long userId);
}