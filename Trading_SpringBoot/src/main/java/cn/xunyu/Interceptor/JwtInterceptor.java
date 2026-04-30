package cn.xunyu.Interceptor;

import cn.xunyu.context.LocalThreadHolder;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.utils.JwtUtil;
import com.alibaba.fastjson2.JSONObject;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.Writer;

/**
 * 思路：用户登录成功后，会得到后端生成的 token，前端会将token存储于本地
 * 随后的接口请求，都会在协议头带上token
 * 所有请求执行之前，都会被本拦截器拦截：token校验通过则正常放行请求，否则直接返回
 * <p>
 * jwt原理结构:
 * Header.Payload.Signature
 * Header：算法和类型信息
 * Payload：存储的用户数据（如用户ID、角色）
 * Signature：签名，用于验证 token 真实性
 *
 * @author xunyu
 * @description: token拦截器类，拦截请求并校验token是否有效
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {
    
    /**
     * 前置拦截,preHandle方法会在请求处理之前执行
     *
     * @param request  当前的HTTP请求
     * @param response 当前的HTTP响应
     * @param handler  当前请求的处理器
     * @return boolean 返回true则放行请求,反之则拦截请求
     * @throws Exception 异常
     */
    @Override
    public boolean preHandle (HttpServletRequest request,
                              HttpServletResponse response, Object handler)
            throws Exception {
        // 允许预检请求
        // 浏览器在发送跨域请求前会发送一个预检请求，预检请求是options请求
        String requestMethod = request.getMethod();
        if ("OPTIONS".equals(requestMethod)) {
            return true;
        }
        
        // 白名单请求
        // 登录、注册及错误、文件请求不做拦截
        String requestURI = request.getRequestURI();
        if (requestURI.contains("/login") ||
                requestURI.contains("/register") ||
                requestURI.contains("/error") ||
                requestURI.contains("/file") ||
                (requestURI.contains("/query")
                        && !requestURI.contains("/queryByUser")
                        && !requestURI.contains("/address/query")))
        {
            return true;
        }
        
        // 获取token
        String token = request.getHeader("token");
        // 解析token
        Claims claims = JwtUtil.fromToken(token);
        // 解析不成功，直接退回！无法访问后续资源！
        if (claims == null) {
            
            Result<String> error = ApiResult.error("身份认证异常，请先登录");
            
            // 设置响应类型为json
            response.setContentType("application/json;charset=UTF-8");
            // 获取输出流
            Writer stream = response.getWriter();
            // 将失败信息转换为json格式并输出
            stream.write(JSONObject.toJSONString(error));
            // 刷新输出流并关闭
            stream.flush();
            stream.close();
            
            return false;
        }
        
        // 通过上面的验证,解析成功
        // 获取用户ID、用户角色
        Integer userId = claims.get("id", Integer.class);
        Integer roleId = claims.get("role", Integer.class);
        // 将解析出来的用户ID、用户角色放置于LocalThread中，当前线程可用
        LocalThreadHolder.setUserId(userId, roleId);
        
        return true;
    }
}
