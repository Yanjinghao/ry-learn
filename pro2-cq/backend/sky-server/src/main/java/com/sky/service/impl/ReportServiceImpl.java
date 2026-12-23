package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.mapper.ReportMapper;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.net.URLEncoder;

/**
 * 数据统计业务实现。
 * 四个公开方法分别对应统计页的四块图：
 * 营业额、用户、订单、销量 Top10。
 */
@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;

    /** 生成 begin 到 end 的连续日期，含首尾。折线图必须用连续日期。 */
    private List<LocalDate> dateAxis(LocalDate begin, LocalDate end) {
        List<LocalDate> dates = new ArrayList<>();
        for (LocalDate d = begin; !d.isAfter(end); d = d.plusDays(1)) {
            dates.add(d);
        }
        return dates;
    }

    /** 某一天的开始时间：当天 00:00:00。 */
    private LocalDateTime startOf(LocalDate date) {
        return LocalDateTime.of(date, LocalTime.MIN);
    }

    /** 某一天的结束边界：次日 00:00:00。配合 SQL 的 < end。 */
    private LocalDateTime endExclusive(LocalDate end) {
        return LocalDateTime.of(end.plusDays(1), LocalTime.MIN);
    }

    /**
     * 营业额统计。
     * 页面：「营业额统计」。
     * 只统计已完成订单。没有订单的那天营业额为 0。
     */
    @Override
    public TurnoverReportVO turnoverStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dates = dateAxis(begin, end);

        List<Map<String, Object>> rows =
                reportMapper.turnoverByDay(startOf(begin), endExclusive(end));
        Map<String, String> turnoverMap = new HashMap<>();
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                String date = String.valueOf(row.get("orderDate"));
                Object value = row.get("turnover");
                turnoverMap.put(date, value == null ? "0" : value.toString());
            }
        }

        List<String> dateList = new ArrayList<>();
        List<String> turnoverList = new ArrayList<>();
        for (LocalDate d : dates) {
            String key = d.toString();
            dateList.add(key);
            turnoverList.add(turnoverMap.getOrDefault(key, "0"));
        }

        return TurnoverReportVO.builder()
                .dateList(String.join(",", dateList))
                .turnoverList(String.join(",", turnoverList))
                .build();
    }

    /**
     * 用户统计。
     * 页面：「用户统计」。
     * newUserList 是每天新注册人数。
     * totalUserList 是截至当天结束的用户总量。
     */
    @Override
    public UserReportVO userStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dates = dateAxis(begin, end);

        List<Map<String, Object>> rows =
                reportMapper.newUserByDay(startOf(begin), endExclusive(end));
        Map<String, Integer> newUserMap = new HashMap<>();
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                String date = String.valueOf(row.get("userDate"));
                Object value = row.get("newUser");
                newUserMap.put(date, value == null ? 0 : Integer.valueOf(value.toString()));
            }
        }

        List<String> dateList = new ArrayList<>();
        List<String> newUserList = new ArrayList<>();
        List<String> totalUserList = new ArrayList<>();
        for (LocalDate d : dates) {
            String key = d.toString();
            dateList.add(key);
            newUserList.add(String.valueOf(newUserMap.getOrDefault(key, 0)));
            Integer total = reportMapper.countUserBefore(endExclusive(d));
            totalUserList.add(String.valueOf(total == null ? 0 : total));
        }

        return UserReportVO.builder()
                .dateList(String.join(",", dateList))
                .newUserList(String.join(",", newUserList))
                .totalUserList(String.join(",", totalUserList))
                .build();
    }

    /**
     * 订单统计。
     * 页面：「订单统计」。
     * 每天给出全部订单数和有效订单数。
     * 另外返回区间合计，以及完成率 = 有效订单 / 全部订单。
     */
    @Override
    public OrderReportVO ordersStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dates = dateAxis(begin, end);
        LocalDateTime beginTime = startOf(begin);
        LocalDateTime endTime = endExclusive(end);

        Map<String, Integer> orderMap = new HashMap<>();
        List<Map<String, Object>> orderRows = reportMapper.orderCountByDay(beginTime, endTime);
        if (orderRows != null) {
            for (Map<String, Object> row : orderRows) {
                orderMap.put(String.valueOf(row.get("orderDate")),
                        Integer.valueOf(row.get("orderCount").toString()));
            }
        }

        Map<String, Integer> validMap = new HashMap<>();
        List<Map<String, Object>> validRows = reportMapper.validOrderCountByDay(beginTime, endTime);
        if (validRows != null) {
            for (Map<String, Object> row : validRows) {
                validMap.put(String.valueOf(row.get("orderDate")),
                        Integer.valueOf(row.get("orderCount").toString()));
            }
        }

        List<String> dateList = new ArrayList<>();
        List<String> orderCountList = new ArrayList<>();
        List<String> validOrderCountList = new ArrayList<>();
        for (LocalDate d : dates) {
            String key = d.toString();
            dateList.add(key);
            orderCountList.add(String.valueOf(orderMap.getOrDefault(key, 0)));
            validOrderCountList.add(String.valueOf(validMap.getOrDefault(key, 0)));
        }

        Integer total = reportMapper.countOrders(beginTime, endTime, null);
        Integer valid = reportMapper.countOrders(beginTime, endTime, 5);
        if (total == null) {
            total = 0;
        }
        if (valid == null) {
            valid = 0;
        }
        double rate = total == 0 ? 0D : valid * 1.0 / total;

        return OrderReportVO.builder()
                .dateList(String.join(",", dateList))
                .orderCountList(String.join(",", orderCountList))
                .validOrderCountList(String.join(",", validOrderCountList))
                .totalOrderCount(total)
                .validOrderCount(valid)
                .orderCompletionRate(rate)
                .build();
    }

    /**
     * 销量 Top10。
     * 页面：「销量排名TOP10」。
     * 不按天展开，只返回这段时间卖得最多的 10 个名字和份数。
     * 后端按销量从高到低；前端会再 reverse 一次，第一名才会画在柱状图最上面。
     */
    @Override
    public SalesTop10ReportVO top10(LocalDate begin, LocalDate end) {
        List<GoodsSalesDTO> list = reportMapper.top10(startOf(begin), endExclusive(end));
        List<String> names = new ArrayList<>();
        List<String> numbers = new ArrayList<>();
        if (list != null) {
            for (GoodsSalesDTO item : list) {
                names.add(item.getName());
                numbers.add(String.valueOf(item.getNumber()));
            }
        }
        return SalesTop10ReportVO.builder()
                .nameList(String.join(",", names))
                .numberList(String.join(",", numbers))
                .build();
    }

    /**
     * 把按天查询结果收成 Map，缺的日期后面按 0 处理。
     */
    private Map<String, Double> toDoubleMap(List<Map<String, Object>> rows, String dateKey, String valueKey) {
        Map<String, Double> map = new HashMap<>();
        if (rows == null) {
            return map;
        }
        for (Map<String, Object> row : rows) {
            Object value = row.get(valueKey);
            map.put(String.valueOf(row.get(dateKey)), value == null ? 0D : Double.valueOf(value.toString()));
        }
        return map;
    }

    private Map<String, Integer> toIntMap(List<Map<String, Object>> rows, String dateKey, String valueKey) {
        Map<String, Integer> map = new HashMap<>();
        if (rows == null) {
            return map;
        }
        for (Map<String, Object> row : rows) {
            Object value = row.get(valueKey);
            map.put(String.valueOf(row.get(dateKey)), value == null ? 0 : Integer.valueOf(value.toString()));
        }
        return map;
    }

    /**
     * 导出最近 30 天运营报表。
     * 口径和第 17 天相同：营业额、有效订单都只算 status = 5。
     */
    @Override
    public void exportBusinessData(HttpServletResponse response) {
        LocalDate end = LocalDate.now();
        LocalDate begin = end.minusDays(29);
        LocalDateTime beginTime = startOf(begin);
        LocalDateTime endTime = endExclusive(end);

        Map<String, Double> turnoverMap = toDoubleMap(
                reportMapper.turnoverByDay(beginTime, endTime), "orderDate", "turnover");
        Map<String, Integer> orderMap = toIntMap(
                reportMapper.orderCountByDay(beginTime, endTime), "orderDate", "orderCount");
        Map<String, Integer> validMap = toIntMap(
                reportMapper.validOrderCountByDay(beginTime, endTime), "orderDate", "orderCount");
        Map<String, Integer> newUserMap = toIntMap(
                reportMapper.newUserByDay(beginTime, endTime), "userDate", "newUser");

        double totalTurnover = 0D;
        int totalOrders = 0;
        int totalValid = 0;
        int totalNewUsers = 0;
        List<LocalDate> dates = dateAxis(begin, end);
        for (LocalDate d : dates) {
            String key = d.toString();
            totalTurnover += turnoverMap.getOrDefault(key, 0D);
            totalOrders += orderMap.getOrDefault(key, 0);
            totalValid += validMap.getOrDefault(key, 0);
            totalNewUsers += newUserMap.getOrDefault(key, 0);
        }
        double completionRate = totalOrders == 0 ? 0D : totalValid * 1.0 / totalOrders;
        double unitPrice = totalValid == 0 ? 0D : totalTurnover / totalValid;

        try (InputStream in = this.getClass().getClassLoader()
                .getResourceAsStream("templates/运营数据报表模板.xlsx")) {
            XSSFWorkbook workbook = new XSSFWorkbook(in);
            XSSFSheet sheet = workbook.getSheetAt(0);

            // 第 2 行写统计时间
            sheet.getRow(1).getCell(1).setCellValue("时间：" + begin + "至" + end);

            // 概览区
            sheet.getRow(3).getCell(2).setCellValue(totalTurnover);
            sheet.getRow(3).getCell(4).setCellValue(completionRate);
            sheet.getRow(3).getCell(6).setCellValue(totalNewUsers);
            sheet.getRow(4).getCell(2).setCellValue(totalValid);
            sheet.getRow(4).getCell(4).setCellValue(unitPrice);

            // 明细从 Excel 第 8 行开始，连续 30 天
            for (int i = 0; i < dates.size(); i++) {
                LocalDate d = dates.get(i);
                String key = d.toString();
                double dayTurnover = turnoverMap.getOrDefault(key, 0D);
                int dayOrders = orderMap.getOrDefault(key, 0);
                int dayValid = validMap.getOrDefault(key, 0);
                int dayNewUsers = newUserMap.getOrDefault(key, 0);
                double dayRate = dayOrders == 0 ? 0D : dayValid * 1.0 / dayOrders;
                double dayUnitPrice = dayValid == 0 ? 0D : dayTurnover / dayValid;

                XSSFRow row = sheet.getRow(7 + i);
                row.getCell(1).setCellValue(key);
                row.getCell(2).setCellValue(dayTurnover);
                row.getCell(3).setCellValue(dayValid);
                row.getCell(4).setCellValue(dayRate);
                row.getCell(5).setCellValue(dayUnitPrice);
                row.getCell(6).setCellValue(dayNewUsers);
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition",
                    "attachment;filename=" + URLEncoder.encode("运营数据报表.xlsx", "UTF-8"));
            ServletOutputStream out = response.getOutputStream();
            workbook.write(out);
            out.flush();
            workbook.close();
        } catch (Exception e) {
            throw new RuntimeException("导出运营数据报表失败", e);
        }
    }
}