package cn.xunyu.service;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.CategoryQueryDto;
import cn.xunyu.pojo.dto.query.extend.InteractionQueryDto;
import cn.xunyu.pojo.entity.Category;
import cn.xunyu.pojo.entity.Interaction;
import cn.xunyu.pojo.entity.Product;
import cn.xunyu.pojo.vo.InteractionVO;
import cn.xunyu.pojo.vo.ProductVO;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/1 21:30
 * @description: 互动行为业务逻辑接口
 */

public interface InteractionService {
    Result<Boolean> toggleSave (Integer productId);
    
    Result<String> viewProduct (Integer productId);
    
    Result<String> likeProduct (Integer productId);
    
    Result<String> deleteView (Integer productId);
    
    Result<String> batchDelete (List<Integer> ids);
    
    Result<List<InteractionVO>> query (InteractionQueryDto interactionQueryDto);
    
    Result<List<ProductVO>> queryByUserInteraction (InteractionQueryDto interactionQueryDto);
}
