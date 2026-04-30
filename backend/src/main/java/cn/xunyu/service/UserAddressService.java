package cn.xunyu.service;

import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.UserAddressQueryDto;
import cn.xunyu.pojo.dto.update.UserAddressDTO;
import cn.xunyu.pojo.entity.UserAddress;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/24 2:55
 * @description: 用户收货地址业务逻辑接口
 */
public interface UserAddressService {
    
    /**
     * 收货地址新增接口
     *
     * @param addressDTO 地址Dto
     * @return Result<String>
     */
    Result<String> save(UserAddressDTO addressDTO);
    
    /**
     * 收货地址批量删除接口
     *
     * @param ids 地址id列表
     * @return Result<String>
     */
    Result<String> batchDelete(List<Integer> ids);
    
    /**
     * 收货地址更新接口
     *
     * @param addressDTO 地址Dto
     * @return Result<String>
     */
    Result<String> update(UserAddressDTO addressDTO);
    
    /**
     * 收货地址查询接口
     *
     * @param queryDto 查询参数类
     * @return Result<List<UserAddress>>
     */
    Result<List<UserAddress>> query(UserAddressQueryDto queryDto);
}