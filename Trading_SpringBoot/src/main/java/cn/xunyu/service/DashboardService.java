package cn.xunyu.service;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.vo.ChartVO;

import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/19 7:38
 * @description: 仪表盘业务逻辑接口
 */
public interface DashboardService {
    Result<List<ChartVO>> staticCount();
    
    Result<List<ChartVO>> productShelvesInfo(Integer day);
}
