package cn.xunyu.pojo.dto.query.extend;
import cn.xunyu.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @date 2025/11/9 18:57
 * @description: 商品查询Dto类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductQueryDto extends QueryDto {
    
    /**
     * 商品名
     */
    private String productName;
    
    /**
     * 所属商品类别ID
     */
    private Integer categoryId;
    
    /**
     * 用户ID
     */
    private Integer userId;
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 商品新旧状态
     */
    private Integer newness;
    
    /**
     * 是否支持砍价
     */
    private Boolean isBargain;
    
    /**
     * 是否随机查询
     */
    private Boolean isRandom;
}
