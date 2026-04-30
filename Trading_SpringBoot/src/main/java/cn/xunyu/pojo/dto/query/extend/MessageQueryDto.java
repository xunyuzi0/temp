package cn.xunyu.pojo.dto.query.extend;
import cn.xunyu.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @date 2025/12/4 16:20
 * @description: 消息查询Dto类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class MessageQueryDto extends QueryDto {
    
    /**
     * 接收者用户Id
     */
    private Integer toUserId;
    /**
     * 接受者用户名
     */
    private String toUserName;
    /**
     * 发送者用户Id
     */
    private Integer fromUserId;
    /**
     * 发送者用户名
     */
    private String fromUserName;
    /**
     * 消息体
     */
    private String content;
    /**
     * 是否已读
     */
    private Boolean isRead;

}
