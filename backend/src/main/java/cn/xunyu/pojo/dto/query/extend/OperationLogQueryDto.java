package cn.xunyu.pojo.dto.query.extend;
import cn.xunyu.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @date 2025/12/15 3:24
 * @description: 操作日志查询Dto类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class OperationLogQueryDto extends QueryDto {
    /**
     * 用户id
     */
    private Integer userId;
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 日志细节描述
     */
    private String detail;
}
