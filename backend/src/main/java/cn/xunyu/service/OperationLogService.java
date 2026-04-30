package cn.xunyu.service;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.OperationLogQueryDto;
import cn.xunyu.pojo.vo.OperationLogVO;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/15 3:20
 * @description: 操作日志业务逻辑接口
 */
public interface OperationLogService {
    
    Result<String> batchDelete (List<Integer> ids);
    
    Result<List<OperationLogVO>> query (OperationLogQueryDto operationLogQueryDto);
}
