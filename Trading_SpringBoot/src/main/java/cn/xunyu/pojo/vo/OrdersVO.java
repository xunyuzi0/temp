package cn.xunyu.pojo.vo;
import cn.xunyu.pojo.entity.Orders;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xunyu
 * @date 2025/12/6 19:29
 * @description: 订单出参VO类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class OrdersVO extends Orders {
    /**
     * 买家用户名
     */
    private String buyUserName;
    
    /**
     * 买家用户头像
     */
    private String buyUserAvatar;
    
    /**
     * 卖家用户名
     */
    private String sellUserName;
    
    /**
     * 卖家用户头像
     */
    private String sellUserAvatar;
    
    /**
     * 产品名称
     */
    private String productName;
    
    /**
     * 产品封面
     */
    private String productCover;
    
    /**
     * 买家姓名
     */
    private String receiverName;
    
    /**
     * 买家手机号
     */
    private String receiverPhone;
    
    /**
     * 买家地址快照
     */
    private String addressSnapshot;
    
}
