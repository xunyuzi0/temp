package cn.xunyu.exception;
/**
 * @author xunyu
 * @date 2025/11/6 20:49
 * @description: 自定义业务逻辑异常类
 */
public class BusinessException extends RuntimeException {
    
    /**
     * 构造方法
     * @param message 异常信息
     */
    public BusinessException(String message){
        super(message);
    }
    
    /**
     * 构造方法
     * @param message 异常信息
     * @param cause 异常原因
     */
    public BusinessException(String message , Throwable cause){
        super(message, cause);
    }
}
