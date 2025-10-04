package com.karrecy.admin.controller.merchant;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.domain.R;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.common.enums.MerchantStatus;
import com.karrecy.order.domain.vo.MerchantInfoVO;
import com.karrecy.order.service.IMerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/merchant/admin")
public class AdminMerchantController extends BaseController {

    private final IMerchantService merchantService;

    @GetMapping("/list")
    @SaCheckPermission("merchant:admin:list")
    public TableDataInfo<MerchantInfoVO> list(@RequestParam(value = "status", required = false) Integer status,
                                              @RequestParam(value = "schoolId", required = false) Long schoolId,
                                              @RequestParam(value = "keyword", required = false) String keyword,
                                              PageQuery pageQuery) {
        return merchantService.pageMerchants(status, schoolId, keyword, pageQuery);
    }

    @GetMapping("/list/pending")
    @SaCheckPermission("merchant:admin:list")
    public TableDataInfo<MerchantInfoVO> listPending(@RequestParam(value = "schoolId", required = false) Long schoolId,
                                                     @RequestParam(value = "keyword", required = false) String keyword,
                                                     PageQuery pageQuery) {
        return merchantService.pageMerchants(MerchantStatus.PENDING.getCode(), schoolId, keyword, pageQuery);
    }

    @PostMapping("/approve/{merchantId}")
    @SaCheckPermission("merchant:admin:approve")
    public R<Void> approve(@PathVariable Long merchantId) {
        merchantService.approveMerchant(merchantId);
        return R.ok();
    }

    @PostMapping("/reject/{merchantId}")
    @SaCheckPermission("merchant:admin:reject")
    public R<Void> reject(@PathVariable Long merchantId) {
        merchantService.rejectMerchant(merchantId);
        return R.ok();
    }
}
