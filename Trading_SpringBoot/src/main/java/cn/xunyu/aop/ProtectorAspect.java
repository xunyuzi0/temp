package cn.xunyu.aop;

import cn.xunyu.context.LocalThreadHolder;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.em.RoleEnum;
import cn.xunyu.utils.AssertUtils;
import cn.xunyu.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * 核心设计思路：这是一个AOP切面类，本质上是一个拦截器
 * 1. 通过@Around注解拦截所有被@Protector注解标记的方法
 * 2. 在目标方法执行前进行JWT token验证和角色权限校验
 * 3. 验证通过后将用户信息存入ThreadLocal，供后续业务代码使用
 * 4. 执行目标方法，并在执行后清理ThreadLocal资源
 * 5. 如果验证失败，直接返回错误信息，目标方法不会被执行
 *
 * @author xunyu
 * @description: 接口权限鉴定注解切面类
 */

@Aspect
@Component
public class ProtectorAspect {
    
    /**
     * //@Around注解说明：
     * 这是一个环绕通知，会在目标方法执行前后都执行
     * "@annotation(cn.xunyu.aop.Protector)" 是切点表达式，表示只拦截被@Protector注解标记的方法
     * 当调用被@Protector注解的方法时，Spring AOP会先调用这个auth方法
     * 只有在这个方法中调用proceedingJoinPoint.proceed()，目标方法才会真正执行
     * <p>
     * 方法执行流程：
     * 1. 获取当前HTTP请求和token
     * 2. 解析JWT token获取用户信息
     * 3. 使用注入的protector注解获取角色信息
     * 4. 验证用户角色权限
     * 5. 将用户信息存入ThreadLocal
     * 6. 执行目标方法
     * 7. 清理ThreadLocal资源
     * 8. 返回结果
     *
     * @param joinPoint 连接点对象，封装了被拦截方法的所有信息
     *                  包含目标方法、方法参数、目标对象等信息
     *                  通过proceed()方法可以执行目标方法
     *                  通过getSignature()可以获取方法签名
     * @return Object
     * @author xunyu
     */
    @Around("@annotation(protector)")
    public Object auth (ProceedingJoinPoint joinPoint, Protector protector)
            throws Throwable {
        
        // 第一步:获取HTTP请求和token
        // RequestContextHolder是Spring提供的请求上下文持有器，通过ThreadLocal存储当前请求信息
        // 这里获取的是ServletRequestAttributes，它封装了HTTP请求和响应的相关信息
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        
        // 获取请求对象
        // 从请求属性中获取HttpServletRequest对象，这是Java Web标准的HTTP请求对象
        // 通过这个对象可以获取请求头、参数、会话等信息
        HttpServletRequest request = attributes.getRequest();
        
        // 从请求头中获取token
        // 从HTTP请求头中获取token，通常token放在Authorization头中，这里使用"token"作为头名称
        // 注意：在生产环境中，通常使用"Authorization"头，值为"Bearer {token}"格式
        String token = request.getHeader("token");
        // 验证token解析是否成功，如果解析失败（token无效、过期、签名错误等），返回认证失败
        AssertUtils.hasText(token, "身份认证失败，请先登录");
        
        // 第二步：解析和验证JWT Token
        // 使用JWT工具类解析token，返回Claims对象（JWT的payload部分）
        // Claims包含了JWT中存储的所有声明信息，如用户ID、角色、过期时间等
        Claims claims = JwtUtil.fromToken(token);
        AssertUtils.notNull(claims, "身份认证失败，请先登录");
        
        // 第三步：从JWT Claims中提取用户信息
        // 从JWT的claims中获取用户ID和角色信息，通常JWT的payload中会包含用户标识信息
        // 这里的"id"和"role"是JWT payload中的一个字段名，需要与生成token时使用的字段名一致
        Integer userId = claims.get("id", Integer.class);
        Integer roleId = claims.get("role", Integer.class);
        
        // 第四步：获取方法注解信息
        // 从注入的注解protector中获取角色信息
        String role = protector.role();
        
        // 第五步：验证用户角色权限
        // 如果注解中配置了角色，则进行验证
        if (!"".equals(role)) {
            // 将用户的角色ID转换为对应的角色枚举值，然后与注解要求的角色进行比较
            if (!Objects.equals(RoleEnum.ROLE(Math.toIntExact(roleId)), role)) {
                return ApiResult.error("无操作权限");
            }
        }
        // 第六步：存储用户上下文信息
        // 放在 ThreadLocal里面，当前线程都可用
        LocalThreadHolder.setUserId(userId, roleId);
        
        // 第七步：执行目标方法
        // 执行被拦截的方法,若不调用则被拦截的方法将被架空不执行（适用于缓存、限流等场景）
        Object result = joinPoint.proceed();
        
        // 第八步：清理ThreadLocal资源
        // 清理资源，防止线程泄漏
        LocalThreadHolder.clear();
        return result;
    }
    
}
