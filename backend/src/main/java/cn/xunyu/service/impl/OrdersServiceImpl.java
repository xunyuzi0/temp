package cn.xunyu.service.impl;
import cn.xunyu.context.LocalThreadHolder;
import cn.xunyu.mapper.OrdersMapper;
import cn.xunyu.mapper.ProductMapper;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.OrdersQueryDto;
import cn.xunyu.pojo.dto.query.extend.ProductQueryDto;
import cn.xunyu.pojo.entity.Orders;
import cn.xunyu.pojo.vo.OrdersVO;
import cn.xunyu.pojo.vo.ProductVO;
import cn.xunyu.service.OrdersService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/6 20:37
 * @description: 订单业务逻辑实现类
 */

@Service
public class OrdersServiceImpl implements OrdersService {
    
    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private ProductMapper productMapper;
    
    /**
     * 订单新增实现
     *
     * @param ordersInsert 订单实体类
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> save (Orders ordersInsert) {
        // 设置买家用户id
        ordersInsert.setBuyUserId(LocalThreadHolder.getUserId());
        
        // 设置卖家用户id
        // 先通过商品id查询卖家用户id
        ProductQueryDto productQueryDto =new ProductQueryDto();
        productQueryDto.setId(ordersInsert.getProductId());
        List<ProductVO> productList = productMapper.query(productQueryDto);
        ordersInsert.setSellUserId(productList.get(0).getUserId());
        
        // 设置订单默认未付款状态
        ordersInsert.setTradeStatus(false);
        // 设置订单默认未退款状态
        ordersInsert.setRefundStatus(false);
        // 设置订单默认未退款确认状态
        ordersInsert.setRefundConfirm(false);
        // 设置订单创建时间
        ordersInsert.setCreateTime(LocalDateTime.now());
        ordersMapper.save(ordersInsert);
        return ApiResult.success("订单新增成功");
    }
    
    /**
     * 订单删除实现
     *
     * @param ids 订单id列表
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> batchDelete (List<Integer> ids) {
        ordersMapper.batchDelete(ids);
        return ApiResult.success("订单删除成功");
    }
    
    /**
     * 订单更新实现
     *
     * @param ordersUpdate 订单实体类
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> update (Orders ordersUpdate) {
        if(ordersUpdate.getTradeStatus() != null ){
            ordersUpdate.setTradeTime(LocalDateTime.now());
        }
        if(ordersUpdate.getRefundStatus() != null ){
            ordersUpdate.setRefundTime(LocalDateTime.now());
        }
        if(ordersUpdate.getRefundConfirm() != null ){
            ordersUpdate.setRefundConfirmTime(LocalDateTime.now());
        }
        ordersMapper.update(ordersUpdate);
        return ApiResult.success("订单更新成功");
    }
    
    /**
     * 订单查询实现
     *
     * @param ordersQueryDto 订单查询参数类
     * @return Result<List<OrdersVO>> 查询到的订单列表
     */
    @Override
    public Result<List<OrdersVO>> query (OrdersQueryDto ordersQueryDto) {
        int totalCount = ordersMapper.queryCount(ordersQueryDto);
        List<OrdersVO> ordersList = ordersMapper.query(ordersQueryDto);
        return ApiResult.success(ordersList, totalCount);
    }
    
    /**
     * 用户买入订单查询
     *
     * @return Result<List<OrdersVO>> 查询到的订单列表
     */
    @Override
    public Result<List<OrdersVO>> queryByUserBuy (OrdersQueryDto ordersQueryDto) {
        // 设置买家用户id
        ordersQueryDto.setBuyUserId(LocalThreadHolder.getUserId());
        List<OrdersVO> ordersList = ordersMapper.queryByUserBuy(ordersQueryDto);
        return ApiResult.success(ordersList);
    }
    
    /**
     * 用户卖出订单查询
     *
     * @return Result<List<OrdersVO>> 查询到的订单列表
     */
    @Override
    public Result<List<OrdersVO>> queryByUserSell (OrdersQueryDto ordersQueryDto) {
        // 设置卖家用户id
        ordersQueryDto.setSellUserId(LocalThreadHolder.getUserId());
        List<OrdersVO> ordersList = ordersMapper.queryByUserSell(ordersQueryDto);
        return ApiResult.success(ordersList);
    }
}
