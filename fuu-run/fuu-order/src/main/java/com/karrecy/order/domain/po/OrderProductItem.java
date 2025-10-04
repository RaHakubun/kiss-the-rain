package com.karrecy.order.domain.po;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class OrderProductItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long productId;

    private String name;

    private BigDecimal price;

    private Integer quantity;

    private String imageUrl;
}
