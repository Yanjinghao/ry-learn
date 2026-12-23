package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端工作台接口。
 * 页面对应：http://localhost:8888/#/dashboard
 */
@RestController
@RequestMapping("/admin/workspace")
public class WorkSpaceController {

    @Autowired
    private WorkspaceService workspaceService;

    /**
     * 今日营业数据。
     * 页面：「今日数据」：营业额、有效订单、完成率、客单价、新增用户。
     */
    @GetMapping("/businessData")
    public Result<BusinessDataVO> businessData() {
        return Result.success(workspaceService.getBusinessData());
    }

    /**
     * 订单总览。
     * 页面：「订单管理」：待接单、待派送、已完成、已取消、全部订单。
     */
    @GetMapping("/overviewOrders")
    public Result<OrderOverViewVO> overviewOrders() {
        return Result.success(workspaceService.getOrderOverView());
    }

    /**
     * 菜品总览。
     * 页面：「菜品总览」：已启售、已停售数量。
     */
    @GetMapping("/overviewDishes")
    public Result<DishOverViewVO> overviewDishes() {
        return Result.success(workspaceService.getDishOverView());
    }

    /**
     * 套餐总览。
     * 页面：「套餐总览」：已启售、已停售数量。
     */
    @GetMapping("/overviewSetmeals")
    public Result<SetmealOverViewVO> overviewSetmeals() {
        return Result.success(workspaceService.getSetmealOverView());
    }
}