package com.karrecy.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.karrecy.order.domain.dto.ProductCreateDTO;
import com.karrecy.order.domain.dto.ProductUpdateDTO;
import com.karrecy.order.domain.po.Product;
import com.karrecy.order.domain.vo.ProductVO;

import java.util.List;

public interface IProductService extends IService<Product> {

    ProductVO createProduct(ProductCreateDTO createDTO);

    ProductVO updateProduct(Long productId, ProductUpdateDTO updateDTO);

    void deleteProduct(Long productId);

    List<ProductVO> listProducts(Long categoryId);
}
