package cn.xunyu.pojo.vo;
import cn.xunyu.pojo.entity.Message;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @date 2025/12/4 16:27
 * @description: 消息出参VO类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class MessageVO extends Message {
    /**
     * 接收用户id
     */
    private Integer toUserId;
    /**
     * 接收用户名
     */
    private String toUserName;
    /**
     * 接收用户头像
     */
    private String toUserAvatar;
    /**
     * 发送用户id
     */
    private Integer fromUserId;
    /**
     * 发送用户名
     */
    private String fromUserName;
    /**
     * 发送用户头像
     */
    private String fromUserAvatar;
   
}
