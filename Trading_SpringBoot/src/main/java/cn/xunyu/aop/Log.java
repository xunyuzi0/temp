package cn.xunyu.aop;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 将本注解添加在接口上,则调用接口方法时,会记录操作日志
 *
 * @author xunyu
 * @date 2025/12/15 3:52
 * @description: 操作日志注解
 */

@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Log {
    /**
     * 日志记录的描述信息
     */
    String detail() default "";
}
