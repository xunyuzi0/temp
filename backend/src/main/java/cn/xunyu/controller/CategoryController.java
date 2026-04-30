package cn.xunyu.controller;
import cn.xunyu.aop.Pager;
import cn.xunyu.aop.Protector;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.CategoryQueryDto;
import cn.xunyu.pojo.entity.Category;
import cn.xunyu.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/10/20 2:18
 * @description: 商品类别控制器类
 */

@RestController
@RequestMapping("/category")
public class CategoryController {
    
    @Resource
    private CategoryService categoryService;
    
    /**
     * 商品类别新增
     *
     * @param categoryInsert 商品类别类
     * @return Result<String> 响应结果
     */
    @Protector(role = "管理员")
    @PostMapping(value = "/save")
    @ResponseBody
    public Result<String> save (@RequestBody Category categoryInsert) {
        return categoryService.save(categoryInsert);
    }
    
    /**
     * 批量商品类别删除
     *
     * @param ids 商品类别id的列表
     */
    @Protector(role = "管理员")
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<String> batchDelete (@RequestBody List<Integer> ids) {
        return categoryService.batchDelete(ids);
    }
    
    /**
     * 商品类别修改
     *
     * @param categoryUpdate 商品类别类
     * @return Result<String> 响应结果
     */
    @Protector(role = "管理员")
    @PutMapping(value = "/update")
    @ResponseBody
    public Result<String> update (@RequestBody Category categoryUpdate) {
        return categoryService.update(categoryUpdate);
    }
    
    /**
     * 商品类别查询
     *
     * @param categoryQueryDto 商品类别查询类
     * @return Result<List < Category>> 响应结果
     */
    @Pager
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<Category>> query (@RequestBody CategoryQueryDto categoryQueryDto) {
        return categoryService.query(categoryQueryDto);
    }
    
}
