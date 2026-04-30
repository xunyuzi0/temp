package cn.xunyu.pojo.entity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author xunyu
 * @date 2025/10/19 22:35
 * @description: 订单表实体类
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Orders {
    
    /**
     * 订单主键
     */
    private Integer id;
    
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
     * 卖家用户id
     */
    private Integer sellUserId;
    
    /**
     * 商品id
     */
    private Integer productId;
    
    /**
     * 购买数量
     */
    private Integer buyNumber;
    
    /**
     * 购买时价格
     */
    private BigDecimal buyPrice;
    
    /**
     * 交易状态
     */
    private Boolean tradeStatus;
    
    /**
     * 交易时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime tradeTime;
    
    /**
     * 退款状态
     */
    private Boolean refundStatus;
    
    /**
     * 退款时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundTime;
    
    /**
     * 退款是否已确认
     */
    private Boolean refundConfirm;
    
    /**
     * 退款确认时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundConfirmTime;
    
    /**
     * 创建时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    /**
     * 收货地址id
     */
    private Integer addressId;
    
    /**
     * 收货人姓名
     */
    private String receiverName;
    
    /**
     * 收货人手机号
     */
    private String receiverPhone;
    
    /**
     * 收货人地址快照
     */
    private String addressSnapshot;
}
