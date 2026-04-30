package cn.xunyu.service.impl;
import cn.xunyu.context.LocalThreadHolder;
import cn.xunyu.mapper.MessageMapper;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.MessageQueryDto;
import cn.xunyu.pojo.entity.Message;
import cn.xunyu.pojo.vo.MessageVO;
import cn.xunyu.service.MessageService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/4 17:25
 * @description: 消息业务逻辑实现类
 */

@Service
public class MessageServiceImpl implements MessageService {
    
    @Resource
    private MessageMapper messageMapper;
    
    /**
     * 消息新增实现
     *
     * @param messageInsert 消息实体类
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> save (Message messageInsert) {
        messageMapper.save(messageInsert);
        return ApiResult.success("消息新增成功");
    }
    
    /**
     * 消息删除实现
     *
     * @param ids 消息id列表
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> batchDelete (List<Integer> ids) {
        messageMapper.batchDelete(ids);
        return ApiResult.success("消息删除成功");
    }
    
    /**
     * 某条消息设置已读实现
     *
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> setRead (Message messageUpdate) {
        // 检查当前消息是否已读
        if (messageUpdate.getIsRead()) {
            return ApiResult.success("消息已读");
        }
        // 更新消息为已读
        messageMapper.setRead(messageUpdate.getId());
        return ApiResult.success("消息已读");
    }
    
    /**
     * 所有消息设置已读实现
     *
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> setAllRead () {
        // 检查当前用户的消息是否都已读
        // 获取当前用户id并传入
        MessageQueryDto messageQueryDto = new MessageQueryDto();
        messageQueryDto.setToUserId(LocalThreadHolder.getUserId());
        List<MessageVO> messageList = messageMapper.query(messageQueryDto);
        // 遍历消息列表,检查是否全部已读
        boolean isAllRead = true;
        for (MessageVO message : messageList) {
            if (!message.getIsRead()) {
                isAllRead = false;
                break;
            }
        }
        if (isAllRead) {
            return ApiResult.success("消息已全部已读");
        }
        // 获取当前用户id并传入
        messageMapper.setAllRead(LocalThreadHolder.getUserId());
        return ApiResult.success("消息已读");
    }
    
    /**
     * 消息查询实现
     *
     * @param messageQueryDto 消息查询参数类
     * @return Result<List < Message>> 查询到的消息列表
     */
    @Override
    public Result<List<MessageVO>> query (MessageQueryDto messageQueryDto) {
        int totalCount = messageMapper.queryCount(messageQueryDto);
        List<MessageVO> messageList = messageMapper.query(messageQueryDto);
        return ApiResult.success(messageList, totalCount);
    }
    
    /**
     * 用户的消息查询实现
     *
     * @param messageQueryDto 消息查询参数类
     * @return Result<List < Message>> 查询到的消息列表
     */
    @Override
    public Result<List<MessageVO>> queryByUser (MessageQueryDto messageQueryDto) {
        // 获取当前用户id并传入
        messageQueryDto.setToUserId(LocalThreadHolder.getUserId());
        List<MessageVO> messageList = messageMapper.query(messageQueryDto);
        return ApiResult.success(messageList);
    }
}
