package cn.xunyu.controller;

import cn.xunyu.aop.Pager;
import cn.xunyu.context.LocalThreadHolder;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.UserAddressQueryDto;
import cn.xunyu.pojo.dto.update.UserAddressDTO;
import cn.xunyu.pojo.entity.UserAddress;
import cn.xunyu.service.UserAddressService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/24 2:18
 * @description: 用户收货地址控制器类
 */

@RestController
@RequestMapping("/address")
public class UserAddressController {
    
    @Resource
    private UserAddressService userAddressService;
    
    /**
     * 收货地址新增
     *
     * @param addressDTO 地址信息Dto
     * @return Result<String> 响应结果
     */
    @PostMapping(value = "/save")
    @ResponseBody
    public Result<String> save(@RequestBody UserAddressDTO addressDTO) {
        return userAddressService.save(addressDTO);
    }
    
    /**
     * 批量收货地址删除
     *
     * @param ids 地址id的列表
     * @return Result<String> 响应结果
     */
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<String> batchDelete(@RequestBody List<Integer> ids) {
        return userAddressService.batchDelete(ids);
    }
    
    /**
     * 收货地址修改
     *
     * @param addressDTO 地址信息Dto
     * @return Result<String> 响应结果
     */
    @PutMapping(value = "/update")
    @ResponseBody
    public Result<String> update(@RequestBody UserAddressDTO addressDTO) {
        return userAddressService.update(addressDTO);
    }
    
    /**
     * 收货地址查询 (我的地址)
     *
     * @param queryDto 查询参数类
     * @return Result<List<UserAddress>> 响应结果
     */
    @Pager
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<UserAddress>> query(@RequestBody UserAddressQueryDto queryDto) {
        return userAddressService.query(queryDto);
    }
}