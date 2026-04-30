package cn.xunyu.mapper;

import cn.xunyu.pojo.dto.query.extend.UserAddressQueryDto;
import cn.xunyu.pojo.entity.UserAddress;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/24 8:31
 * @description: 用户收货地址持久化接口
 */

public interface UserAddressMapper {
    
    /**
     * 地址新增
     *
     * @param userAddress 地址信息
     * @return int 受影响行数
     */
    int save(UserAddress userAddress);
    
    /**
     * 地址批量删除
     *
     * @param ids 地址ID列表
     */
    void batchDelete(@Param(value = "ids") List<Integer> ids);
    
    /**
     * 地址更新
     *
     * @param userAddress 地址信息
     * @return int 受影响行数
     */
    int update(UserAddress userAddress);
    
    /**
     * 清除指定用户的默认地址状态
     *
     * @param userId 用户ID
     */
    void clearDefault(@Param("userId") Integer userId);
    
    /**
     * 地址信息分页查询
     *
     * @param queryDto 分页查询参数
     * @return List<UserAddress>
     */
    List<UserAddress> query(UserAddressQueryDto queryDto);
    
    /**
     * 查询满足分页查询的记录总数
     *
     * @param queryDto 分页查询参数
     * @return int 数据总数
     */
    int queryCount(UserAddressQueryDto queryDto);
    
}