package cn.xunyu.controller;
import cn.xunyu.aop.Log;
import cn.xunyu.aop.Pager;
import cn.xunyu.aop.Protector;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.ProductQueryDto;
import cn.xunyu.pojo.dto.update.BuyDTO;
import cn.xunyu.pojo.entity.Product;
import cn.xunyu.pojo.vo.ProductVO;
import cn.xunyu.service.ProductService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/11/1 19:04
 * @description: 商品控制器类
 */

@RestController
@RequestMapping("/product")
public class ProductController {
    
    @Resource
    private ProductService productService;
    
    /**
     * 商品下单
     *
     * @param buyDTO 下单参数类
     * @return Result<String> 响应结果
     */
    @Protector
    @Log(detail = "商品下单操作")
    @PostMapping(value = "/buyProduct")
    @ResponseBody
    public Result<String> buyProduct (@RequestBody BuyDTO buyDTO) {
        return productService.buyProduct(buyDTO);
    }
    
    /**
     * 新增
     *
     * @param productInsert 参数
     * @return Result<String> 响应结果
     */
    @Protector
    @Log(detail = "商品新增操作")
    @PostMapping(value = "/save")
    @ResponseBody
    public Result<String> save (@RequestBody Product productInsert) {
        return productService.save(productInsert);
    }
    
    /**
     * 批量删除
     *
     * @param ids id的列表
     */
    @Protector
    @Log(detail = "商品删除操作")
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<String> batchDelete (@RequestBody List<Integer> ids) {
        return productService.batchDelete(ids);
    }
    
    /**
     * 修改
     *
     * @param productUpdate 参数
     * @return Result<String> 响应结果
     */
    @Protector
    @Log(detail = "商品修改操作")
    @PutMapping(value = "/update")
    @ResponseBody
    public Result<String> update (@RequestBody Product productUpdate) {
        return productService.update(productUpdate);
    }
    
    /**
     * 查询
     *
     * @param productQueryDto 查询参数
     * @return Result<List < ProductVO>> 响应结果
     */
    @Pager
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<ProductVO>> query (@RequestBody ProductQueryDto productQueryDto) {
        return productService.query(productQueryDto);
    }
    
    /**
     * 查询用户的商品列表
     *
     * @param productQueryDto 查询参数
     * @return Result<List < ProductVO>> 响应结果
     */
    @Protector
    @PostMapping(value = "/queryByUser")
    @ResponseBody
    public Result<List<ProductVO>> queryByUser (@RequestBody ProductQueryDto productQueryDto) {
        return productService.queryByUser(productQueryDto);
    }
}
