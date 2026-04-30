package cn.xunyu.service.impl;
import cn.xunyu.mapper.CategoryMapper;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.CategoryQueryDto;
import cn.xunyu.pojo.entity.Category;
import cn.xunyu.service.CategoryService;
import cn.xunyu.utils.AssertUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/10/20 16:43
 * @description: 商品类别业务逻辑实现类
 */

@Service
public class CategoryServiceImpl implements CategoryService {
    
    @Resource
    private CategoryMapper categoryMapper;
    
    /**
     * 商品类别新增实现
     *
     * @param categoryInsert 商品类别实体类
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> save (Category categoryInsert) {
        AssertUtils.hasText(categoryInsert.getCategoryName(),
                            "商品分类名不能为空");
        categoryMapper.save(categoryInsert);
        return ApiResult.success("商品分类新增成功");
    }
    
    /**
     * 商品类别删除实现
     *
     * @param ids 商品类别id列表
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> batchDelete (List<Integer> ids) {
        categoryMapper.batchDelete(ids);
        return ApiResult.success("商品分类删除成功");
    }
    
    /**
     * 商品类别更新实现
     *
     * @param categoryUpdate 商品类别实体类
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> update (Category categoryUpdate) {
        categoryMapper.update(categoryUpdate);
        return ApiResult.success("商品分类更新成功");
    }
    
    /**
     * 商品类别查询实现
     *
     * @param categoryQueryDto 商品类别查询参数类
     * @return Result<List < Category>> 查询到的商品类别列表
     */
    @Override
    public Result<List<Category>> query (CategoryQueryDto categoryQueryDto) {
        int totalCount = categoryMapper.queryCount(categoryQueryDto);
        List<Category> categoryList = categoryMapper.query(categoryQueryDto);
        return ApiResult.success(categoryList, totalCount);
    }
    
}
