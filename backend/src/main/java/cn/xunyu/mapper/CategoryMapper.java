package cn.xunyu.mapper;
import cn.xunyu.pojo.dto.query.extend.CategoryQueryDto;
import cn.xunyu.pojo.entity.Category;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/10/21 8:31
 * @description: 商品类别持久化接口
 */

public interface CategoryMapper {
    
    /**
     * 商品类别新增
     *
     * @param categoryInsert 商品类别信息
     * @return int 受影响行数
     */
    int save (Category categoryInsert);
    
    /**
     * 商品类别批量删除
     *
     * @param ids 商品类别ID列表
     */
    void batchDelete (@Param(value = "ids") List<Integer> ids);
    
    /**
     * 商品类别更新
     *
     * @param categoryUpdate 商品类别信息
     * @return int 受影响行数
     */
    int update (Category categoryUpdate);
    
    /**
     * 商品类别信息分页查询
     *
     * @param categoryQueryDto 分页查询参数
     * @return List<Category>
     */
    List<Category> query (CategoryQueryDto categoryQueryDto);
    
    /**
     * 查询满足分页查询的记录总数
     *
     * @param categoryQueryDto 分页查询参数
     * @return int 数据总数
     */
    int queryCount (CategoryQueryDto categoryQueryDto);
    
}
