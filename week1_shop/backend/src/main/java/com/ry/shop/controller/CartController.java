package com.ry.shop.controller;

import com.ry.shop.common.Log;
import com.ry.shop.common.RequiresPermission;
import com.ry.shop.common.Result;
import com.ry.shop.dto.cart.CartItemAddRequest;
import com.ry.shop.dto.cart.CartItemUpdateRequest;
import com.ry.shop.dto.cart.CartVO;
import com.ry.shop.service.CartService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@Tag(name = "购物车")
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    private Long uid(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    @GetMapping
    @RequiresPermission("order:list")
    public Result<CartVO> list(HttpServletRequest request) {
        return Result.ok(cartService.list(uid(request)));
    }

    @GetMapping("/count")
    @RequiresPermission("order:list")
    public Result<Integer> count(HttpServletRequest request) {
        return Result.ok(cartService.count(uid(request)));
    }

    @PostMapping
    @RequiresPermission("order:list")
    @Log("加入购物车")
    public Result<CartVO> add(@RequestBody @Valid CartItemAddRequest body,
                              HttpServletRequest request) {
        return Result.ok(cartService.add(uid(request), body.getProductId(), body.getQty()));
    }

    @PutMapping("/{productId}")
    @RequiresPermission("order:list")
    public Result<CartVO> updateQty(@PathVariable Long productId,
                                    @RequestBody @Valid CartItemUpdateRequest body,
                                    HttpServletRequest request) {
        return Result.ok(cartService.updateQty(uid(request), productId, body.getQty()));
    }

    @DeleteMapping("/{productId}")
    @RequiresPermission("order:list")
    public Result<CartVO> remove(@PathVariable Long productId, HttpServletRequest request) {
        return Result.ok(cartService.remove(uid(request), productId));
    }

    @DeleteMapping
    @RequiresPermission("order:list")
    public Result<Void> clear(HttpServletRequest request) {
        cartService.clear(uid(request));
        return Result.ok();
    }
}