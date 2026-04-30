package cn.xunyu.pojo.em;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author xunyu
 * @description: 题型枚举类
 */
@Getter
@AllArgsConstructor
public enum PracticeTypeEnum {

    ONE_SELECTED(1, "单选题"),
    DOUBLE_SELECTED(2, "多选题"),
    WORD_PUT(3, "填空题"),
    JUDGEMENT(4, "判断题");

    /**
     * 类型
     */
    private final Integer type;
    /**
     * 描述
     */
    private final String detail;

}
