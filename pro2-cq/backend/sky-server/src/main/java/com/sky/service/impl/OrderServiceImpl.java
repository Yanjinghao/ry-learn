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

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.exception.OrderBusinessException;
import com.sky.result.PageResult;
import com.sky.vo.OrderVO;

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

    @Override
    public PageResult pageQuery(int page, int pageSize, Integer status) {
        // 只包住订单主表查询。后面查明细不要再 startPage
        PageHelper.startPage(page, pageSize);

        OrdersPageQueryDTO dto = new OrdersPageQueryDTO();
        dto.setPage(page);
        dto.setPageSize(pageSize);
        dto.setStatus(status);
        dto.setUserId(BaseContext.getCurrentId());

        Page<Orders> ordersPage = orderMapper.pageQuery(dto);

        List<OrderVO> list = new ArrayList<>();
        if (ordersPage != null && ordersPage.getTotal() > 0) {
            for (Orders orders : ordersPage) {
                OrderVO vo = new OrderVO();
                BeanUtils.copyProperties(orders, vo);

                List<OrderDetail> details = orderDetailMapper.getByOrderId(orders.getId());
                // 鱼香肉丝*2, 单人套餐*1  这种格式
                vo.setOrderDishes(joinOrderDishes(details));
                vo.setOrderDetailList(details);
                list.add(vo);
            }
        }
        return new PageResult(ordersPage.getTotal(), list);
    }

    private String joinOrderDishes(List<OrderDetail> details) {
        StringBuilder sb = new StringBuilder();
        if (details != null) {
            for (OrderDetail d : details) {
                sb.append(d.getName()).append("*").append(d.getNumber()).append("；");
            }
        }
        return sb.toString();
    }

    @Override
    public OrderVO details(Long id) {
        Orders orders = orderMapper.getById(id);
        Long userId = BaseContext.getCurrentId();
        if (orders == null || !userId.equals(orders.getUserId())) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }

        List<OrderDetail> details = orderDetailMapper.getByOrderId(id);
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(orders, vo);
        vo.setOrderDetailList(details);
        vo.setOrderDishes(joinOrderDishes(details));
        return vo;
    }

    @Override
    @Transactional
    public void userCancelById(Long id, String cancelReason) throws Exception {
        Orders orders = orderMapper.getById(id);
        Long userId = BaseContext.getCurrentId();
        if (orders == null || !userId.equals(orders.getUserId())) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 已接单 / 派送中 / 已完成：不能取消
        if (orders.getStatus() > Orders.TO_BE_CONFIRMED) {
            throw new OrderBusinessException("订单已接单或已完成，不能取消");
        }

        // 已经取消：直接成功
        if (Orders.CANCELLED.equals(orders.getStatus())) {
            return;
        }

        Orders update = new Orders();
        update.setId(orders.getId());
        update.setStatus(Orders.CANCELLED);
        update.setCancelTime(LocalDateTime.now());
        update.setCancelReason(cancelReason == null || cancelReason.isEmpty() ? "用户取消" : cancelReason);

        // 已支付 → 退款标记。正式环境在这之前要调微信退款；本地只改这两列。
        if (Orders.PAID.equals(orders.getPayStatus())) {
            update.setPayStatus(Orders.REFUND);
        }

        orderMapper.update(update);
    }

    /**    (non-Javadoc)
     * 重新加购
     */
    @Override
    @Transactional
    public void repetition(Long id) {
        Orders orders = orderMapper.getById(id);
        Long userId = BaseContext.getCurrentId();
        if (orders == null || !userId.equals(orders.getUserId())) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }

        List<OrderDetail> details = orderDetailMapper.getByOrderId(id);
        for (OrderDetail detail : details) {
            ShoppingCart cond = ShoppingCart.builder()
                    .userId(userId)
                    .dishId(detail.getDishId())
                    .setmealId(detail.getSetmealId())
                    .dishFlavor(detail.getDishFlavor())
                    .build();
            List<ShoppingCart> existList = shoppingCartMapper.list(cond);
            if (existList != null && !existList.isEmpty()) {
                ShoppingCart exist = existList.get(0);
                exist.setNumber(exist.getNumber() + detail.getNumber());
                shoppingCartMapper.updateNumberById(exist);
            } else {
                ShoppingCart cart = new ShoppingCart();
                BeanUtils.copyProperties(detail, cart);
                cart.setId(null);
                cart.setUserId(userId);
                cart.setCreateTime(LocalDateTime.now());
                shoppingCartMapper.insert(cart);
            }
        }
    }

    /**    (non-Javadoc)
     * 只有待接单2, 已接单3, 派送中4 可以催单
     * @see com.sky.service.OrderService#reminder(java.lang.Long)
     */
    @Override
    public void reminder(Long id) {
        Orders orders = orderMapper.getById(id);
        Long userId = BaseContext.getCurrentId();
        if (orders == null || !userId.equals(orders.getUserId())) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }

        Integer status = orders.getStatus();
        if (!Orders.TO_BE_CONFIRMED.equals(status)
                && !Orders.CONFIRMED.equals(status)
                && !Orders.DELIVERY_IN_PROGRESS.equals(status)) {
            throw new OrderBusinessException("当前订单状态不能催单");
        }

        // 第 16 天在这里推送
    }
}