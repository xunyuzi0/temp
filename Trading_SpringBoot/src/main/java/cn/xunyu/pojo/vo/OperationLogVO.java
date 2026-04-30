package cn.xunyu.pojo.vo;
import cn.xunyu.pojo.entity.OperationLog;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @date 2025/12/15 3:28
 * @description: 操作日志出参VO类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class OperationLogVO extends OperationLog {
    /**
     * 用户名
     */
    private String userName;
    /**
     * 用户头像
     */
    private String userAvatar;
}
