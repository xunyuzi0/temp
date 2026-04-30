package cn.xunyu.service;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.InteractionQueryDto;
import cn.xunyu.pojo.dto.query.extend.ProductQueryDto;
import cn.xunyu.pojo.dto.update.BuyDTO;
import cn.xunyu.pojo.entity.Orders;
import cn.xunyu.pojo.entity.Product;
import cn.xunyu.pojo.vo.ProductVO;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/11/9 19:15
 * @description: 商品逻辑接口
 */

public interface ProductService {
    
    Result<String> buyProduct (BuyDTO buyDTO);
    
    Result<String> save (Product productInsert);
    
    Result<String> batchDelete (List<Integer> ids);
    
    Result<String> update (Product productUpdate);
   
    Result<List<ProductVO>> query (ProductQueryDto productQueryDto);
   
    Result<List<ProductVO>> queryByUser (ProductQueryDto productQueryDto);
}
