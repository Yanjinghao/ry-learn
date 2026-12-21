package com.sky.task;

import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 每分钟：取消超时未支付（下单超过 15 分钟仍待付款）
     */
    @Scheduled(cron = "0 * * * * ?")
    public void cancelTimeoutPayment() {
        int rows = orderMapper.cancelTimeoutPayment();
        if (rows > 0) {
            log.info("超时未支付自动取消订单 {} 条", rows);
        }
    }

    /**
     * 每分钟：派送中且下单超过 60 分钟 → 已完成
     */
    @Scheduled(cron = "0 * * * * ?")
    public void completeTimeoutDelivery() {
        int rows = orderMapper.completeTimeoutDelivery();
        if (rows > 0) {
            log.info("派送超时自动完成订单 {} 条", rows);
        }
    }
}