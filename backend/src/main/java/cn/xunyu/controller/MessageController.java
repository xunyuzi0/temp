package cn.xunyu.controller;
import cn.xunyu.aop.Log;
import cn.xunyu.aop.Pager;
import cn.xunyu.aop.Protector;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.MessageQueryDto;
import cn.xunyu.pojo.entity.Message;
import cn.xunyu.pojo.vo.MessageVO;
import cn.xunyu.service.MessageService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/3 14:45
 * @description: 消息控制器
 */

@RestController
@RequestMapping("/message")
public class MessageController {
    
    @Resource
    private MessageService messageService;
    
    /**
     * 消息新增
     *
     * @param messageInsert 参数
     * @return Result<String> 响应结果
     */
    @Protector
    @PostMapping(value = "/save")
    @ResponseBody
    public Result<String> save (@RequestBody Message messageInsert) {
        return messageService.save(messageInsert);
    }
    
    /**
     * 批量消息删除
     *
     * @param ids 消息id的列表
     */
    @Protector(role = "管理员")
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    public Result<String> batchDelete (@RequestBody List<Integer> ids) {
        return messageService.batchDelete(ids);
    }
    
    /**
     * 某条消息设为已读
     *
     * @return Result<String> 响应结果
     */
    @Protector
    @Log(detail = "某条消息已读操作")
    @PostMapping(value = "/setRead")
    @ResponseBody
    public Result<String> setRead (@RequestBody Message messageUpdate) {
        return messageService.setRead(messageUpdate);
    }
    
    /**
     * 所有消息设为已读
     *
     * @return Result<String> 响应结果
     */
    @Protector
    @Log(detail = "所有消息已读操作")
    @PostMapping(value = "/setAllRead")
    @ResponseBody
    public Result<String> setAllRead () {
        return messageService.setAllRead();
    }
    
    /**
     * 消息查询
     *
     * @param messageQueryDto 查询参数
     * @return Result<List < Message>> 响应结果
     */
    @Pager
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<MessageVO>> query (@RequestBody MessageQueryDto messageQueryDto) {
        return messageService.query(messageQueryDto);
    }
    
    /**
     * 用户自己的消息查询
     *
     * @param messageQueryDto 查询参数
     * @return Result<List < Message>> 响应结果
     */
    @PostMapping(value = "/queryByUser")
    @ResponseBody
    public Result<List<MessageVO>> queryByUser (@RequestBody MessageQueryDto messageQueryDto) {
        return messageService.queryByUser(messageQueryDto);
    }
}
