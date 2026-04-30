package cn.xunyu.pojo.vo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xunyu
 * @date 2025/11/6 4:41
 * @description: 登录信息返回Vo类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginVO {
    
    /**
     * token
     */
    private String token;
    
    /**
     * 用户角色
     */
    private String role;
}
