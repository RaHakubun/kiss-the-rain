package com.karrecy.order.domain.vo;

import lombok.Data;

@Data
public class MerchantListVO {

    private Long id;

    private String name;

    private String logo;

    private String addressDetail;

    private String lon;

    private String lat;

    private Double distance;
}
