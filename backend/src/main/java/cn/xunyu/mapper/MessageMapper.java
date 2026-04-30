package cn.xunyu.mapper;
import cn.xunyu.pojo.dto.query.extend.MessageQueryDto;
import cn.xunyu.pojo.entity.Message;
import cn.xunyu.pojo.vo.MessageVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/4 17:38
 * @description: 消息持久化接口
 */

public interface MessageMapper {
    
    /**
     * 消息新增
     *
     * @param messageInsert 消息信息
     * @return int 受影响行数
     */
    int save (Message messageInsert);
    
    /**
     * 消息批量删除
     *
     * @param ids 消息ID列表
     */
    void batchDelete (@Param(value = "ids") List<Integer> ids);
    
    /**
     * 某条消息设置已读
     *
     * @param id 消息ID
     * @return int 受影响行数
     */
    int setRead (@Param(value = "id") Integer id);
    
    /**
     * 所有消息设置已读
     *
     * @param toUserId 接收者用户ID
     * @return int 受影响行数
     */
    int setAllRead (@Param(value = "toUserId") Integer toUserId);
    
    /**
     * 消息信息分页查询
     *
     * @param messageQueryDto 分页查询参数
     * @return List<MessageVO>
     */
    List<MessageVO> query (MessageQueryDto messageQueryDto);
    
    /**
     * 查询满足分页查询的记录总数
     *
     * @param messageQueryDto 分页查询参数
     * @return int 数据总数
     */
    int queryCount (MessageQueryDto messageQueryDto);
}
