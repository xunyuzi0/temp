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
 * @date 2025/10/19 22:51
 * @description: 商品信息表实体类
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    
    /**
     * 商品主键id
     */
    private Integer id;
    
    /**
     * 商品名
     */
    private String productName;
    
    /**
     * 商品简介
     */
    private String detail;
    
    /**
     * 商品封面列表
     */
    private String coverList;
    
    /**
     * 所属商品分类id
     */
    private Integer categoryId;
    
    /**
     * 发布者用户id
     */
    private Integer userId;
    
    /**
     * 库存
     */
    private Integer inventory;
    
    /**
     * 价格
     */
    private BigDecimal price;
    
    /**
     * 商品新旧状态
     */
    private Integer newness;
    
    /**
     * 是否支持砍价
     */
    private Boolean isBargain;
    
    /**
     * 创建时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
}
