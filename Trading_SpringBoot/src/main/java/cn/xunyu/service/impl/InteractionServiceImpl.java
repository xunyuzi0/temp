package cn.xunyu.service.impl;
import cn.xunyu.context.LocalThreadHolder;
import cn.xunyu.mapper.InteractionMapper;
import cn.xunyu.mapper.MessageMapper;
import cn.xunyu.mapper.ProductMapper;
import cn.xunyu.mapper.UserMapper;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.InteractionQueryDto;
import cn.xunyu.pojo.dto.query.extend.ProductQueryDto;
import cn.xunyu.pojo.em.InteractionEnum;
import cn.xunyu.pojo.entity.Interaction;
import cn.xunyu.pojo.entity.Message;
import cn.xunyu.pojo.entity.User;
import cn.xunyu.pojo.vo.InteractionVO;
import cn.xunyu.pojo.vo.ProductVO;
import cn.xunyu.service.InteractionService;
import cn.xunyu.utils.AssertUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xunyu
 * @date 2025/12/1 21:35
 * @description: 互动行为业务逻辑实现类
 */

@Service
public class InteractionServiceImpl implements InteractionService {
    
    @Resource
    private InteractionMapper interactionMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private MessageMapper messageMapper;
    @Resource
    private UserMapper userMapper;
    
    /**
     * 互动行为查询类创建方法
     *
     * @param productId 商品id
     * @param type 互动行为类型
     * @return interactionQueryDto 互动行为查询参数类
     */
    private InteractionQueryDto createInteractionQueryDto (Integer productId, Integer type) {
        // 创建查询参数类，设置查询条件
        InteractionQueryDto interactionQueryDto = new InteractionQueryDto();
        interactionQueryDto.setUserId(LocalThreadHolder.getUserId());
        interactionQueryDto.setProductId(productId);
        interactionQueryDto.setType(type);
        return interactionQueryDto;
    }
    
    /**
     * 互动行为实体创建方法
     *
     * @param productId 商品id
     * @param type 互动行为类型
     * @return Interaction 互动行为实体
     */
    private Interaction createInteraction (Integer productId, Integer type) {
        Interaction interaction = new Interaction();
        interaction.setUserId(LocalThreadHolder.getUserId());
        interaction.setProductId(productId);
        interaction.setType(type);
        interaction.setCreateTime(LocalDateTime.now());
        return interaction;
    }
    
    /**
     * 收藏行为实现
     * 若已收藏，取消收藏；若未收藏，收藏
     *
     * @param productId 商品id
     * @return Result<Boolean> 后台通用返回封装类
     */
    @Override
    public Result<Boolean> toggleSave (Integer productId) {
        
        // 创建查询参数类，传入商品id信息，收藏行为类型
        InteractionQueryDto interactionQueryDto = createInteractionQueryDto(
                productId, InteractionEnum.SAVE.getType());
        // 查询是否已收藏
        List<InteractionVO> interactionList =
                interactionMapper.query(interactionQueryDto);
        if (interactionList.isEmpty()) {
            // 未收藏，收藏
            // 创建互动行为实体
            Interaction interactionInsert = createInteraction(
                    productId, InteractionEnum.SAVE.getType());
            // 插入到数据库
            interactionMapper.save(interactionInsert);
            return ApiResult.success("收藏成功",interactionList.isEmpty());
        }
        // 已收藏，取消收藏
        // 通过stream流获取id并转换为list
        List<Integer> interactionIds = interactionList.stream().map(Interaction::getId)
                                                    .collect(Collectors.toList());
        // 调用删除方法
        interactionMapper.batchDelete(interactionIds);
        return ApiResult.success("取消收藏成功",interactionList.isEmpty());
    }
    
