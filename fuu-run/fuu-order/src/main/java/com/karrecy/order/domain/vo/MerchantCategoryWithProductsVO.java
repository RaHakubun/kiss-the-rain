package com.karrecy.order.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class MerchantCategoryWithProductsVO {

    private Long id;

    private String name;

    private Integer sortOrder;

    private List<ProductVO> products;
}
