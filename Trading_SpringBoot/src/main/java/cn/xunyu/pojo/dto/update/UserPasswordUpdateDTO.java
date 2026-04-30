package cn.xunyu.pojo.dto.update;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xunyu
 * @date 2025/11/8 19:01
 * @description: 密码修改参数Dto
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserPasswordUpdateDTO {
    
    /**
     * 旧密码
     */
    private String oldPwd;
    
    /**
     * 新密码
     */
    private String newPwd;

    /**
     * 确认新密码
     */
    private String againPwd;

}
