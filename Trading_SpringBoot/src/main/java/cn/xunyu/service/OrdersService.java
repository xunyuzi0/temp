package cn.xunyu.service;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.OrdersQueryDto;
import cn.xunyu.pojo.entity.Orders;
import cn.xunyu.pojo.vo.OrdersVO;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/6 20:30
 * @description: 订单业务逻辑接口
 */
public interface OrdersService {
    
    Result<String> save (Orders ordersInsert);
    
    Result<String> batchDelete (List<Integer> ids);
    
    Result<String> update (Orders ordersUpdate);
    
    Result<List<OrdersVO>> query (OrdersQueryDto ordersQueryDto);
    
    Result<List<OrdersVO>> queryByUserBuy (OrdersQueryDto ordersQueryDto);
    
    Result<List<OrdersVO>> queryByUserSell (OrdersQueryDto ordersQueryDto);
}
