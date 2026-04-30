package cn.xunyu.exception;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.api.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 思路:捕获所有异常，向前端返回ApiResult对象
 *
 * @author xunyu
 * @date 2025/11/6 20:56
 * @description: 全局异常处理器类
 */

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 处理自定义业务逻辑异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        return ApiResult.error(e.getMessage());
    }
    
    /**
     * 处理参数校验异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<?> handleIllegalArgumentException(IllegalArgumentException e) {
        return ApiResult.error(e.getMessage());
    }
    
    /**
     * 处理系统异常
     */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        System.out.println("====================报错信息====================");
        log.error("系统异常:", e);  // 使用SLF4J等日志框架
        return ApiResult.error("系统异常");
    }
}
