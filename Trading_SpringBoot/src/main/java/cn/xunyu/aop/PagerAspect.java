package cn.xunyu.aop;

import cn.xunyu.pojo.dto.query.base.QueryDto;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * 作用：处理带有@Pager注解的方法,将目标方法中参数为QueryDto的分页参数转换用于数据库查询的参数
 * 也就是将当前页数和每页条数转换为"偏移量"
 * 例如:分页参数为current=2,size=10,则转换为mybatis-plus的偏移量为(current-1)*size=10
 *
 * @author xunyu
 * @description: 分页注解切面类
 */

@Aspect
@Component
public class PagerAspect {
    
    /**
     * 环绕通知，处理带有@Pager注解的方法
     *
     * @param joinPoint 连接点
     * @param pager     注解实例
     * @return 原方法执行的结果
     * @throws Throwable 异常
     */
    
    @Around("@annotation(pager)")
    public Object handlePageableParams (ProceedingJoinPoint joinPoint, Pager pager)
            throws Throwable {
        
        // 获取方法参数
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof QueryDto) {
                QueryDto queryDTO = (QueryDto) arg;
                configPager(queryDTO);
            }
        }
        return joinPoint.proceed(args);
    }
    
    /**
     * 分页参数转换逻辑
     *
     * @param queryDTO 分页参数DTO
     */
    private void configPager (QueryDto queryDTO) {
        if (queryDTO.getCurrent() != null && queryDTO.getSize() != null) {
            queryDTO.setCurrent((queryDTO.getCurrent() - 1) * queryDTO.getSize());
        }
    }
}
