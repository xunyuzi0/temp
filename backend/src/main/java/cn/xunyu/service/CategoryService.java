package cn.xunyu.service;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.CategoryQueryDto;
import cn.xunyu.pojo.entity.Category;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/10/20 2:55
 * @description: 商品类别业务逻辑接口
 */
public interface CategoryService {
    
    /**
     * 商品类别新增接口
     *
     * @param categoryInsert 商品类别实体类
     * @return Result<String>
     */
    Result<String> save (Category categoryInsert);
    
    /**
     * 商品类别批量删除接口
     *
     * @param ids 商品类别id列表
     * @return Result<String>
     */
    Result<String> batchDelete (List<Integer> ids);
    
    /**
     * 商品类别更新接口
     *
     * @param categoryUpdate 商品类别实体类
     * @return Result<String>
     */
    Result<String> update (Category categoryUpdate);
    
    /**
     * 商品类别查询接口
     *
     * @param categoryQueryDto 商品类别查询参数类
     * @return Result<List<Category>>
     */
    Result<List<Category>> query (CategoryQueryDto categoryQueryDto);
}
