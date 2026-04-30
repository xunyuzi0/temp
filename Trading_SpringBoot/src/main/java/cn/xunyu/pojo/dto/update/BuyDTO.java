package cn.xunyu.pojo.dto.update;
import lombok.Data;

/**
 * @author xunyu
 * @date 2025/12/24 5:41
 * @description: 下单参数Dto类
 */

@Data
public class BuyDTO {
    
    /**
     * 商品id
     */
    private Integer productId;
    
    /**
     * 购买数量
     */
    private Integer buyNumber;
    
    /**
     * 备注
     */
    private String detail;
    
    /**
     * 地址id
     */
    private Integer addressId;
}
