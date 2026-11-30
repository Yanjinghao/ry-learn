package com.ry.shop.dto.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CartItemUpdateRequest {

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为 1")
    private Integer qty;

    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }
}