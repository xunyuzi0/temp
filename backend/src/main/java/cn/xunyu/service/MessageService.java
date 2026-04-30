package cn.xunyu.service;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.MessageQueryDto;
import cn.xunyu.pojo.entity.Message;
import cn.xunyu.pojo.vo.MessageVO;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/4 17:16
 * @description: 消息业务逻辑接口
 */
public interface MessageService {
    
    Result<String> save (Message messageInsert);
    
    Result<String> batchDelete (List<Integer> ids);
    
    Result<String> setRead (Message messageUpdate);
    
    Result<String> setAllRead ();
    
    Result<List<MessageVO>> query (MessageQueryDto messageQueryDto);
    
    Result<List<MessageVO>> queryByUser (MessageQueryDto messageQueryDto);
    
}
