package cn.xunyu.service;

import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.UserQueryDto;
import cn.xunyu.pojo.dto.update.UserLoginDTO;
import cn.xunyu.pojo.dto.update.UserPasswordUpdateDTO;
import cn.xunyu.pojo.dto.update.UserRegisterDTO;
import cn.xunyu.pojo.dto.update.UserUpdateDTO;
import cn.xunyu.pojo.entity.User;
import cn.xunyu.pojo.vo.UserVO;

import java.util.List;
import java.util.Map;

/**
 * @author xunyu
 * @description: 用户逻辑接口
 */

public interface UserService {
    
    /**
     * 登录
     *
     * @param userLoginDTO 用户登录DTO
     * @return Result<Object> Object为携带token和角色的map对象
     */
    Result<Object> login (UserLoginDTO userLoginDTO);
    
    /**
     * 注册
     *
     * @param userRegisterDTO 用户注册DTO
     * @return Result<String>
     */
    Result<String> register (UserRegisterDTO userRegisterDTO);
    
    /**
     * token校验,并获取用户信息
     *
     * @return Result<UserVO> 用户信息VO
     */
    Result<UserVO> auth ();
    
    /**
     * 更新用户信息
     *
     * @param userUpdateDTO 用户更新DTO
     * @return Result<String>
     */
    Result<String> update (UserUpdateDTO userUpdateDTO);
    
    /**
     * 更新密码
     *
     * @param map 包含旧密码和新密码的map
     * @return Result<String>
     */
    Result<String> updatePwd (UserPasswordUpdateDTO userPasswordUpdateDTO);
    
    /**
     * 根据id查询用户信息
     *
     * @param id 用户id
     * @return Result<UserVO>
     */
    Result<UserVO> getById (Integer id);
    
    /**
     * 后台新增用户
     *
     * @param userRegisterDTO 用户注册DTO
     * @return Result<String>
     */
    Result<String> insert (UserRegisterDTO userRegisterDTO);
    
    /**
     * 后台批量删除用户
     *
     * @param ids 用户id列表
     * @return Result<String>
     */
    Result<String> batchDelete (List<Integer> ids);
    
    /**
     * 后台更新用户信息
     *
     * @param user 用户实体类
     * @return Result<String>
     */
    Result<String> backUpdate (User user);
    
    /**
     * 后台查询用户列表
     *
     * @param userQueryDto 用户查询DTO
     * @return Result<List < User>>
     */
    Result<List<User>> query (UserQueryDto userQueryDto);
    
}
