package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.BaseException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.OrderService;
import com.sky.service.ShopService;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private ShopService shopService;

    @Override
    @Transactional
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        Long userId = BaseContext.getCurrentId();

        // 1. 营业状态
        Integer shopStatus = shopService.getStatus();
        if (shopStatus == null || shopStatus != 1) {
            throw new BaseException("店铺已打烊");
        }

        // 2. 地址必须属于当前用户
        AddressBook addressBook = addressBookMapper.getById(
                AddressBook.builder()
                        .id(ordersSubmitDTO.getAddressBookId())
                        .userId(userId)
                        .build()
        );
        if (addressBook == null) {
            throw new AddressBookBusinessException("地址有误");
        }

        // 3. 购物车不能为空
        List<ShoppingCart> cartList = shoppingCartMapper.list(
                ShoppingCart.builder().userId(userId).build()
        );
        if (cartList == null || cartList.isEmpty()) {
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        // 4. 组装订单
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);

        // 从地址拷贝收货人、电话等；立刻清掉 id，防止地址 id 变成订单 id
        BeanUtils.copyProperties(addressBook, orders);
        orders.setId(null);

        orders.setAddressBookId(addressBook.getId());
        orders.setUserId(userId);
        orders.setOrderTime(LocalDateTime.now());
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setPayStatus(Orders.UN_PAID);
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setAddress(
                addressBook.getProvinceName()
                        + addressBook.getCityName()
                        + addressBook.getDistrictName()
                        + addressBook.getDetail()
        );

        // 金额：按购物车重算，不信前端 amount
        BigDecimal total = BigDecimal.ZERO;
        for (ShoppingCart cart : cartList) {
            total = total.add(cart.getAmount().multiply(new BigDecimal(cart.getNumber())));
        }
        // 若有打包费，按业务需要加上；课程常把 packAmount 一并计入
        if (ordersSubmitDTO.getPackAmount() != null) {
            total = total.add(new BigDecimal(ordersSubmitDTO.getPackAmount()));
        }
        orders.setAmount(total);

        // 5. 插入订单
        orderMapper.insert(orders);

        // 6. 购物车 → 订单明细
        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCart cart : cartList) {
            OrderDetail detail = new OrderDetail();
            BeanUtils.copyProperties(cart, detail);
            detail.setId(null);
            detail.setOrderId(orders.getId());
            orderDetailList.add(detail);
        }
        orderDetailMapper.insertBatch(orderDetailList);

        // 7. 清空当前用户购物车
        shoppingCartMapper.deleteByUserId(userId);

        // 8. 返回 VO
        return OrderSubmitVO.builder()
                .id(orders.getId())
                .orderNumber(orders.getNumber())
                .orderAmount(orders.getAmount())
                .orderTime(orders.getOrderTime())
                .build();
    }

    /**
     * 订单支付
     * 正式环境这里调用微信统一下单，把支付参数返回给小程序，订单仍是待付款。
     * 微信再回调 PayNotifyController，验签通过后才把订单改成已支付、待接单。
     * 本地没有商户号，所以这两步收成了现在这一个更新。
     */
    @Override
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) {
        Long userId = BaseContext.getCurrentId();

        // 1. 按订单号查，且必须是当前用户的
        Orders orders = orderMapper.getByNumber(ordersPaymentDTO.getOrderNumber());
        if (orders == null || !userId.equals(orders.getUserId())) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 2. 只有待付款 + 未支付才能继续
        if (!Orders.PENDING_PAYMENT.equals(orders.getStatus())
                || !Orders.UN_PAID.equals(orders.getPayStatus())) {
            throw new BaseException(MessageConstant.ORDER_STATUS_ERROR);
        }

        // 3. 更新为已支付、待接单
        Orders update = Orders.builder()
                .id(orders.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .payMethod(ordersPaymentDTO.getPayMethod())
                .build();
        int rows = orderMapper.paySuccess(update);
        if (rows == 0) {
            throw new BaseException(MessageConstant.ORDER_STATUS_ERROR);
        }

        // 4. 返回占位支付参数（真小程序不会用这些假值）
        return OrderPaymentVO.builder()
                .nonceStr("local")
                .paySign("local")
                .timeStamp(String.valueOf(System.currentTimeMillis() / 1000))
                .signType("RSA")
                .packageStr("prepay_id=local")
                .build();
    }
}