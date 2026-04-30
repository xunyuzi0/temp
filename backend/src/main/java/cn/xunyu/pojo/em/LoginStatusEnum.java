package cn.xunyu.pojo.em;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author xunyu
 * @description: 登录状态枚举类
 */
@Getter
@AllArgsConstructor
public enum LoginStatusEnum {

    USE(false, "可登录"),
    BANK_USE(true, "登录状态异常");

    /**
     * 编码
     */
    private final Boolean flag;
    /**
     * 名成
     */
    private final String name;

}
