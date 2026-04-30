package cn.xunyu.pojo.entity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author xunyu
 * @date 2025/10/19 22:13
 * @description: 消息表实体类
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Message {
    
    /**
     * 消息表主键id
     * */
    private Integer id;
    
    /**
     * 消息接收用户id
     */
    private Integer toUserId;
    
    /**
     * 消息发送用户id
     */
    private Integer fromUserId;
    
    /**
     * 消息体
     */
    private String content;
    
    /**
     * 是否已经阅读
     */
    private Boolean isRead;
    
    /**
     * 发送时间
     * */
    @JsonFormat(shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
