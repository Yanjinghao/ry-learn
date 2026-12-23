package com.sky.service;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;

/**
 * 工作台业务接口。
 */
public interface WorkspaceService {

    /** 今日营业数据。口径与第 17 天相同，时间范围是今天。 */
    BusinessDataVO getBusinessData();

    /** 订单总览：按状态计数。 */
    OrderOverViewVO getOrderOverView();

    /** 菜品总览：起售、停售数量。 */
    DishOverViewVO getDishOverView();

    /** 套餐总览：起售、停售数量。 */
    SetmealOverViewVO getSetmealOverView();
}