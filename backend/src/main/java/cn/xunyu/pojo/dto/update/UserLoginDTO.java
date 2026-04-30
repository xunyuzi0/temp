package cn.xunyu.pojo.dto.update;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xunyu
 * @description: 用户登录DTO,用于接收前端传来的账号和密码
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginDTO {
    
    /**
     * 账号
     */
    private String userAccount;
    
    /**
     * 密码
     */
    private String userPwd;
}
