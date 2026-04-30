package cn.xunyu.pojo.entity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xunyu
 * @date 2025/10/19 21:42
 * @description: 商品类别表实体类
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Category {
    
    /**
     * 商品类别id
     */
    private Integer id;
    
    /**
     * 商品类别
     */
    private String categoryName;
    
    /**
     * 是否启用（用于首页推荐）
     */
    private Boolean isUse;
    
}
