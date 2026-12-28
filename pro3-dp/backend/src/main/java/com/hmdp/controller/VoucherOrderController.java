package com.hmdp.controller;


import com.hmdp.dto.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Api(tags = "优惠券订单接口")
@RestController
@RequestMapping("/voucher-order")
public class VoucherOrderController {
    @ApiOperation("秒杀优惠券")
    @PostMapping("seckill/{id}")
    public Result seckillVoucher(@ApiParam("优惠券id") @PathVariable("id") Long voucherId) {
        return Result.fail("功能未完成");
    }
}
