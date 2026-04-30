package cn.xunyu.pojo.dto.query.extend;
import cn.xunyu.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @date 2025/12/1 21:25
 * @description: 互动行为查询条件类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class InteractionQueryDto extends QueryDto {
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 互动用户id
     * */
    private Integer userId;
    
    /**
     * 被互动商品id
     * */
    private Integer productId;
    
    /**
     * 互动行为类型（1：收藏 2：浏览 3：想要）
     * */
    private Integer type;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品分类ID
     */
    private Integer categoryId;
    
    /**
     * 商品新旧状态
     */
    private Integer newness;
    
    /**
     * 是否支持砍价
     */
    private Boolean isBargain;
    
    /**
     * 商品发布者ID
     */
    private Integer productUserId;
}
