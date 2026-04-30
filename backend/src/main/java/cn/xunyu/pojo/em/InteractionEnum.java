package cn.xunyu.pojo.em;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author xunyu
 * @date 2025/12/3 12:09
 * @description: 互动行为枚举类
 */

@Getter
@AllArgsConstructor
public enum InteractionEnum {
    
    SAVE(1, "收藏"),
    VIEW(2, "浏览"),
    LOVE(3, "想要");
    
    
    /**
     * 状态
     */
    private final Integer type;
    /**
     * 描述
     */
    private final String detail;
}
