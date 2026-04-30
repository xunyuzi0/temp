package cn.xunyu.context;

import java.util.HashMap;
import java.util.Map;

/**
 * 思路:为了保证线程的安全,使用ThreadLocal来存储用户信息.
 * 目的是不用每次都去请求数据库获取用户信息,而是直接从ThreadLocal中获取.
 * 减少了数据库的访问次数,提高了系统的性能.
 * 在通过拦截器后,将用户信息设置到ThreadLocal中.
 *
 * @author xunyu
 * @description: 基于ThreadLocal的用户身份支持器类
 */
public class LocalThreadHolder {
    
    /**
     * 此处Map<String, Integer> 定义了一个可以存储用户ID和用户角色信息的Map对象
     * 接着创建了一个存储数据类型为该Map的ThreadLocal对象USER_HOLDER
     * 在后面的静态方法中
     * 通过setUserId方法设置用户ID和用户角色信息到USER_HOLDER中
     * 并在getUserId方法获取用户ID和用户角色信息
     */
    private static final ThreadLocal<Map<String, Integer>> USER_HOLDER =
            new ThreadLocal<>();
    
    /**
     * 设置用户信息
     *
     * @param userId   用户ID
     * @param userRole 用户角色
     */
    public static void setUserId (Integer userId, Integer userRole) {
        Map<String, Integer> map = new HashMap<>();
        map.put("userId", userId);
        map.put("userRole", userRole);
        USER_HOLDER.set(map);
    }
    
    /**
     * 取出用户ID
     *
     * @return Integer 用户ID
     */
    public static Integer getUserId () {
        // 防止空指针异常
        if (USER_HOLDER.get() == null) {
            return null;
        }
        return USER_HOLDER.get().get("userId");
    }
    
    /**
     * 取出用户角色
     *
     * @return Integer 用户角色
     */
    public static Integer getUserRole () {
        return USER_HOLDER.get().get("userRole");
    }
    
    /**
     * 防止内存溢出，当前线程结束，释放资源
     */
    public static void clear () {
        USER_HOLDER.remove();
    }
    
}
