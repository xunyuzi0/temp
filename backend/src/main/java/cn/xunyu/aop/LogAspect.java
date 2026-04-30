package cn.xunyu.aop;
import cn.xunyu.context.LocalThreadHolder;
import cn.xunyu.mapper.OperationLogMapper;
import cn.xunyu.pojo.entity.OperationLog;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * @author xunyu
 * @date 2025/12/15 3:57
 * @description: 操作日志注解切面类
 */

@Aspect
@Component
public class LogAspect {
    
    @Resource
    private OperationLogMapper operationLogMapper;
    
    /**
     * 环绕通知，处理带有@Log注解的方法
     *
     * @param joinPoint 连接点
     * @param log     注解实例
     * @return 原方法执行的结果
     * @throws Throwable 异常
     */
    
    @Around("@annotation(log)")
    public Object handlePageableParams (ProceedingJoinPoint joinPoint, Log log)
            throws Throwable {
        OperationLog operationLog = createOperationLog(log);
        // 保存到数据库
        operationLogMapper.save(operationLog);
        // 调用原方法
        return joinPoint.proceed();
    }
    
    /**
     * 创建操作日志实体方法
     *
     * @param log 注解实例
     * @return OperationLog 操作日志实体
     */
    private OperationLog createOperationLog(Log log){
        OperationLog operationLog = new OperationLog();
        operationLog.setUserId(LocalThreadHolder.getUserId());
        operationLog.setDetail(log.detail());
        operationLog.setCreateTime(LocalDateTime.now());
        return operationLog;
    }
}
