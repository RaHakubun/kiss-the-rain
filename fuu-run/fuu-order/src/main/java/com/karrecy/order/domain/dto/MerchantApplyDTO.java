package com.karrecy.order.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class MerchantApplyDTO {

    @NotBlank(message = "商家名称不能为空")
    private String name;

    @NotBlank(message = "商家Logo不能为空")
    private String logo;

    @NotBlank(message = "详细地址不能为空")
    private String addressDetail;

    @NotBlank(message = "经度不能为空")
    private String lon;

    @NotBlank(message = "纬度不能为空")
    private String lat;

    @NotBlank(message = "联系人姓名不能为空")
    private String contactName;

    @NotBlank(message = "联系人电话不能为空")
    private String contactPhone;

    private String businessLicenseUrl;

    private String foodLicenseUrl;

    @NotNull(message = "学校ID不能为空")
    private Long schoolId;
}
