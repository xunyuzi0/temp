package cn.xunyu.pojo.vo;
import cn.xunyu.pojo.entity.Interaction;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @date 2025/12/12 5:46
 * @description: 互动行为出参VO类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class InteractionVO extends Interaction {
    /**
     * 用户头像
     */
    private String userAvatar;
    
    /**
     * 用户名称
     */
    private String userName;
    
    /**
     * 商品名称
     */
    private String productName;
    
}
