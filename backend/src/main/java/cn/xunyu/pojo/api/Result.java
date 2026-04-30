package cn.xunyu.pojo.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xunyu
 * @param <T> 泛型参数
 * @description: 通用响应封装类基类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {
    
    /**
     * 响应状态码
     */
    private Integer code;
    
    /**
     * 响应消息
     */
    private String msg;
    
    @Override
    public String toString () {
        return "Result{" + "code=" + code + ", msg='" + msg + '\'' + '}';
    }
    
}
