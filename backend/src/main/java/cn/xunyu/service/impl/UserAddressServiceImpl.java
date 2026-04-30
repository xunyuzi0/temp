package cn.xunyu.service.impl;

import cn.xunyu.context.LocalThreadHolder;
import cn.xunyu.mapper.UserAddressMapper;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.UserAddressQueryDto;
import cn.xunyu.pojo.dto.update.UserAddressDTO;
import cn.xunyu.pojo.entity.UserAddress;
import cn.xunyu.service.UserAddressService;
import cn.xunyu.utils.AssertUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/24 16:43
 * @description: 用户收货地址业务逻辑实现类
 */

@Service
public class UserAddressServiceImpl implements UserAddressService {
    
    @Resource
    private UserAddressMapper userAddressMapper;
    
    /**
     * 收货地址新增实现
     *
     * @param addressDTO 地址Dto
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> save(UserAddressDTO addressDTO) {
        AssertUtils.hasText(addressDTO.getReceiverName(), "收货人不能为空");
        AssertUtils.hasText(addressDTO.getReceiverPhone(), "手机号不能为空");
        AssertUtils.hasText(addressDTO.getDetailAddress(), "详细地址不能为空");
        
        Integer userId = LocalThreadHolder.getUserId();
        
        // 如果设置为默认地址，先清除该用户其他的默认地址
        if (addressDTO.getIsDefault() != null && addressDTO.getIsDefault() == 1) {
            userAddressMapper.clearDefault(userId);
        }
        
        UserAddress userAddress = new UserAddress();
        BeanUtils.copyProperties(addressDTO, userAddress);
        userAddress.setUserId(userId);
        userAddress.setCreateTime(LocalDateTime.now());
        
        userAddressMapper.save(userAddress);
        return ApiResult.success("地址新增成功");
    }
    
    /**
     * 收货地址删除实现
     *
     * @param ids 地址id列表
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> batchDelete(List<Integer> ids) {
        userAddressMapper.batchDelete(ids);
        return ApiResult.success("地址删除成功");
    }
    
    /**
     * 收货地址更新实现
     *
     * @param addressDTO 地址Dto
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> update(UserAddressDTO addressDTO) {
        AssertUtils.notNull(addressDTO.getId(), "地址ID不能为空");
        Integer userId = LocalThreadHolder.getUserId();
        
        // 如果设置为默认地址，先清除该用户其他的默认地址
        if (addressDTO.getIsDefault() != null && addressDTO.getIsDefault() == 1) {
            userAddressMapper.clearDefault(userId);
        }
        
        UserAddress userAddress = new UserAddress();
        BeanUtils.copyProperties(addressDTO, userAddress);
        // 确保只能更新自己的地址（这里也可以在SQL里加 user_id = #{userId} 限制）
        userAddress.setUserId(userId);
        
        userAddressMapper.update(userAddress);
        return ApiResult.success("地址更新成功");
    }
    
    /**
     * 收货地址查询实现
     *
     * @param queryDto 查询参数类
     * @return Result<List<UserAddress>> 查询到的地址列表
     */
    @Override
    public Result<List<UserAddress>> query(UserAddressQueryDto queryDto) {
        // 获取当前用户ID
        queryDto.setUserId(LocalThreadHolder.getUserId());
        System.out.println("当前登录用户ID: " + LocalThreadHolder.getUserId());
        
        int totalCount = userAddressMapper.queryCount(queryDto);
        List<UserAddress> addressList = userAddressMapper.query(queryDto);
        return ApiResult.success(addressList, totalCount);
    }
}