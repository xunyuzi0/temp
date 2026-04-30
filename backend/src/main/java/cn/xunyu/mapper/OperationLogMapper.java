package cn.xunyu.mapper;
import cn.xunyu.pojo.dto.query.extend.OperationLogQueryDto;
import cn.xunyu.pojo.entity.OperationLog;
import cn.xunyu.pojo.vo.OperationLogVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/15 3:39
 * @description: 操作日志持久化接口
 */
public interface OperationLogMapper {
    /**
     * 新增
     *
     * @param operationLogInsert 实体信息
     * @return int 受影响行数
     */
    int save(OperationLog operationLogInsert);
    
    /**
     * 批量删除操作日志信息
     *
     * @param ids 主键ID集合
     */
    void batchDelete(@Param(value = "ids") List<Integer> ids);
    
    /**
     * 分页查询信息
     *
     * @param operationLogQueryDto 分页查询参数
     * @return List<OperationLogVO>
     */
    List<OperationLogVO> query(OperationLogQueryDto operationLogQueryDto);
    
    /**
     * 查询满足分页查询的记录总数
     *
     * @param operationLogQueryDto 分页查询参数
     * @return int 数据总数
     */
    int queryCount(OperationLogQueryDto operationLogQueryDto);
}
