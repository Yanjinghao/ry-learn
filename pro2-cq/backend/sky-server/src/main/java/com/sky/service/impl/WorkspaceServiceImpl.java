package com.sky.service.impl;

import com.sky.mapper.ReportMapper;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * 工作台业务实现。
 */
@Service
public class WorkspaceServiceImpl implements WorkspaceService {

    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    private LocalDateTime todayStart() {
        return LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
    }

    private LocalDateTime tomorrowStart() {
        return LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.MIN);
    }

    private double sumTurnover(LocalDateTime begin, LocalDateTime end) {
        double total = 0D;
        List<Map<String, Object>> rows = reportMapper.turnoverByDay(begin, end);
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                Object value = row.get("turnover");
                if (value != null) {
                    total += Double.parseDouble(value.toString());
                }
            }
        }
        return total;
    }

    private int sumNewUsers(LocalDateTime begin, LocalDateTime end) {
        int total = 0;
        List<Map<String, Object>> rows = reportMapper.newUserByDay(begin, end);
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                Object value = row.get("newUser");
                if (value != null) {
                    total += Integer.parseInt(value.toString());
                }
            }
        }
        return total;
    }

    /**
     * 今日营业数据。
     * 营业额、有效订单只统计今天 status = 5 的订单。
     * 完成率 = 有效订单 / 今天全部订单。
     * 客单价 = 营业额 / 有效订单。
     */
    @Override
    public BusinessDataVO getBusinessData() {
        LocalDateTime begin = todayStart();
        LocalDateTime end = tomorrowStart();

        double turnover = sumTurnover(begin, end);
        Integer validOrderCount = reportMapper.countOrders(begin, end, 5);
        Integer totalOrderCount = reportMapper.countOrders(begin, end, null);
        int newUsers = sumNewUsers(begin, end);

        if (validOrderCount == null) {
            validOrderCount = 0;
        }
        if (totalOrderCount == null) {
            totalOrderCount = 0;
        }

        double orderCompletionRate = totalOrderCount == 0 ? 0D : validOrderCount * 1.0 / totalOrderCount;
        double unitPrice = validOrderCount == 0 ? 0D : turnover / validOrderCount;

        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .newUsers(newUsers)
                .build();
    }

    /**
     * 订单总览。
     * waitingOrders = 待接单，status = 2
     * deliveredOrders = 待派送，status = 3。名字容易误解，按页面文案填。
     * completedOrders = 已完成，status = 5
     * cancelledOrders = 已取消，status = 6
     * allOrders = 全部订单，不限状态
     */
    @Override
    public OrderOverViewVO getOrderOverView() {
        Integer waitingOrders = orderMapper.countByStatus(2);
        Integer deliveredOrders = orderMapper.countByStatus(3);
        Integer completedOrders = orderMapper.countByStatus(5);
        Integer cancelledOrders = orderMapper.countByStatus(6);
        Integer allOrders = orderMapper.countAll();
        return OrderOverViewVO.builder()
                .waitingOrders(waitingOrders == null ? 0 : waitingOrders)
                .deliveredOrders(deliveredOrders == null ? 0 : deliveredOrders)
                .completedOrders(completedOrders == null ? 0 : completedOrders)
                .cancelledOrders(cancelledOrders == null ? 0 : cancelledOrders)
                .allOrders(allOrders == null ? 0 : allOrders)
                .build();
    }

    /**
     * 菜品总览。
     * sold = 起售 status = 1
     * discontinued = 停售 status = 0
     */
    @Override
    public DishOverViewVO getDishOverView() {
        Integer sold = dishMapper.countByStatus(1);
        Integer discontinued = dishMapper.countByStatus(0);
        return DishOverViewVO.builder()
                .sold(sold == null ? 0 : sold)
                .discontinued(discontinued == null ? 0 : discontinued)
                .build();
    }

    /**
     * 套餐总览。口径与菜品相同。
     */
    @Override
    public SetmealOverViewVO getSetmealOverView() {
        Integer sold = setmealMapper.countByStatus(1);
        Integer discontinued = setmealMapper.countByStatus(0);
        return SetmealOverViewVO.builder()
                .sold(sold == null ? 0 : sold)
                .discontinued(discontinued == null ? 0 : discontinued)
                .build();
    }
}