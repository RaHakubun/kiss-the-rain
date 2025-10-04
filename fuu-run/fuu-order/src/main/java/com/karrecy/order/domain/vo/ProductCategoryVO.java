package com.karrecy.order.domain.vo;

import lombok.Data;

@Data
public class ProductCategoryVO {

    private Long id;

    private String name;

    private Integer sortOrder;
}
