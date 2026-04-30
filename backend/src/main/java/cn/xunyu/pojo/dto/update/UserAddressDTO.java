package cn.xunyu.pojo.dto.update;
import lombok.Data;

/**
 * @author xunyu
 * @date 2025/12/24 1:30
 * @description: 用户收货地址表Dto
 */

@Data
public class UserAddressDTO {
    private Integer id; // 修改时必传，新增时为空
    private String receiverName;
    private String receiverPhone;
    private String region;
    private String detailAddress;
    private Integer isDefault;
}
