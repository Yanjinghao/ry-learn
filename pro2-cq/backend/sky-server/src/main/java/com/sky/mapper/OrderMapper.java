package com.sky.mapper;

import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OrderMapper {

    void insert(Orders orders);

    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 按 id 更新；XML 里带 status 条件做乐观控制
     */
    int update(Orders orders);

    /**
     * 支付成功
     */
    int paySuccess(Orders orders);

    /**
     * 取消超时未支付订单
     */
    int cancelTimeoutPayment();

    /**
     * 派送超时自动完成
     */
    int completeTimeoutDelivery();
}