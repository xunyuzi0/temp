package cn.xunyu.pojo.entity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author xunyu
 * @date 2025/12/24 1:24
 * @description: 用户收货地址表实体类
 */

@Data
public class UserAddress {
    
    /**
     * 主键id
     */
    private Integer id;
    /**
     * 用户id
     */
    private Integer userId;
    /**
     * 收货人姓名
     */
    private String receiverName;
    /**
     * 收货人手机号
     */
    private String receiverPhone;
    /**
     * 省份
     */
    private String region;
    /**
     * 城市
     */
    private String detailAddress;
    /**
     * 是否默认地址
     * 0：不是默认地址
     * 1：默认地址
     */
    private Integer isDefault;
    /**
     * 创建时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}