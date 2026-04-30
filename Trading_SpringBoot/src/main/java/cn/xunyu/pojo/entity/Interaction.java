package cn.xunyu.pojo.entity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author xunyu
 * @date 2025/10/19 21:48
 * @description: 互动行为信息表实体类
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Interaction {
    
    /**
     * 互动行为主键id
     * */
    private Integer id;
    
    /**
     * 互动用户id
     * */
    private Integer userId;
    
    /**
     * 被互动商品id
     * */
    private Integer productId;
    
    /**
     * 互动行为类型（1：收藏 2：浏览 3：想要）
     * */
    private Integer type;
    
    /**
     * 互动行为时间
     * */
    @JsonFormat(shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
