package cn.xunyu.controller;

import cn.xunyu.aop.Log;
import cn.xunyu.aop.Pager;
import cn.xunyu.aop.Protector;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.UserQueryDto;
import cn.xunyu.pojo.dto.update.UserLoginDTO;
import cn.xunyu.pojo.dto.update.UserPasswordUpdateDTO;
import cn.xunyu.pojo.dto.update.UserRegisterDTO;
import cn.xunyu.pojo.dto.update.UserUpdateDTO;
import cn.xunyu.pojo.entity.User;
import cn.xunyu.pojo.vo.UserVO;
import cn.xunyu.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author xunyu
 * @description: 用户控制器类
 */

@RestController
@RequestMapping("/user")
public class UserController {
    
    @Resource
    private UserService userService;
    
    /**
     * 用户登录
     *
     * @param userLoginDTO 用户登录DTO
     * @return Result<Object> Object为携带token和角色的map对象
     */
    @PostMapping(value = "/login")
    @ResponseBody
    public Result<Object> login (@RequestBody UserLoginDTO userLoginDTO) {
        return userService.login(userLoginDTO);
    }
    
    /**
     * 用户注册
     *
     * @param userRegisterDTO 用户注册DTO
     * @return Result<String> 响应结果
     */
    @PostMapping(value = "/register")
    @ResponseBody
    public Result<String> register (
            @RequestBody UserRegisterDTO userRegisterDTO) {
        return userService.register(userRegisterDTO);
    }
    
    /**
     * token校验,并获取用户信息
     * 其中token校验是通过@Protector注解实现的
     * 通过了校验的用户可以访问该接口,获取用户信息并返回前端
     * <p>
     * 设计的优点:
     * 1. 解耦: controller只负责路由功能,service只负责业务逻辑,
     * 不再需要关心token校验等细节
     *
     * @return Result<UserVO> 用户信息VO
     */
    @Protector
    @GetMapping(value = "/auth")
    @ResponseBody
    public Result<UserVO> auth () {
        return userService.auth();
    }
    
    /**
     * 用户信息修改
     *
     * @param userUpdateDTO 修改信息入参
     * @return Result<String> 响应结果
     */
    @Protector
    @PutMapping(value = "/update")
    @ResponseBody
    public Result<String> update (
            @RequestBody UserUpdateDTO userUpdateDTO) {
        return userService.update(userUpdateDTO);
    }
    
    /**
     * 用户密码修改
     *
     * @param userPasswordUpdateDTO 修改信息入参
     * @return Result<String> 响应结果
     */
    @PutMapping(value = "/updatePwd")
    @ResponseBody
    public Result<String> updatePwd (
            @RequestBody UserPasswordUpdateDTO userPasswordUpdateDTO) {
        return userService.updatePwd(userPasswordUpdateDTO);
    }
    
    /**
     * 通过ID查询用户信息
     *
     * @param id 用户ID
     * @return Result<UserVO>
     */
    @Protector
    @GetMapping(value = "/getById/{id}")
    @ResponseBody
    public Result<UserVO> getById (@PathVariable Integer id) {
        return userService.getById(id);
    }
    
    /**
     * 后台新增用户
     *
     * @param userRegisterDTO 注册入参
     * @return Result<String> 响应结果
     */
    @Protector(role = "管理员")
    @PostMapping(value = "/insert")
    @ResponseBody
    public Result<String> insert (
            @RequestBody UserRegisterDTO userRegisterDTO) {
        return userService.insert(userRegisterDTO);
    }
    
    /**
     * 批量删除用户信息
     */
    @Protector(role = "管理员")
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<String> batchDelete (@RequestBody List<Integer> ids) {
        return userService.batchDelete(ids);
    }
    
    /**
     * 后台用户信息修改
     *
     * @param user 用户实体
     * @return Result<String> 响应结果
     */
    @Protector(role = "管理员")
    @PutMapping(value = "/backUpdate")
    @ResponseBody
    public Result<String> backUpdate (@RequestBody User user) {
        return userService.backUpdate(user);
    }
    
    /**
     * 查询用户数据
     *
     * @param userQueryDto 查询参数
     * @return Result<List < User>> 响应结果
     */
    @Pager
    @Protector(role = "管理员")
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<User>> query (
            @RequestBody UserQueryDto userQueryDto) {
        return userService.query(userQueryDto);
    }
}

