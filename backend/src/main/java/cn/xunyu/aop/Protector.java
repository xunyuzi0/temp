package cn.xunyu.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 思路:这是一个自定义注解,作用是配合ProtectorAspect切面类一起使用,对接口进行保护
 * 该注解加在接口上,接口自动鉴权,并解析用户身份信息
 * 只有符合用户身份的,才能使用具体接口功能
 *
 * @author xunyu
 * @description: 接口权限鉴定注解
 */
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Protector {
    
    /**
     * 角色名
     * 用于鉴权,具体的鉴权逻辑由具体的Aspect切面类实现
     *
     * @return String
     */
    String role () default "";
}
