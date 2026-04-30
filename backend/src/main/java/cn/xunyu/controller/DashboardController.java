package cn.xunyu.controller;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.vo.ChartVO;
import cn.xunyu.service.DashboardService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xunyu
 * @date 2025/12/19 7:36
 * @description: 仪表盘控制器类
 */

@RestController
@RequestMapping(value = "/dashboard")
public class DashboardController {
    
    @Resource
    private DashboardService dashboardService;
    
    /**
     * 统计系统的基础数据
     *
     * @return Result<List < ChartVO>>
     */
    @GetMapping(value = "/staticCount")
    @ResponseBody
    public Result<List<ChartVO>> staticCount() {
        return dashboardService.staticCount();
    }
    
    /**
     * 统计商品上架情况
     *
     * @param day 往前查的天数
     * @return Result<List < ChartVO>>
     */
    @GetMapping(value = "/productShelvesInfo/{day}")
    @ResponseBody
    public Result<List<ChartVO>> productShelvesInfo(@PathVariable Integer day) {
        return dashboardService.productShelvesInfo(day);
    }
    
    
}
