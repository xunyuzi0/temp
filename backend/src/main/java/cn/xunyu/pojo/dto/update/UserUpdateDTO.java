package cn.xunyu.pojo.dto.update;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xunyu
 * @description: 用户更新DTO
 *
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserUpdateDTO {
    
    /**
     * 用户账号
     */
    private String userAccount;
    
    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户密码
     */
    private String userPwd;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 用户邮箱
     */
    private String userEmail;
}
