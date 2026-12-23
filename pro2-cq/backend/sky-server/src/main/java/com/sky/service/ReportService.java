package com.sky.service;

import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import javax.servlet.http.HttpServletResponse;

import java.time.LocalDate;

/**
 * 数据统计业务接口。
 * Controller 只调用这里的方法，具体怎么查库、怎么补 0，写在 ReportServiceImpl。
 */
public interface ReportService {

    /**
     * 营业额统计：返回连续日期，以及每天已完成订单的金额合计。
     */
    TurnoverReportVO turnoverStatistics(LocalDate begin, LocalDate end);

    /**
     * 用户统计：返回连续日期、每天新增用户、截至当天的用户总量。
     */
    UserReportVO userStatistics(LocalDate begin, LocalDate end);

    /**
     * 订单统计：返回连续日期、每天订单数、每天有效订单数，以及区间合计和完成率。
     */
    OrderReportVO ordersStatistics(LocalDate begin, LocalDate end);

    /**
     * 销量 Top10：返回这段时间卖得最多的 10 个商品名和份数。
     */
    SalesTop10ReportVO top10(LocalDate begin, LocalDate end);

    /**
     * 导出最近 30 天运营报表到响应流。
     */
    void exportBusinessData(HttpServletResponse response);
}