package cn.xunyu.mapper;
import cn.xunyu.pojo.dto.query.extend.OrdersQueryDto;
import cn.xunyu.pojo.entity.Orders;
import cn.xunyu.pojo.vo.OrdersVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/6 20:49
 * @description: 订单持久化接口
 */
public interface OrdersMapper {
    
    /**
     * 订单新增
     *
     * @param ordersInsert 订单信息
     * @return int 受影响行数
     */
    int save (Orders ordersInsert);
    
    /**
     * 订单批量删除
     *
     * @param ids 订单ID列表
     */
    void batchDelete (@Param(value = "ids") List<Integer> ids);
    
    /**
     * 订单更新
     *
     * @param ordersUpdate 订单信息
     * @return int 受影响行数
     */
    int update (Orders ordersUpdate);
    
    /**
     * 订单信息分页查询
     *
     * @param ordersQueryDto 查询参数
     * @return List<OrdersVO>
     */
    List<OrdersVO> query (OrdersQueryDto ordersQueryDto);
    
    /**
     * 用户买入订单查询
     *
     * @param ordersQueryDto 查询参数
     * @return List<OrdersVO>
     */
    List<OrdersVO> queryByUserBuy (OrdersQueryDto ordersQueryDto);
    
    /**
     * 用户卖出订单查询
     *
     * @param ordersQueryDto 查询参数
     * @return List<OrdersVO>
     */
    List<OrdersVO> queryByUserSell (OrdersQueryDto ordersQueryDto);
    
    /**
     * 查询满足分页查询的记录总数
     *
     * @param ordersQueryDto 分页查询参数
     * @return int 数据总数
     */
    int queryCount (OrdersQueryDto ordersQueryDto);
}
