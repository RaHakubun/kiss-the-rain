package com.karrecy.order.domain.vo;

import lombok.Data;

@Data
public class MerchantInfoVO {

    private Long id;

    private String name;

    private String logo;

    private String addressDetail;

    private String lon;

    private String lat;

    private String contactName;

    private String contactPhone;

    private String businessLicenseUrl;

    private String foodLicenseUrl;

    private Long schoolId;

    private Integer status;

    private String statusDesc;
}
