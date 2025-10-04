package com.karrecy.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.order.domain.dto.MerchantApplyDTO;
import com.karrecy.order.domain.dto.MerchantUpdateDTO;
import com.karrecy.order.domain.po.Merchant;
import com.karrecy.order.domain.vo.MerchantInfoVO;
import com.karrecy.order.domain.vo.MerchantListVO;
import com.karrecy.order.domain.vo.MerchantDetailVO;

import java.util.List;

public interface IMerchantService extends IService<Merchant> {

    MerchantInfoVO apply(MerchantApplyDTO merchantApplyDTO);

    MerchantInfoVO getOwnStoreInfo();

    void updateStoreInfo(MerchantUpdateDTO updateDTO);

    List<MerchantListVO> listPublicMerchants(Long schoolId, Double userLon, Double userLat);

    MerchantDetailVO getPublicMerchantDetail(Long merchantId, Double userLon, Double userLat);

    TableDataInfo<MerchantInfoVO> pageMerchants(Integer status, Long schoolId, String keyword, PageQuery pageQuery);

    void approveMerchant(Long merchantId);

    void rejectMerchant(Long merchantId);
}
