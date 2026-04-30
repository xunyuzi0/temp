package cn.xunyu.service.impl;
import cn.xunyu.mapper.OperationLogMapper;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.OperationLogQueryDto;
import cn.xunyu.pojo.vo.OperationLogVO;
import cn.xunyu.service.OperationLogService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/15 3:35
 * @description: 操作日志业务逻辑实现类
 */

@Service
public class OperationLogServiceImpl implements OperationLogService {
    
    @Resource
    private OperationLogMapper operationLogMapper;
    
    /**
     * 删除
     *
     * @param ids 待删除ID集合
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> batchDelete(List<Integer> ids) {
        operationLogMapper.batchDelete(ids);
        return ApiResult.success("操作日志删除成功");
    }
    
    /**
     * 查询
     *
     * @param operationLogQueryDto 查询参数
     * @return Result<List < OperationLogVO>> 后台通用返回封装类
     */
    @Override
    public Result<List<OperationLogVO>> query(OperationLogQueryDto operationLogQueryDto) {
        int totalCount = operationLogMapper.queryCount(operationLogQueryDto);
        List<OperationLogVO> categoryList = operationLogMapper.query(operationLogQueryDto);
        return ApiResult.success(categoryList, totalCount);
    }
}
