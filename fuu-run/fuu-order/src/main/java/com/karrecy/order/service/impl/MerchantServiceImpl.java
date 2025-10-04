package com.karrecy.order.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.domain.entity.UserWx;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.common.enums.MerchantStatus;
import com.karrecy.common.enums.Status;
import com.karrecy.common.exception.OrderException;
import com.karrecy.common.helper.LoginHelper;
import com.karrecy.common.utils.StringUtils;
import com.karrecy.order.domain.dto.MerchantApplyDTO;
import com.karrecy.order.domain.dto.MerchantUpdateDTO;
import com.karrecy.order.domain.po.Merchant;
import com.karrecy.order.domain.po.Product;
import com.karrecy.order.domain.po.ProductCategory;
import com.karrecy.order.domain.po.School;
import com.karrecy.order.domain.vo.MerchantCategoryWithProductsVO;
import com.karrecy.order.domain.vo.MerchantDetailVO;
import com.karrecy.order.domain.vo.MerchantInfoVO;
import com.karrecy.order.domain.vo.MerchantListVO;
import com.karrecy.order.domain.vo.ProductVO;
import com.karrecy.order.mapper.MerchantMapper;
import com.karrecy.order.mapper.ProductCategoryMapper;
import com.karrecy.order.mapper.ProductMapper;
import com.karrecy.order.mapper.SchoolMapper;
import com.karrecy.order.service.IMerchantService;
import com.karrecy.system.mapper.UserWxMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements IMerchantService {

    private static final double EARTH_RADIUS_METERS = 6_371_000D;

    private final SchoolMapper schoolMapper;
    private final UserWxMapper userWxMapper;
    private final ProductCategoryMapper productCategoryMapper;
    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MerchantInfoVO apply(MerchantApplyDTO merchantApplyDTO) {
        Long uid = requireLogin();
        UserWx userWx = userWxMapper.selectOne(new LambdaQueryWrapper<UserWx>().eq(UserWx::getUid, uid));
        if (ObjectUtil.isNull(userWx)) {
            throw new OrderException("用户不存在");
        }
        if (StringUtils.isBlank(userWx.getPhone())) {
            throw new OrderException("请先绑定手机号");
        }

        School school = schoolMapper.selectById(merchantApplyDTO.getSchoolId());
        if (ObjectUtil.isNull(school)) {
            throw new OrderException("学校不存在");
        }
        if (!ObjectUtil.equals(school.getStatus(), Status.OK.getCode())) {
            throw new OrderException("当前学校不可入驻");
        }

        Merchant existing = lambdaQuery().eq(Merchant::getOwnerUid, uid).one();
        LocalDateTime now = LocalDateTime.now();
        if (ObjectUtil.isNull(existing)) {
            Merchant toSave = buildMerchantFromApply(uid, merchantApplyDTO, now);
            save(toSave);
            return toMerchantInfoVO(toSave);
        }

        Integer status = existing.getStatus();
        if (ObjectUtil.equals(status, MerchantStatus.PENDING.getCode())) {
            throw new OrderException("已有入驻申请审核中");
        }
        if (ObjectUtil.equals(status, MerchantStatus.APPROVED.getCode())) {
            throw new OrderException("已成功入驻，无需重复申请");
        }
        if (ObjectUtil.equals(status, MerchantStatus.DISABLED.getCode())) {
            throw new OrderException("商家已被禁用，请联系平台处理");
        }

        copyApplyFields(existing, merchantApplyDTO);
        existing.setSchoolId(merchantApplyDTO.getSchoolId());
        existing.setStatus(MerchantStatus.PENDING.getCode());
        existing.setUpdateTime(now);
        updateById(existing);
        return toMerchantInfoVO(existing);
    }

    @Override
    public MerchantInfoVO getOwnStoreInfo() {
        Long uid = requireLogin();
        Merchant merchant = lambdaQuery().eq(Merchant::getOwnerUid, uid).one();
        if (ObjectUtil.isNull(merchant)) {
            return null;
        }
        return toMerchantInfoVO(merchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStoreInfo(MerchantUpdateDTO updateDTO) {
        Long uid = requireLogin();
        Merchant merchant = lambdaQuery().eq(Merchant::getOwnerUid, uid).one();
        if (ObjectUtil.isNull(merchant)) {
            throw new OrderException("尚未申请入驻");
        }
        if (!ObjectUtil.equals(merchant.getStatus(), MerchantStatus.APPROVED.getCode())) {
            throw new OrderException("审核通过后才可修改店铺信息");
        }

        copyUpdateFields(merchant, updateDTO);
        merchant.setUpdateTime(LocalDateTime.now());
        updateById(merchant);
    }

    @Override
    public List<MerchantListVO> listPublicMerchants(Long schoolId, Double userLon, Double userLat) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getStatus, MerchantStatus.APPROVED.getCode())
                .eq(ObjectUtil.isNotNull(schoolId), Merchant::getSchoolId, schoolId)
                .orderByDesc(Merchant::getUpdateTime)
                .orderByDesc(Merchant::getId);
        List<Merchant> merchants = list(wrapper);
        List<MerchantListVO> results = merchants.stream()
                .map(merchant -> toMerchantListVO(merchant, userLon, userLat))
                .collect(Collectors.toList());
        if (userLon != null && userLat != null) {
            results.sort(Comparator.comparing(MerchantListVO::getDistance, Comparator.nullsLast(Double::compareTo)));
        }
        return results;
    }

    @Override
    public MerchantDetailVO getPublicMerchantDetail(Long merchantId, Double userLon, Double userLat) {
        Merchant merchant = getById(merchantId);
        if (ObjectUtil.isNull(merchant)) {
            throw new OrderException("商家不存在");
        }
        if (!ObjectUtil.equals(merchant.getStatus(), MerchantStatus.APPROVED.getCode())) {
            throw new OrderException("商家未上线");
        }
        MerchantDetailVO detailVO = new MerchantDetailVO();
        detailVO.setId(merchant.getId());
        detailVO.setName(merchant.getName());
        detailVO.setLogo(merchant.getLogo());
        detailVO.setAddressDetail(merchant.getAddressDetail());
        detailVO.setLon(merchant.getLon());
        detailVO.setLat(merchant.getLat());
        detailVO.setContactName(merchant.getContactName());
        detailVO.setContactPhone(merchant.getContactPhone());
        detailVO.setBusinessLicenseUrl(merchant.getBusinessLicenseUrl());
        detailVO.setFoodLicenseUrl(merchant.getFoodLicenseUrl());
        detailVO.setSchoolId(merchant.getSchoolId());
        detailVO.setDistance(calculateDistance(userLon, userLat, merchant.getLon(), merchant.getLat()));

        List<ProductCategory> categories = productCategoryMapper.selectList(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getMerchantId, merchant.getId())
                .orderByAsc(ProductCategory::getSortOrder)
                .orderByAsc(ProductCategory::getId));
        List<Product> products = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchant.getId())
                .eq(Product::getStatus, Status.OK.getCode())
                .orderByAsc(Product::getSortOrder)
                .orderByAsc(Product::getId));
        Map<Long, List<Product>> productGroup = products.stream().collect(Collectors.groupingBy(Product::getCategoryId));

        List<MerchantCategoryWithProductsVO> categoryVOList = categories.stream()
                .map(category -> {
                    List<Product> categoryProducts = productGroup.get(category.getId());
                    if (ObjectUtil.isEmpty(categoryProducts)) {
                        return null;
                    }
                    MerchantCategoryWithProductsVO categoryVO = new MerchantCategoryWithProductsVO();
                    categoryVO.setId(category.getId());
                    categoryVO.setName(category.getName());
                    categoryVO.setSortOrder(category.getSortOrder());
                    categoryVO.setProducts(categoryProducts.stream()
                            .map(product -> toProductVO(product, category.getName()))
                            .collect(Collectors.toList()));
                    return categoryVO;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        detailVO.setCategories(categoryVOList);
        return detailVO;
    }

    @Override
    public TableDataInfo<MerchantInfoVO> pageMerchants(Integer status, Long schoolId, String keyword, PageQuery pageQuery) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<Merchant>()
                .eq(ObjectUtil.isNotNull(status), Merchant::getStatus, status)
                .eq(ObjectUtil.isNotNull(schoolId), Merchant::getSchoolId, schoolId)
                .like(StringUtils.isNotBlank(keyword), Merchant::getName, keyword)
                .orderByDesc(Merchant::getUpdateTime)
                .orderByDesc(Merchant::getId);
        Page<Merchant> page = page(pageQuery.build(), wrapper);
        return TableDataInfo.build(page.convert(this::toMerchantInfoVO));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveMerchant(Long merchantId) {
        Merchant merchant = getById(merchantId);
        if (ObjectUtil.isNull(merchant)) {
            throw new OrderException("商家不存在");
        }
        if (!ObjectUtil.equals(merchant.getStatus(), MerchantStatus.PENDING.getCode())) {
            throw new OrderException("当前状态不可审核");
        }
        merchant.setStatus(MerchantStatus.APPROVED.getCode());
        merchant.setUpdateTime(LocalDateTime.now());
        updateById(merchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectMerchant(Long merchantId) {
        Merchant merchant = getById(merchantId);
        if (ObjectUtil.isNull(merchant)) {
            throw new OrderException("商家不存在");
        }
        if (!ObjectUtil.equals(merchant.getStatus(), MerchantStatus.PENDING.getCode())) {
            throw new OrderException("当前状态不可审核");
        }
        merchant.setStatus(MerchantStatus.REJECTED.getCode());
        merchant.setUpdateTime(LocalDateTime.now());
        updateById(merchant);
    }

    private Merchant buildMerchantFromApply(Long uid, MerchantApplyDTO dto, LocalDateTime now) {
        Merchant merchant = new Merchant();
        merchant.setOwnerUid(uid);
        copyApplyFields(merchant, dto);
        merchant.setSchoolId(dto.getSchoolId());
        merchant.setStatus(MerchantStatus.PENDING.getCode());
        merchant.setCreateTime(now);
        merchant.setUpdateTime(now);
        return merchant;
    }

    private void copyApplyFields(Merchant merchant, MerchantApplyDTO dto) {
        merchant.setName(dto.getName());
        merchant.setLogo(dto.getLogo());
        merchant.setAddressDetail(dto.getAddressDetail());
        merchant.setLon(dto.getLon());
        merchant.setLat(dto.getLat());
        merchant.setContactName(dto.getContactName());
        merchant.setContactPhone(dto.getContactPhone());
        merchant.setBusinessLicenseUrl(dto.getBusinessLicenseUrl());
        merchant.setFoodLicenseUrl(dto.getFoodLicenseUrl());
    }

    private void copyUpdateFields(Merchant merchant, MerchantUpdateDTO dto) {
        merchant.setName(dto.getName());
        merchant.setLogo(dto.getLogo());
        merchant.setAddressDetail(dto.getAddressDetail());
        merchant.setLon(dto.getLon());
        merchant.setLat(dto.getLat());
        merchant.setContactName(dto.getContactName());
        merchant.setContactPhone(dto.getContactPhone());
        merchant.setBusinessLicenseUrl(dto.getBusinessLicenseUrl());
        merchant.setFoodLicenseUrl(dto.getFoodLicenseUrl());
    }

    private MerchantInfoVO toMerchantInfoVO(Merchant merchant) {
        MerchantInfoVO vo = new MerchantInfoVO();
        vo.setId(merchant.getId());
        vo.setName(merchant.getName());
        vo.setLogo(merchant.getLogo());
        vo.setAddressDetail(merchant.getAddressDetail());
        vo.setLon(merchant.getLon());
        vo.setLat(merchant.getLat());
        vo.setContactName(merchant.getContactName());
        vo.setContactPhone(merchant.getContactPhone());
        vo.setBusinessLicenseUrl(merchant.getBusinessLicenseUrl());
        vo.setFoodLicenseUrl(merchant.getFoodLicenseUrl());
        vo.setSchoolId(merchant.getSchoolId());
        vo.setStatus(merchant.getStatus());
        MerchantStatus status = MerchantStatus.fromCode(merchant.getStatus());
        vo.setStatusDesc(status != null ? status.getDescription() : null);
        return vo;
    }

    private Long requireLogin() {
        Long uid = LoginHelper.getUserId();
        if (uid == null) {
            throw new OrderException("请先登录");
        }
        return uid;
    }

    private MerchantListVO toMerchantListVO(Merchant merchant, Double userLon, Double userLat) {
        MerchantListVO vo = new MerchantListVO();
        vo.setId(merchant.getId());
        vo.setName(merchant.getName());
        vo.setLogo(merchant.getLogo());
        vo.setAddressDetail(merchant.getAddressDetail());
        vo.setLon(merchant.getLon());
        vo.setLat(merchant.getLat());
        vo.setDistance(calculateDistance(userLon, userLat, merchant.getLon(), merchant.getLat()));
        return vo;
    }

    private ProductVO toProductVO(Product product, String categoryName) {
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

    private Double calculateDistance(Double userLon, Double userLat, String targetLon, String targetLat) {
        if (userLon == null || userLat == null || StringUtils.isBlank(targetLon) || StringUtils.isBlank(targetLat)) {
            return null;
        }
        Double targetLonDouble = parseCoordinate(targetLon);
        Double targetLatDouble = parseCoordinate(targetLat);
        if (targetLonDouble == null || targetLatDouble == null) {
            return null;
        }
        double radUserLat = Math.toRadians(userLat);
        double radTargetLat = Math.toRadians(targetLatDouble);
        double deltaLat = radTargetLat - radUserLat;
        double deltaLon = Math.toRadians(targetLonDouble - userLon);
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(radUserLat) * Math.cos(radTargetLat)
                * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distanceMeters = EARTH_RADIUS_METERS * c;
        return BigDecimal.valueOf(distanceMeters / 1000D)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private Double parseCoordinate(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
