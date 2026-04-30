package cn.xunyu.pojo.entity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author xunyu
 * @date 2025/10/19 22:31
 * @description: 行为日志表实体类
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OperationLog {
    
    /**
     * 行为日志主键id
     */
    private Integer id;
    
    /**
     * 用户id
     */
    private Integer userId;
    
    /**
     * 日志细节描述
     */
    private String detail;
    
    /**
     * 创建时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
