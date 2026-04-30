package cn.xunyu.pojo.api;

import lombok.Getter;
import lombok.Setter;

/**
 * @param <T> 泛型
 * @author xunyu
 * @description: 通用响应封装类
 */

@Setter
@Getter
public class ApiResult<T> extends Result<T> {
    
    /**
     * 响应泛型数据
     */
    private T data;
    
    /**
     * 数据总数，分页使用
     */
    private Integer total;
    
    /**
     * 构造方法
     * 只传入状态码
     *
     * @param code 状态码
     */
    public ApiResult (Integer code) {
        super(code, "操作成功");
    }
    
    /**
     * 重载构造方法
     * 传入状态码和消息
     *
     * @param code 状态码
     * @param msg  消息
     */
    public ApiResult (Integer code, String msg) {
        super(code, msg);
    }
    
    /**
     * 重载构造方法
     * 传入状态码、消息和数据
     *
     * @param code 状态码
     * @param msg  消息
     * @param data 数据
     */
    public ApiResult (Integer code, String msg, T data) {
        super(code, msg);
        this.data = data;
    }
    
    /**
     * 重载构造方法
     * 传入数据和数据总数
     *
     * @param data  数据
     * @param total 数据总数
     */
    public ApiResult (T data, Integer total) {
        this.data = data;
        this.total = total;
    }
    
    /**
     * 重载构造方法
     * 传入状态码、消息、数据和数据总数
     *
     * @param code  状态码
     * @param msg   消息
     * @param data  数据
     * @param total 数据总数
     */
    public ApiResult (Integer code, String msg, T data, Integer total) {
        super(code, msg);
        this.data = data;
        this.total = total;
    }
    
    /**
     * 静态工厂方法
     * 成功响应，返回状态码200，无数据
     *
     * @return 响应对象
     */
    public static <T> Result<T> success () {
        ApiResult<T> result = new ApiResult<>(ResultCode.REQUEST_SUCCESS.getCode());
        result.setData(null);
        return result;
    }
    
    /**
     * 静态工厂方法
     * 成功响应，返回状态码200，数据
     *
     * @param data 数据
     * @return 响应对象
     */
    public static <T> Result<T> success (T data) {
        ApiResult<T> result = new ApiResult<>(ResultCode.REQUEST_SUCCESS.getCode());
        result.setData(data);
        return result;
    }
    
    /**
     * 静态工厂方法
     * 成功分页响应，返回状态码200，数据，数据总数
     *
     * @param data  数据列表，泛型
     * @param total 总页
     * @param <T>   泛型
     * @return 响应对象
     */
    public static <T> Result<T> success (T data, Integer total) {
        ApiResult<T> result = new ApiResult<>(ResultCode.REQUEST_SUCCESS.getCode());
        result.setData(data);
        result.setTotal(total);
        return result;
    }
    
    /**
     * 静态工厂方法
     * 成功响应，返回状态码200，消息
     *
     * @param msg 消息
     * @return 响应对象
     */
    public static <T> Result<T> success (String msg) {
        return new Result<>(ResultCode.REQUEST_SUCCESS.getCode(), msg);
    }
    
    /**
     * 静态工厂方法
     * 成功响应，返回状态码200，消息和数据
     *
     * @param msg  消息
     * @param data 数据
     * @return 响应对象
     */
    public static <T> Result<T> success (String msg, T data) {
        return new ApiResult<T>(ResultCode.REQUEST_SUCCESS.getCode(), msg, data);
    }
    
    /**
     * 静态工厂方法
     * 失败响应，返回状态码400，消息
     *
     * @param msg 消息
     * @return 响应对象
     */
    public static <T> Result<T> error (String msg) {
        return new Result<T>(ResultCode.REQUEST_ERROR.getCode(), msg);
    }
}
