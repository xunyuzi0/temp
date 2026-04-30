package cn.xunyu.controller;
import cn.xunyu.aop.Log;
import cn.xunyu.aop.Pager;
import cn.xunyu.aop.Protector;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.InteractionQueryDto;
import cn.xunyu.pojo.entity.Interaction;
import cn.xunyu.pojo.entity.Product;
import cn.xunyu.pojo.vo.InteractionVO;
import cn.xunyu.pojo.vo.ProductVO;
import cn.xunyu.service.InteractionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/1 21:04
 * @description: 互动行为控制器类
 */

@RestController
@RequestMapping("/interaction")
public class InteractionController {
    @Resource
    private InteractionService interactionService;
    
    /**
     * 收藏/取消收藏商品行为
     *
     * @param product 商品类
     * @return Result<Boolean> 响应结果
     */
    @Protector
    @Log(detail = "商品收藏/取消收藏操作")
    @PostMapping(value = "/toggleSave")
    @ResponseBody
    public Result<Boolean> toggleSave (@RequestBody Product product) {
        return interactionService.toggleSave(product.getId());
    }
    
    /**
     * 浏览行为
     *
     * @param product 商品类
     * @return Result<Boolean> 响应结果
     */
    @Protector
    @PostMapping(value = "/viewProduct")
    @ResponseBody
    public Result<String> viewProduct (@RequestBody Product product) {
        return interactionService.viewProduct(product.getId());
    }
    
    /**
     * 想要行为
     *
     * @param productId 商品id
     * @return Result<Boolean> 响应结果
     */
    @Protector
    @Log(detail = "商品想要操作")
    @PostMapping(value = "/likeProduct/{productId}")
    @ResponseBody
    public Result<String> likeProduct (@PathVariable Integer productId) {
        return interactionService.likeProduct(productId);
    }
    
    /**
     * 当前用户的浏览记录删除
     *
     * @param product 商品类
     */
    @Protector
    @Log(detail = "单条浏览记录删除操作")
    @PostMapping(value = "/deleteView")
    @ResponseBody
    public Result<String> deleteView (@RequestBody Product product) {
        return interactionService.deleteView(product.getId());
    }
    
    /**
     * 批量互动行为删除
     *
     * @param ids 互动行为id的列表
     */
    @Protector
    @Log(detail = "批量互动行为删除操作")
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<String> batchDelete (@RequestBody List<Integer> ids) {
        return interactionService.batchDelete(ids);
    }
    
    /**
     * 互动行为查询
     *
     * @param interactionQueryDto 查询参数
     * @return Result<List < InteractionVO>> 响应结果
     */
    @Pager
    @Protector
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<InteractionVO>> query (@RequestBody InteractionQueryDto interactionQueryDto) {
        return interactionService.query(interactionQueryDto);
    }
    
    /**
     * 根据用户互动行为查询商品
     * 例如查询用户a的收藏商品、浏览商品
     *
     * @param interactionQueryDto 查询参数
     * @return Result<List < ProductVO>> 响应结果
     */
    @Protector
    @PostMapping(value = "/queryByUserInteraction")
    @ResponseBody
    public Result<List<ProductVO>> queryByUserInteraction (@RequestBody InteractionQueryDto interactionQueryDto) {
        return interactionService.queryByUserInteraction(interactionQueryDto);
    }
}
