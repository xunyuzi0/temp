package cn.xunyu.mapper;
import cn.xunyu.pojo.dto.query.extend.InteractionQueryDto;
import cn.xunyu.pojo.entity.Interaction;
import cn.xunyu.pojo.vo.InteractionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/1 21:48
 * @description: 互动行为持久化接口
 */

public interface InteractionMapper {
    /**
     * 互动行为新增
     *
     * @param interactionInsert 互动行为信息
     * @return int 受影响行数
     */
    int save (Interaction interactionInsert);
    
    /**
     * 当前用户的互动行为删除
     *
     * @param interactionDelete 互动行为信息类
     */
    void deleteView (Interaction interactionDelete);
    
    /**
     * 当前用户的互动行为删除
     *
     * @param ids 互动行为ID列表
     */
    void batchDelete (@Param(value = "ids") List<Integer> ids);
    
    /**
     * 互动信息更新
     *
     * @param interactionUpdate 互动行为信息
     */
    void update (Interaction interactionUpdate);
    
    
    /**
     * 互动行为信息分页查询
     *
     * @param interactionQueryDto 分页查询参数
     * @return List<InteractionVO> 分页查询结果
     */
    List<InteractionVO> query (InteractionQueryDto interactionQueryDto);
    
    /**
     * 查询满足分页查询的记录总数
     *
     * @param interactionQueryDto 分页查询参数
     * @return int 数据总数
     */
    int queryCount (InteractionQueryDto interactionQueryDto);
}
