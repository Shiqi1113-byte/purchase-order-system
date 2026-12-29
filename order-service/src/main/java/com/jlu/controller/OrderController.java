package com.jlu.controller;

import com.github.pagehelper.PageInfo;
import com.jlu.common.Result;
import com.jlu.entity.BuyDto;
import com.jlu.entity.OrderQueryDto;
import com.jlu.entity.OrderVO;
import com.jlu.mapper.OrderMapper;
import com.jlu.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;
    // 使用 POST 请求，并通过 @RequestBody 接收 JSON 格式的复合对象
    @Autowired
    OrderMapper orderMapper;
    @PostMapping("/buy")
    @Operation(summary = "执行军备采购 (测试批量写入事务)")
    public Result<OrderVO> buyAmmo(@RequestBody @Validated BuyDto buyDto) {
        return Result.success(orderService.buyAmmo(buyDto));
    }
    // 业界规范：复杂查询条件通常也使用 POST，以便通过 @RequestBody 接收扁平的 JSON 参数块
    @PostMapping("/search")
    @Operation(summary = "多条件动态查询历史订单")
    public Result<PageInfo<OrderVO>> searchHistoricalOrders(@RequestBody @Validated OrderQueryDto queryDto) {
        // 直接透传给 Mapper，并用 Result 包装返回 (如果你的系统有 Result 包装类的话，没有就直接返回 List<OrderVO>)
        return Result.success(orderService.searchOrdersByPage(queryDto));
    }
}