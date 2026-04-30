package cn.xunyu.pojo.dto.query.extend;

import cn.xunyu.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyuzi
 * @description: 用户查询Dto类
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserQueryDto extends QueryDto {
    
    /**
     * 用户的账号
     */
    private String userAccount;
    /**
     * 用户的名称
     */
    private String userName;
    /**
     * 用户的邮箱
     */
    private String userEmail;
    /**
     * 用户的角色
     */
    private Integer userRole;
    /**
     * 是否可以登录
     */
    private Boolean isLogin;
    /**
     * 是否被禁言
     */
    private Boolean isWord;
}
