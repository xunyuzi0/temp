package cn.xunyu.pojo.vo;
import cn.xunyu.pojo.entity.Product;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author xunyu
 * @date 2025/11/9 19:02
 * @description: 商品出参Vo
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductVO extends Product {
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 用户头像
     */
    private String userAvatar;
    
    /**
     * 商品类别名
     */
    private String categoryName;
    
    /**
     * 互动类型（1：收藏 2：浏览 3：想要）
     */
    private Integer interactionType;
    
    /**
     * 互动时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime interactionTime;
    
    /**
     * 收藏人数
     */
    private Integer starNum;
    
    /**
     * 浏览人数
     */
    private Integer viewNum;
    
    /**
     * 想要人数
     */
    private Integer wantNum;
}
