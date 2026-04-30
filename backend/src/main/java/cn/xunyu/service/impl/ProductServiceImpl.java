package cn.xunyu.service.impl;
import cn.xunyu.context.LocalThreadHolder;
import cn.xunyu.mapper.OrdersMapper;
import cn.xunyu.mapper.ProductMapper;
import cn.xunyu.mapper.UserAddressMapper;
import cn.xunyu.pojo.api.ApiResult;
import cn.xunyu.pojo.api.Result;
import cn.xunyu.pojo.dto.query.extend.InteractionQueryDto;
import cn.xunyu.pojo.dto.query.extend.ProductQueryDto;
import cn.xunyu.pojo.dto.query.extend.UserAddressQueryDto;
import cn.xunyu.pojo.dto.update.BuyDTO;
import cn.xunyu.pojo.entity.Orders;
import cn.xunyu.pojo.entity.Product;
import cn.xunyu.pojo.entity.UserAddress;
import cn.xunyu.pojo.vo.ProductVO;
import cn.xunyu.service.ProductService;
import cn.xunyu.utils.AssertUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author xunyu
 * @date 2025/11/9 19:22
 * @description: 商品逻辑接口实现类
 */

@Service
public class ProductServiceImpl implements ProductService {
    
    @Resource
    private ProductMapper productMapper;
    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private UserAddressMapper userAddressMapper;
    
    /**
     * 商品下单实现
     *
     * @param buyDTO 下单参数类
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> buyProduct (BuyDTO buyDTO) {
        
        // 查询地址信息
        // 地址查询dto
        UserAddressQueryDto userAddressQueryDto = new UserAddressQueryDto();
        userAddressQueryDto.setAddressId(buyDTO.getAddressId());
        userAddressQueryDto.setUserId(LocalThreadHolder.getUserId());
        List<UserAddress> userAddressList = userAddressMapper.query(userAddressQueryDto);
        // 拿出第一个地址信息
        AssertUtils.notNull(userAddressList, "地址不存在");
        UserAddress userAddress = userAddressList.get(0);
        
        // 确保订单信息不为空
        AssertUtils.notNull(buyDTO, "订单信息不能为空");
        AssertUtils.notNull(buyDTO.getProductId(), "商品id不能为空");
        
        // 商品信息查询
        ProductQueryDto productQueryDto = new ProductQueryDto();
        productQueryDto.setId(buyDTO.getProductId());
        List<ProductVO> productVOList = productMapper.query(productQueryDto);
        AssertUtils.notNull(productVOList, "商品不存在");
        // 查询到唯一的商品信息
        ProductVO productVO = productVOList.get(0);
        
        // 判断是否是自己的商品
        AssertUtils.isFalse(
                Objects.equals(productVO.getUserId(), LocalThreadHolder.getUserId()),
                "不能购买自己的商品");
        
        // 商品库存判断
        AssertUtils.notNegative(productVO.getInventory() - buyDTO.getBuyNumber(),
                                    "商品库存不足");
        // 订单类生成并设置信息
        Orders orders = new Orders();
        setOrderInfo(orders, productVO, userAddress, buyDTO);
        // 订单信息保存
        ordersMapper.save(orders);
        
        // 商品库存减少
        Product productUpdate = new Product();
        productUpdate.setId(productVO.getId());
        productUpdate.setInventory(productVO.getInventory() - orders.getBuyNumber());
        productMapper.update(productUpdate);
        
        return ApiResult.success("商品下单成功");
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderCode () {
        // UUID
        // return UUID.randomUUID().toString().toLowerCase();
        // 时间戳+随机数取整数部分
        return System.currentTimeMillis() +
                String.valueOf(Math.random()).substring(2, 10);
    }
    
    /**
     * 设置订单信息
     *
     * @param orders 订单类
     * @param productVO 商品出参VO类
     */
    private void setOrderInfo (Orders orders, ProductVO productVO,
                               UserAddress userAddress, BuyDTO buyDTO) {
        // 订单号生成
        String orderCode = generateOrderCode();
        // 订单信息保存
        orders.setCode(orderCode);
        orders.setDetail(buyDTO.getDetail());
        orders.setBuyNumber(buyDTO.getBuyNumber());
        orders.setBuyUserId(LocalThreadHolder.getUserId());
        orders.setSellUserId(productVO.getUserId());
        orders.setTradeStatus(false);
        orders.setRefundStatus(false);
        orders.setRefundConfirm(false);
        orders.setCreateTime(LocalDateTime.now());
        // 商品信息设置
        orders.setBuyPrice(productVO.getPrice());
        orders.setProductId(buyDTO.getProductId());
        // 收货地址信息设置
        orders.setAddressId(buyDTO.getAddressId());
        orders.setReceiverName(userAddress.getReceiverName());
        orders.setReceiverPhone(userAddress.getReceiverPhone());
        orders.setAddressSnapshot(userAddress.getDetailAddress());
    }
    
    /**
     * 商品新增实现
     *
     * @param productInsert 商品实体类
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> save (Product productInsert) {
        AssertUtils.hasText(productInsert.getProductName(), "商品分类名不能为空");
        
        // 注意传入参数只有product信息,我们要补充上用户信息和时间信息
        productInsert.setUserId(LocalThreadHolder.getUserId());
        productInsert.setCreateTime(LocalDateTime.now());
        productMapper.save(productInsert);
        return ApiResult.success("商品新增成功");
    }
    
    /**
     * 商品删除实现
     *
     * @param ids 商品id列表
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> batchDelete (List<Integer> ids) {
        // System.out.println("删除商品id列表: " + ids);
        productMapper.batchDelete(ids);
        return ApiResult.success("商品删除成功");
    }
    
    /**
     * 商品更新实现
     *
     * @param productUpdate 商品实体类
     * @return Result<String> 后台通用返回封装类
     */
    @Override
    public Result<String> update (Product productUpdate) {
        productMapper.update(productUpdate);
        return ApiResult.success("商品更新成功");
    }
    
    /**
     * 商品查询实现
     *
     * @param productQueryDto 商品查询参数类
     * @return Result<List < ProductVO>> 查询到的商品列表
     */
    @Override
    public Result<List<ProductVO>> query (ProductQueryDto productQueryDto) {
        // 查询总数
        int totalCount = productMapper.queryCount(productQueryDto);
        // 查询商品列表
        List<ProductVO> productVOList = productMapper.query(productQueryDto);
        return ApiResult.success(productVOList, totalCount);
    }
    
    /**
     * 用户的商品查询实现
     *
     * @param productQueryDto 商品查询参数类
     * @return Result<List < ProductVO>> 查询到的商品列表
     */
    @Override
    public Result<List<ProductVO>> queryByUser (ProductQueryDto productQueryDto) {
        // 补充用户信息
        productQueryDto.setUserId(LocalThreadHolder.getUserId());
        // 查询商品列表
        List<ProductVO> productVOList = productMapper.query(productQueryDto);
        return ApiResult.success(productVOList);
    }
}
