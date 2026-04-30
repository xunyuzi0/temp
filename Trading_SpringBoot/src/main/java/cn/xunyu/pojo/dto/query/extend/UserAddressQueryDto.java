package cn.xunyu.pojo.dto.query.extend;

import cn.xunyu.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @date 2025/12/24 2:00
 * @description: 用户收货地址查询参数类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class UserAddressQueryDto extends QueryDto {
    /**
     * 用户ID (后端自动填充，前端无需传)
     */
    private Integer userId;
    
    /**
     * 收货地址id
     */
    private Integer addressId;
}