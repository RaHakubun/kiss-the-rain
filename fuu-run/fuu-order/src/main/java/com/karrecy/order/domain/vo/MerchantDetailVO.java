package com.karrecy.order.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class MerchantDetailVO {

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

    private Double distance;

    private List<MerchantCategoryWithProductsVO> categories;
}
