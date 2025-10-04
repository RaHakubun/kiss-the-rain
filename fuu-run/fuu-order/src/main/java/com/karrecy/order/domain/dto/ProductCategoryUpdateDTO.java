package com.karrecy.order.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.PositiveOrZero;

@Data
public class ProductCategoryUpdateDTO {

    @NotBlank(message = "分类名称不能为空")
    private String name;

    @PositiveOrZero(message = "排序值必须大于等于0")
    private Integer sortOrder;
}
