package com.karrecy.order.domain.dto;

import com.karrecy.order.domain.vo.AddressVO;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class MerchantOrderSubmitDTO {

    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @NotNull(message = "学校ID不能为空")
    private Long schoolId;

    @NotEmpty(message = "商品列表不能为空")
    @Valid
    private List<@Valid MerchantOrderItemDTO> items;

    @NotNull(message = "收货地址不能为空")
    @Valid
    private AddressVO deliveryAddress;

    private String remark;

    private Integer autoCancelTtl;
}
