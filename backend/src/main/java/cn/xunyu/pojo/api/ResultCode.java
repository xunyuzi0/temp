package cn.xunyu.pojo.api;

import lombok.Getter;

/**
 * @author xunyu
 * @description: 通用响应码枚举类
 */

@Getter
public enum ResultCode {
    
    /**
     * 请求成功码
     */
    REQUEST_SUCCESS(200),
    
    /**
     * 请求失败码
     */
    REQUEST_ERROR(400);
    
    private Integer code;
    
    ResultCode (Integer code) {
        this.code = code;
    }
    
    @Override
    public String toString () {
        return "ResultCode{" + "code=" + code + '}';
    }
    
    public void setCode (Integer code) {
        this.code = code;
    }
}
