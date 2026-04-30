package cn.xunyu.controller;

import cn.xunyu.aop.Log;
import cn.xunyu.aop.Pager;
import cn.xunyu.aop.Protector;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.EvaluationsQueryDto;
import cn.xunyu.pojo.entity.Evaluations;
import cn.xunyu.service.EvaluationsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @description: 评论控制器类
 */
@RestController
@RequestMapping("/evaluations")
public class EvaluationsController {
    
    @Resource
    private EvaluationsService evaluationsService;
    
    /**
     * 评论
     *
     * @return Result<String>
     */
    @Protector
    @Log(detail = "评论操作")
    @PostMapping(value = "/insert")
    @ResponseBody
    public Result<Object> insert (@RequestBody Evaluations evaluations) {
        return evaluationsService.insert(evaluations);
    }
    
    /**
     * 评论修改
     *
     * @return Result<String>
     */
    @Protector
    @Log(detail = "评论修改操作")
    @PutMapping(value = "/update")
    @ResponseBody
    public Result<Void> update (@RequestBody Evaluations evaluations) {
        return evaluationsService.update(evaluations);
    }
    
    /**
     * 查询内容下的全部评论
     *
     * @return Result<String>
     */
    @Protector
    @GetMapping(value = "/list/{contentId}/{contentType}")
    @ResponseBody
    public Result<Object> list (@PathVariable Integer contentId,
                                @PathVariable String contentType) {
        return evaluationsService.list(contentId, contentType);
    }
    
    /**
     * 分页查询评论
     *
     * @return Result<String>
     */
    @Pager
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<Object> query (@RequestBody EvaluationsQueryDto evaluationsQueryDto) {
        return evaluationsService.query(evaluationsQueryDto);
    }
    
    /**
     * 批量删除评论数据
     *
     * @return Result<String>
     */
    @Log(detail = "评论删除操作")
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<Object> batchDelete (@RequestBody List<Integer> ids) {
        return evaluationsService.batchDelete(ids);
    }
    
    /**
     * 通过ID删除评论信息
     *
     * @return Result<String>
     */
    @Protector
    @Log(detail = "单条评论删除操作")
    @DeleteMapping(value = "/delete/{id}")
    @ResponseBody
    public Result<String> delete (@PathVariable Integer id) {
        return evaluationsService.delete(id);
    }
    
}

