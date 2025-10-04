package com.karrecy.order.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.karrecy.common.enums.MerchantStatus;
import com.karrecy.common.enums.Status;
import com.karrecy.common.exception.OrderException;
import com.karrecy.common.helper.LoginHelper;
import com.karrecy.order.domain.dto.ProductCreateDTO;
import com.karrecy.order.domain.dto.ProductUpdateDTO;
import com.karrecy.order.domain.po.Merchant;
import com.karrecy.order.domain.po.Product;
import com.karrecy.order.domain.po.ProductCategory;
import com.karrecy.order.domain.vo.ProductVO;
import com.karrecy.order.mapper.MerchantMapper;
import com.karrecy.order.mapper.ProductCategoryMapper;
import com.karrecy.order.mapper.ProductMapper;
import com.karrecy.order.service.IProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {

    private final MerchantMapper merchantMapper;
    private final ProductCategoryMapper productCategoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVO createProduct(ProductCreateDTO createDTO) {
        Merchant merchant = requireApprovedMerchant();
        ProductCategory category = requireCategory(createDTO.getCategoryId(), merchant.getId());
        Product product = new Product();
        product.setMerchantId(merchant.getId());
        product.setCategoryId(category.getId());
        fillProductFields(product, createDTO.getName(), createDTO.getDescription(), createDTO.getImageUrl(),
                createDTO.getPrice(), createDTO.getSortOrder(), createDTO.getStatus());
        LocalDateTime now = LocalDateTime.now();
        product.setCreateTime(now);
        product.setUpdateTime(now);
        save(product);
        return toVO(product, category.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductVO updateProduct(Long productId, ProductUpdateDTO updateDTO) {
        Merchant merchant = requireApprovedMerchant();
        Product product = getById(productId);
        if (ObjectUtil.isNull(product) || !ObjectUtil.equals(product.getMerchantId(), merchant.getId())) {
            throw new OrderException("商品不存在");
        }
        ProductCategory category = requireCategory(updateDTO.getCategoryId(), merchant.getId());
        product.setCategoryId(category.getId());
        fillProductFields(product, updateDTO.getName(), updateDTO.getDescription(), updateDTO.getImageUrl(),
                updateDTO.getPrice(), updateDTO.getSortOrder(), updateDTO.getStatus());
        product.setUpdateTime(LocalDateTime.now());
        updateById(product);
        return toVO(product, category.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProduct(Long productId) {
        Merchant merchant = requireApprovedMerchant();
        Product product = getById(productId);
        if (ObjectUtil.isNull(product) || !ObjectUtil.equals(product.getMerchantId(), merchant.getId())) {
            throw new OrderException("商品不存在");
        }
        removeById(productId);
    }

    @Override
    public List<ProductVO> listProducts(Long categoryId) {
        Merchant merchant = requireApprovedMerchant();
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchant.getId())
                .orderByAsc(Product::getSortOrder)
                .orderByAsc(Product::getId);
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        List<Product> products = list(wrapper);
        if (products.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, String> categoryNameMap = productCategoryMapper.selectList(new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getMerchantId, merchant.getId()))
                .stream()
                .collect(Collectors.toMap(ProductCategory::getId, ProductCategory::getName));
        return products.stream()
                .map(product -> toVO(product, categoryNameMap.get(product.getCategoryId())))
                .collect(Collectors.toList());
    }

    private void fillProductFields(Product product, String name, String description, String imageUrl,
                                   BigDecimal price, Integer sortOrder, Integer status) {
        product.setName(name);
        product.setDescription(description);
        product.setImageUrl(imageUrl);
        product.setPrice(price);
        product.setSortOrder(sortOrder == null ? 0 : sortOrder);
        product.setStatus(resolveStatus(status));
    }

    private Merchant requireApprovedMerchant() {
        Long uid = LoginHelper.getUserId();
        if (uid == null) {
            throw new OrderException("请先登录");
        }
        Merchant merchant = merchantMapper.selectOne(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getOwnerUid, uid));
        if (ObjectUtil.isNull(merchant)) {
            throw new OrderException("尚未申请入驻");
        }
        if (!ObjectUtil.equals(merchant.getStatus(), MerchantStatus.APPROVED.getCode())) {
            throw new OrderException("商家未审核通过，无法操作商品");
        }
        return merchant;
    }

    private ProductCategory requireCategory(Long categoryId, Long merchantId) {
        ProductCategory category = productCategoryMapper.selectById(categoryId);
        if (ObjectUtil.isNull(category) || !ObjectUtil.equals(category.getMerchantId(), merchantId)) {
            throw new OrderException("分类不存在");
        }
        return category;
    }

    private ProductVO toVO(Product product, String categoryName) {
        ProductVO vo = new ProductVO();
        vo.setId(product.getId());
        vo.setCategoryId(product.getCategoryId());
        vo.setCategoryName(categoryName);
        vo.setName(product.getName());
        vo.setDescription(product.getDescription());
        vo.setImageUrl(product.getImageUrl());
        vo.setPrice(product.getPrice());
        vo.setSortOrder(product.getSortOrder());
        vo.setStatus(product.getStatus());
        return vo;
    }

    private int resolveStatus(Integer status) {
        if (status == null) {
            return Status.OK.getCode();
        }
        if (!ObjectUtil.equals(status, Status.OK.getCode()) && !ObjectUtil.equals(status, Status.DISABLE.getCode())) {
            throw new OrderException("非法的商品状态");
        }
        return status;
    }
}
