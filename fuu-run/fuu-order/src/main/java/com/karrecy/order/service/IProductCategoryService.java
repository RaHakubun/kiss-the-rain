package com.karrecy.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.karrecy.order.domain.dto.ProductCategoryCreateDTO;
import com.karrecy.order.domain.dto.ProductCategoryUpdateDTO;
import com.karrecy.order.domain.po.ProductCategory;
import com.karrecy.order.domain.vo.ProductCategoryVO;

import java.util.List;

public interface IProductCategoryService extends IService<ProductCategory> {

    ProductCategoryVO createCategory(ProductCategoryCreateDTO createDTO);

    ProductCategoryVO updateCategory(Long categoryId, ProductCategoryUpdateDTO updateDTO);

    void deleteCategory(Long categoryId);

    List<ProductCategoryVO> listMerchantCategories();
}