    /**
     * 浏览行为实现
     *
     * @param productId 商品id
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> viewProduct (Integer productId) {
        
        // 创建查询参数类，传入商品id信息，浏览行为类型
        InteractionQueryDto interactionQueryDto = createInteractionQueryDto(
                productId, InteractionEnum.VIEW.getType());
        // 查询是否已浏览
        List<InteractionVO> interactionList =
                interactionMapper.query(interactionQueryDto);
        if (interactionList.isEmpty()) {
            // 未浏览,添加浏览记录
            // 创建互动行为实体
            Interaction interactionInsert = createInteraction(
                    productId, InteractionEnum.VIEW.getType());
            // 插入到数据库
            interactionMapper.save(interactionInsert);
            return ApiResult.success("浏览记录添加成功");
        }
        // 已浏览,更新浏览时间
        Interaction interactionInsert = new Interaction();
        interactionInsert.setId(interactionList.get(0).getId());
        interactionInsert.setCreateTime(LocalDateTime.now());
        interactionMapper.update(interactionInsert);
        return ApiResult.success("浏览记录更新成功");
    }
    
    /**
     * 我想要行为实现
     * “我想要”也就是某用户对某商品的“想要”类型的“互动行为”
     * 因此需要想要用户的信息,想要商品的信息,
     * 插入信息到消息表以及互动行为信息表.
     *
     * @param productId 商品id
     * @return Result<Boolean> 后台通用返回封装类
     */
    @Override
    public Result<String> likeProduct (Integer productId) {
        
        // 避免重复操作,查询是否已有“我想要”行为
        InteractionQueryDto interactionQueryDto = createInteractionQueryDto(
                productId, InteractionEnum.LOVE.getType());
        int interactionList =
                interactionMapper.queryCount(interactionQueryDto);
        AssertUtils.isTrue(interactionList == 0, "卖家已收到您的请求，请耐心等待！");
        
        // 查询商品信息及商品所有者信息
        // 先创建查询参数类，传入商品id
        ProductQueryDto productQueryDto = new ProductQueryDto();
        productQueryDto.setId(productId);
        List<ProductVO> productList = productMapper.query(productQueryDto);
        // 若商品不存在，返回错误信息
        AssertUtils.notNull(productList, "商品不存在");
        ProductVO product = productList.get(0);
        
        // 拿到商品所有者id
        Integer productOwnerId = product.getUserId();
        // 拿到想要商品的用户id
        Integer userWantId = LocalThreadHolder.getUserId();
        // 避免"想要"自己的商品
        AssertUtils.notEquals(productOwnerId, userWantId, "不能想要自己的商品");
        
        // 查询想要商品的用户的信息
        User user = new User();
        user.setId(userWantId);
        User userWant = userMapper.getByActive(user);
        
        // 创建消息实体
        Message message = new Message();
        message.setToUserId(productOwnerId);
        message.setFromUserId(userWantId);
        message.setIsRead(false);
        message.setContent("用户【" + userWant.getUserName() +
                        "】想要你的商品【" + product.getProductName() + "】");
        message.setCreateTime(LocalDateTime.now());
        
        // 插入到数据库
        messageMapper.save(message);
        
        // 创建互动行为实体,保持“我想要”的状态
        Interaction interactionInsert = createInteraction(
                productId, InteractionEnum.LOVE.getType());
        // 插入到数据库
        interactionMapper.save(interactionInsert);
       
        return ApiResult.success("消息发送成功");
    }
    
    /**
     * 当前用户的浏览记录删除
     *
     * @param productId 商品id
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> deleteView (Integer productId) {
        // 创建查询参数类，传入商品id信息
        Interaction interactionDelete = createInteraction(
                productId, InteractionEnum.VIEW.getType());
        interactionMapper.deleteView(interactionDelete);
        return ApiResult.success("互动行为删除成功");
    }
    
    /**
     * 互动行为删除实现
     *
     * @param ids 互动行为id列表
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> batchDelete (List<Integer> ids) {
        interactionMapper.batchDelete(ids);
        return ApiResult.success("互动行为删除成功");
    }
    
    /**
     * 互动行为查询实现
     *
     * @param interactionQueryDto 互动行为查询参数类
     * @return Result<List < InteractionVO>> 查询到的互动行为列表
     */
    @Override
    public Result<List<InteractionVO>> query (InteractionQueryDto interactionQueryDto) {
        int totalCount = interactionMapper.queryCount(interactionQueryDto);
        List<InteractionVO> interactionVOList =
                interactionMapper.query(interactionQueryDto);
        return ApiResult.success(interactionVOList, totalCount);
    }
    
    /**
     * 根据用户互动行为查询商品
     * 例如查询用户a的收藏商品、浏览商品
     *
     * @param interactionQueryDto 查询参数
     * @return Result<List < ProductVO>> 查询到的互动行为列表
     */
    @Override
    public Result<List<ProductVO>> queryByUserInteraction (
            InteractionQueryDto interactionQueryDto) {
        // 设置用户id
        interactionQueryDto.setUserId(LocalThreadHolder.getUserId());
        List<ProductVO> productVOList =
                productMapper.queryByUserInteraction(interactionQueryDto);
        return ApiResult.success(productVOList);
    }
}
