package cn.xunyu.pojo.em;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author xunyu
 * @description: 审核状态枚举类
 */

@Getter
@AllArgsConstructor
public enum AuditStatusEnum {

    NO_AUDIT(1, "未审核"),
    HAVE_AUDIT(2, "已经审核");

    /**
     * 状态
     */
    private final Integer status;
    /**
     * 状态解释
     */
    private final String detail;


}
