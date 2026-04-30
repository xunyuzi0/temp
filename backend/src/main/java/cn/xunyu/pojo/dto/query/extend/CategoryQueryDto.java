package cn.xunyu.pojo.dto.query.extend;
import cn.xunyu.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @date 2025/10/20 2:50
 * @description: 商品类别查询Dto类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class CategoryQueryDto extends QueryDto {
    
    /**
     * 分类名
     */
    private String categoryName;
    
    /**
     * 是否启用
     */
    private Boolean isUse;
}
