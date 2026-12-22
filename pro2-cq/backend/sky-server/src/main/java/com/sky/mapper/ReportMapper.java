package com.sky.mapper;

import com.sky.dto.GoodsSalesDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 数据统计用的数据库查询。
 */
@Mapper
public interface ReportMapper {

    /** 按天汇总营业额。只统计 status = 5。 */
    List<Map<String, Object>> turnoverByDay(@Param("begin") LocalDateTime begin,
                                            @Param("end") LocalDateTime end);

    /** 按天统计新增用户。 */
    List<Map<String, Object>> newUserByDay(@Param("begin") LocalDateTime begin,
                                          @Param("end") LocalDateTime end);

    /** 统计 create_time 早于 end 的用户总数。 */
    Integer countUserBefore(@Param("end") LocalDateTime end);

    /** 按天统计全部订单数，不限状态。 */
    List<Map<String, Object>> orderCountByDay(@Param("begin") LocalDateTime begin,
                                              @Param("end") LocalDateTime end);

    /** 按天统计有效订单数。有效订单 = status = 5。 */
    List<Map<String, Object>> validOrderCountByDay(@Param("begin") LocalDateTime begin,
                                                   @Param("end") LocalDateTime end);

    /**
     * 统计某个时间范围内的订单数。
     * status 为 null 统计全部；为 5 统计有效订单。
     */
    Integer countOrders(@Param("begin") LocalDateTime begin,
                        @Param("end") LocalDateTime end,
                        @Param("status") Integer status);

    /**
     * 销量 Top10。
     * 只统计已完成订单的明细份数，按商品名合并，从高到低取前 10。
     */
    List<GoodsSalesDTO> top10(@Param("begin") LocalDateTime begin,
                              @Param("end") LocalDateTime end);
}