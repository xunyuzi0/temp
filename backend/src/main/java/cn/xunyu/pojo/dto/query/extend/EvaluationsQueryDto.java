package cn.xunyu.pojo.dto.query.extend;

import cn.xunyu.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @description: 评论查询Dto类
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class EvaluationsQueryDto extends QueryDto {
    
    /**
     * 内容类型
     */
    private String contentType;
    /**
     * 评论的内容
     */
    private String content;
    
}
