package cn.xunyu.controller;
import cn.xunyu.aop.Pager;
import cn.xunyu.aop.Protector;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.OperationLogQueryDto;
import cn.xunyu.pojo.entity.OperationLog;
import cn.xunyu.pojo.vo.OperationLogVO;
import cn.xunyu.service.OperationLogService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/14 22:37
 * @description: 操作日志控制器
 */

@RestController
@RequestMapping("/operationLog")
public class OperationLogController {
    
    @Resource
    private OperationLogService operationLogService;
    
    /**
     * 批量操作日志删除
     *
     * @param ids 操作日志id的列表
     */
    @Protector(role = "管理员")
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<String> batchDelete (@RequestBody List<Integer> ids) {
        return operationLogService.batchDelete(ids);
    }
    
    /**
     * 操作日志查询
     *
     * @param operationLogQueryDto 操作日志查询类
     * @return Result<List<OperationLogVO>> 响应结果
     */
    @Pager
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<OperationLogVO>> query (
            @RequestBody OperationLogQueryDto operationLogQueryDto) {
        return operationLogService.query(operationLogQueryDto);
    }
}
