package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

import java.time.LocalDate;

/**
 * 管理端数据统计接口。
 * 页面对应：http://localhost:8888/#/statistics
 * 四个方法都接收 begin、end，格式 yyyy-MM-dd。
 */
@RestController
@RequestMapping("/admin/report")
public class ReportController {

    @Autowired
    private ReportService reportService;

    /**
     * 营业额统计。
     * 页面：「营业额统计」折线图。
     * 返回 dateList、turnoverList。
     * 只统计 status = 5 的订单金额。
     */
    @GetMapping("/turnoverStatistics")
    public Result<TurnoverReportVO> turnoverStatistics(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(reportService.turnoverStatistics(begin, end));
    }

    /**
     * 用户统计。
     * 页面：「用户统计」折线图。
     * 返回 dateList、totalUserList、newUserList。
     */
    @GetMapping("/userStatistics")
    public Result<UserReportVO> userStatistics(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(reportService.userStatistics(begin, end));
    }

    /**
     * 订单统计。
     * 页面：「订单统计」折线图，以及完成率、有效订单、订单总数。
     * 返回每日订单数、每日有效订单数，以及三个合计字段。
     */
    @GetMapping("/ordersStatistics")
    public Result<OrderReportVO> ordersStatistics(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(reportService.ordersStatistics(begin, end));
    }

    /**
     * 销量排名 Top10。
     * 页面：「销量排名TOP10」柱状图。
     * 返回 nameList、numberList。
     * 只统计 status = 5 的订单明细份数。
     */
    @GetMapping("/top10")
    public Result<SalesTop10ReportVO> top10(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(reportService.top10(begin, end));
    }

    /**
     * 导出最近 30 天运营数据报表。
     * 页面：统计页「数据导出」。
     * 返回的是 xlsx 文件流，不是 Result。
     */
    @GetMapping("/export")
    public void export(HttpServletResponse response) {
        reportService.exportBusinessData(response);
    }
}