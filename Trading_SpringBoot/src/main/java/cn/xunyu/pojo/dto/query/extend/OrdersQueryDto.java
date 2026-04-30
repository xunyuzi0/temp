package cn.xunyu.pojo.dto.query.extend;
import cn.xunyu.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * @author xunyu
 * @date 2025/12/6 18:31
 * @description: 订单查询dto类
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class OrdersQueryDto extends QueryDto {
    
    /**
     * 订单号
     */
    private String code;
    
    /**
     * 备注
     */
    private String detail;
    
    /**
     * 买家用户id
     */
    private Integer buyUserId;
    
    /**
     * 买家用户名
     */
    private String buyUserName;
    
    /**
     * 卖家用户id
     */
    private Integer sellUserId;
    
    /**
     * 买家用户名
     */
    private String sellUserName;
    
    /**
     * 商品id
     */
    private Integer productId;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 付款状态
     */
    private Boolean tradeStatus;
    
    /**
     * 退款申请状态
     */
    private Boolean refundStatus;
    
    /**
     * 退款确认状态
     */
    private Boolean refundConfirm;
    
}
