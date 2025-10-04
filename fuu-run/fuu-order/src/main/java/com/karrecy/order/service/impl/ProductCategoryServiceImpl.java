package com.karrecy.order.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.karrecy.common.enums.MerchantStatus;
import com.karrecy.common.exception.OrderException;
import com.karrecy.common.helper.LoginHelper;
import com.karrecy.order.domain.dto.ProductCategoryCreateDTO;
import com.karrecy.order.domain.dto.ProductCategoryUpdateDTO;
import com.karrecy.order.domain.po.Merchant;
import com.karrecy.order.domain.po.Product;
import com.karrecy.order.domain.po.ProductCategory;
import com.karrecy.order.domain.vo.ProductCategoryVO;
import com.karrecy.order.mapper.MerchantMapper;
import com.karrecy.order.mapper.ProductCategoryMapper;
import com.karrecy.order.mapper.ProductMapper;
import com.karrecy.order.service.IProductCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements IProductCategoryService {

    private final MerchantMapper merchantMapper;
    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductCategoryVO createCategory(ProductCategoryCreateDTO createDTO) {
        Merchant merchant = requireApprovedMerchant();
        ProductCategory category = new ProductCategory();
        category.setMerchantId(merchant.getId());
        category.setName(createDTO.getName());
        category.setSortOrder(defaultSort(createDTO.getSortOrder()));
        save(category);
        return toVO(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductCategoryVO updateCategory(Long categoryId, ProductCategoryUpdateDTO updateDTO) {
        Merchant merchant = requireApprovedMerchant();
        ProductCategory category = getById(categoryId);
        if (ObjectUtil.isNull(category) || !ObjectUtil.equals(category.getMerchantId(), merchant.getId())) {
            throw new OrderException("分类不存在");
        }
        category.setName(updateDTO.getName());
        category.setSortOrder(defaultSort(updateDTO.getSortOrder()));
        updateById(category);
        return toVO(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long categoryId) {
        Merchant merchant = requireApprovedMerchant();
        ProductCategory category = getById(categoryId);
        if (ObjectUtil.isNull(category) || !ObjectUtil.equals(category.getMerchantId(), merchant.getId())) {
            throw new OrderException("分类不存在");
        }
        Long productCount = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getCategoryId, categoryId)
                .eq(Product::getMerchantId, merchant.getId()));
        if (productCount != null && productCount > 0) {
            throw new OrderException("分类下仍有商品，无法删除");
        }
        removeById(categoryId);
    }

    @Override
    public List<ProductCategoryVO> listMerchantCategories() {
        Merchant merchant = requireApprovedMerchant();
        List<ProductCategory> categories = list(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getMerchantId, merchant.getId())
                .orderByAsc(ProductCategory::getSortOrder)
                .orderByAsc(ProductCategory::getId));
        return categories.stream().map(this::toVO).collect(Collectors.toList());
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
            throw new OrderException("商家未审核通过，无法操作菜单");
        }
        return merchant;
    }

    private ProductCategoryVO toVO(ProductCategory category) {
        ProductCategoryVO vo = new ProductCategoryVO();
        vo.setId(category.getId());
        vo.setName(category.getName());
        vo.setSortOrder(category.getSortOrder());
        return vo;
    }

    private Integer defaultSort(Integer sort) {
        return sort == null ? 0 : sort;
    }
}
