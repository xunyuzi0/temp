package cn.xunyu.controller;
import cn.xunyu.aop.Log;
import cn.xunyu.aop.Pager;
import cn.xunyu.aop.Protector;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.OrdersQueryDto;
import cn.xunyu.pojo.entity.Orders;
import cn.xunyu.pojo.vo.OrdersVO;
import cn.xunyu.service.OrdersService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/6 17:31
 * @description: 订单控制器类
 */

@RestController
@RequestMapping("/orders")
public class OrdersController {
    @Resource
    private OrdersService ordersService;

    /**
     * 订单新增
     *
     * @param ordersInsert 订单类
     * @return Result<String> 响应结果
     */
    @Protector
    @Log(detail = "订单新增操作")
    @PostMapping(value = "/save")
    @ResponseBody
    public Result<String> save (@RequestBody Orders ordersInsert) {
        return ordersService.save(ordersInsert);
    }

    /**
     * 批量订单删除
     *
     * @param ids 订单id的列表
     */
    @Protector
    @Log(detail = "订单删除操作")
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<String> batchDelete (@RequestBody List<Integer> ids) {
        return ordersService.batchDelete(ids);
    }

    /**
     * 订单修改
     *
     * @param ordersUpdate 订单类
     * @return Result<String> 响应结果
     */
    @Protector
    @Log(detail = "订单修改操作")
    @PutMapping(value = "/update")
    @ResponseBody
    public Result<String> update(@RequestBody Orders ordersUpdate) {
        return ordersService.update(ordersUpdate);
    }

    /**
     * 订单查询
     *
     * @param ordersQueryDto 订单查询参数类
     * @return Result<List<OrdersVO>> 响应结果
     */
    @Pager
    @Protector
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<OrdersVO>> query (@RequestBody OrdersQueryDto ordersQueryDto) {
        return ordersService.query(ordersQueryDto);
    }
    
    /**
     * 用户买入订单查询
     *
     * @return Result<List<OrdersVO>> 响应结果
     */
    @Protector
    @PostMapping(value = "/queryByUserBuy")
    @ResponseBody
    public Result<List<OrdersVO>> queryByUserBuy (@RequestBody OrdersQueryDto ordersQueryDto) {
        return ordersService.queryByUserBuy(ordersQueryDto);
    }
    
    /**
     * 用户卖出订单查询
     *
     * @return Result<List<OrdersVO>> 响应结果
     */
    @Protector
    @PostMapping(value = "/queryByUserSell")
    @ResponseBody
    public Result<List<OrdersVO>> queryByUserSell (@RequestBody OrdersQueryDto ordersQueryDto) {
        return ordersService.queryByUserSell(ordersQueryDto);
    }

}
