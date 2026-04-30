package cn.xunyu.service.impl;

import cn.xunyu.context.LocalThreadHolder;
import cn.xunyu.mapper.UserMapper;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.api.PageResult;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.UserQueryDto;
import cn.xunyu.pojo.dto.update.UserLoginDTO;
import cn.xunyu.pojo.dto.update.UserPasswordUpdateDTO;
import cn.xunyu.pojo.dto.update.UserRegisterDTO;
import cn.xunyu.pojo.dto.update.UserUpdateDTO;
import cn.xunyu.pojo.em.LoginStatusEnum;
import cn.xunyu.pojo.em.RoleEnum;
import cn.xunyu.pojo.em.WordStatusEnum;
import cn.xunyu.pojo.entity.User;
import cn.xunyu.pojo.vo.UserVO;
import cn.xunyu.service.UserService;
import cn.xunyu.utils.AssertUtils;
import cn.xunyu.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xunyu
 * @description: 用户逻辑实现类
 */

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    
    @Resource
    private UserMapper userMapper;
    
    /**
     * 用户登录
     * 使用AsserUtils进行参数校验
     *
     * @param userLoginDTO 用户登录DTO
     * @return Result<Object> Object为携带token和角色的map对象
     */
    @Override
    public Result<Object> login (UserLoginDTO userLoginDTO) {
        
        User user = userMapper.getByActive(User.builder()
                                                   .userAccount(
                                                           userLoginDTO.getUserAccount())
                                                   .build());
        
        AssertUtils.notNull(user, "账号不存在11");
        AssertUtils.equals(userLoginDTO.getUserPwd(), user.getUserPwd(), "密码错误");
        AssertUtils.isFalse(user.getIsLogin(), "登录状态异常");
        
        // 创建token
        String token = JwtUtil.toToken(user.getId(), user.getUserRole());
        
        // 登录成功,创建携带token和角色信息的map对象并返回
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("role", user.getUserRole());
        return ApiResult.success("登录成功", map);
    }
    
    /**
     * 用户注册
     *
     * @param userRegisterDTO 用户注册DTO
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> register (UserRegisterDTO userRegisterDTO) {
        
        User userQuery = userMapper.getByActive(User.builder()
                                                        .userAccount(
                                                                userRegisterDTO.getUserAccount())
                                                        .build());
        AssertUtils.isNull(userQuery, "账号已存在");
        
        // 保存用户信息
        User userInsert = User.builder()
                .userRole(RoleEnum.USER.getRole())
                .userName(userRegisterDTO.getUserName())
                .userAccount(userRegisterDTO.getUserAccount())
                .userAvatar(userRegisterDTO.getUserAvatar())
                .userPwd(userRegisterDTO.getUserPwd())
                .userEmail(userRegisterDTO.getUserEmail())
                .createTime(LocalDateTime.now())
                .isLogin(LoginStatusEnum.USE.getFlag())
                .isWord(WordStatusEnum.USE.getFlag())
                .build();
        userMapper.insert(userInsert);
        return ApiResult.success("注册成功");
    }
    
    /**
     * 查询用户信息并返回用户信息VO
     * 调用到此处时,已经被前面的拦截器拦截,并验证了token
     * 所以此处可以直接获取到用户ID
     *
     * @return Result<UserVO>
     */
    @Override
    public Result<UserVO> auth () {
        // 从本地线程中获取用户ID
        Integer userId = LocalThreadHolder.getUserId();
        // 根据用户ID查询用户信息
        User userQuery = User.builder()
                .id(userId)
                .build();
        User user = userMapper.getByActive(userQuery);
        AssertUtils.notNull(user, "用户不存在");
        
        // 创建一个用于返回的UserVO对象,并将用户信息复制到其中
        UserVO userVO = new UserVO().builder()
                .id(user.getId())
                .userAccount(user.getUserAccount())
                .userName(user.getUserName())
                .userAvatar(user.getUserAvatar())
                .userEmail(user.getUserEmail())
                .userRole(user.getUserRole())
                .isLogin(user.getIsLogin())
                .isWord(user.getIsWord())
                .createTime(user.getCreateTime())
                .build();
        return ApiResult.success(userVO);
    }
    
    /**
     * 用户信息修改
     *
     * @param userUpdateDTO 修改信息入参
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> update (UserUpdateDTO userUpdateDTO) {
        // 验证用户信息是否存在
        User userQuery = User.builder()
                .id(LocalThreadHolder.getUserId())
                .build();
        User userExisting = userMapper.getByActive(userQuery);
        AssertUtils.notNull(userExisting, "用户不存在");
        
        // 修改用户信息
        User userUpdate = User.builder()
                // 注意id不能修改,但是一定要设置,mapper根据id查询用户信息
                .id(LocalThreadHolder.getUserId())
                .userName(userUpdateDTO.getUserName())
                .userAvatar(userUpdateDTO.getUserAvatar())
                .userEmail(userUpdateDTO.getUserEmail())
                .build();
        userMapper.update(userUpdate);
        return ApiResult.success();
    }
    
    /**
     * 用户密码修改
     *
     * @param userPasswordUpdateDTO 修改信息入参
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> updatePwd (UserPasswordUpdateDTO userPasswordUpdateDTO) {
        
        String oldPwd = userPasswordUpdateDTO.getOldPwd();
        String newPwd = userPasswordUpdateDTO.getNewPwd();
        String againPwd = userPasswordUpdateDTO.getAgainPwd();
        AssertUtils.hasText(oldPwd, "原始密码输入不能为空");
        AssertUtils.hasText(newPwd, "新密码输入不能为空");
        AssertUtils.hasText(againPwd, "确认密码输入不能为空");
        AssertUtils.equals(newPwd, againPwd, "前后密码输入不一致");
        User user = userMapper.getByActive(User.builder()
                                                   .id(LocalThreadHolder.getUserId())
                                                   .build());
        AssertUtils.notNull(user, "用户不存在");
        AssertUtils.equals(user.getUserPwd(), oldPwd, "原始密码验证失败");
        
        user.setUserPwd(newPwd);
        userMapper.update(user);
        return ApiResult.success();
    }
    
    /**
     * 通过ID查询用户信息
     *
     * @param id 用户ID
     */
    @Override
    public Result<UserVO> getById (Integer id) {
        User user = userMapper.getByActive(User.builder()
                                                   .id(id)
                                                   .build());
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return ApiResult.success(userVO);
    }
    
    /**
     * 后台新增用户
     *
     * @param userRegisterDTO 注册入参
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> insert (UserRegisterDTO userRegisterDTO) {
        return register(userRegisterDTO);
    }
    
    /**
     * 后台批量删除用户
     */
    @Override
    public Result<String> batchDelete (List<Integer> ids) {
        userMapper.batchDelete(ids);
        return ApiResult.success();
    }
    
    /**
     * 后台修改用户信息
     *
     * @param user 信息实体
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> backUpdate (User user) {
        userMapper.update(user);
        return ApiResult.success();
    }
    
    /**
     * 后台分页查询用户数据
     *
     * @param userQueryDto 分页参数
     * @return Result<List < User>> 响应结果
     */
    @Override
    public Result<List<User>> query (UserQueryDto userQueryDto) {
        List<User> users = userMapper.query(userQueryDto);
        Integer count = userMapper.queryCount(userQueryDto);
        return PageResult.success(users, count);
    }
    
}
