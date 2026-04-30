package cn.xunyu.mapper;
import cn.xunyu.pojo.dto.query.extend.InteractionQueryDto;
import cn.xunyu.pojo.dto.query.extend.ProductQueryDto;
import cn.xunyu.pojo.entity.Product;
import cn.xunyu.pojo.vo.ProductVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/11/9 19:44
 * @description: 商品持久化接口
 */

public interface ProductMapper {
    
    /**
     * 商品新增
     *
     * @param productInsert 商品信息
     * @return int 受影响行数
     */
    int save (Product productInsert);
    
    /**
     * 商品批量删除
     *
     * @param ids 商品ID列表
     */
    void batchDelete (@Param(value = "ids") List<Integer> ids);
    
    /**
     * 商品更新
     *
     * @param productUpdate 商品信息
     * @return int 受影响行数
     */
    int update (Product productUpdate);
    
    /**
     * 商品信息分页查询
     *
     * @param productQueryDto 分页查询参数
     * @return List<ProductVO>
     */
    List<ProductVO> query (ProductQueryDto productQueryDto);
    
    /**
     * 查询满足分页查询的记录总数
     *
     * @param productQueryDto 分页查询参数
     * @return int 数据总数
     */
    int queryCount (ProductQueryDto productQueryDto);
    
    
    /**
     * 根据用户互动行为查询商品
     * 例如查询用户a的收藏商品、浏览商品
     *
     * @param interactionQueryDto 查询参数
     * @return Result<List < ProductVO>> 查询到的互动行为列表
     */
    List<ProductVO> queryByUserInteraction (InteractionQueryDto interactionQueryDto);
}
