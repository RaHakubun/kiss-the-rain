package com.karrecy.admin.controller.merchant;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.domain.R;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.order.domain.dto.MerchantApplyDTO;
import com.karrecy.order.domain.dto.MerchantUpdateDTO;
import com.karrecy.order.domain.dto.MerchantOrderSubmitDTO;
import com.karrecy.order.domain.dto.ProductCategoryCreateDTO;
import com.karrecy.order.domain.dto.ProductCategoryUpdateDTO;
import com.karrecy.order.domain.dto.ProductCreateDTO;
import com.karrecy.order.domain.dto.ProductUpdateDTO;
import com.karrecy.order.domain.dto.OrderQuery;
import com.karrecy.order.domain.vo.MerchantInfoVO;
import com.karrecy.order.domain.vo.MerchantDetailVO;
import com.karrecy.order.domain.vo.MerchantListVO;
import com.karrecy.order.domain.vo.ProductCategoryVO;
import com.karrecy.order.domain.vo.ProductVO;
import com.karrecy.order.service.IMerchantService;
import com.karrecy.order.service.IProductCategoryService;
import com.karrecy.order.service.IProductService;
import com.karrecy.order.service.IOrderMainService;
import com.karrecy.order.domain.po.OrderMain;
import com.karrecy.payment.domain.vo.PayedVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/merchant/api")
public class ApiMerchantController extends BaseController {

    private final IMerchantService merchantService;
    private final IProductCategoryService productCategoryService;
    private final IProductService productService;
    private final IOrderMainService orderMainService;

    @GetMapping("/list")
    @SaIgnore
    public R<List<MerchantListVO>> listMerchants(@RequestParam(value = "schoolId", required = false) Long schoolId,
                                                 @RequestParam(value = "lon", required = false) Double lon,
                                                 @RequestParam(value = "lat", required = false) Double lat) {
        return R.ok(merchantService.listPublicMerchants(schoolId, lon, lat));
    }

    @GetMapping("/detail/{merchantId}")
    @SaIgnore
    public R<MerchantDetailVO> merchantDetail(@PathVariable Long merchantId,
                                              @RequestParam(value = "lon", required = false) Double lon,
                                              @RequestParam(value = "lat", required = false) Double lat) {
        return R.ok(merchantService.getPublicMerchantDetail(merchantId, lon, lat));
    }

    @PostMapping("/apply")
    @SaCheckLogin
    public R<MerchantInfoVO> apply(@Validated @RequestBody MerchantApplyDTO merchantApplyDTO) {
        return R.ok(merchantService.apply(merchantApplyDTO));
    }

    @GetMapping("/store-info")
    @SaCheckLogin
    public R<MerchantInfoVO> getStoreInfo() {
        return R.ok(merchantService.getOwnStoreInfo());
    }

    @PutMapping("/store-info")
    @SaCheckLogin
    public R<Void> updateStoreInfo(@Validated @RequestBody MerchantUpdateDTO updateDTO) {
        merchantService.updateStoreInfo(updateDTO);
        return R.ok();
    }

    @PostMapping("/product/category")
    @SaCheckLogin
    public R<ProductCategoryVO> createCategory(@Validated @RequestBody ProductCategoryCreateDTO createDTO) {
        return R.ok(productCategoryService.createCategory(createDTO));
    }

    @PutMapping("/product/category/{categoryId}")
    @SaCheckLogin
    public R<ProductCategoryVO> updateCategory(@PathVariable Long categoryId,
                                               @Validated @RequestBody ProductCategoryUpdateDTO updateDTO) {
        return R.ok(productCategoryService.updateCategory(categoryId, updateDTO));
    }

    @DeleteMapping("/product/category/{categoryId}")
    @SaCheckLogin
    public R<Void> deleteCategory(@PathVariable Long categoryId) {
        productCategoryService.deleteCategory(categoryId);
        return R.ok();
    }

    @GetMapping("/product/category/list")
    @SaCheckLogin
    public R<List<ProductCategoryVO>> listCategories() {
        return R.ok(productCategoryService.listMerchantCategories());
    }

    @PostMapping("/product")
    @SaCheckLogin
    public R<ProductVO> createProduct(@Validated @RequestBody ProductCreateDTO createDTO) {
        return R.ok(productService.createProduct(createDTO));
    }

    @PutMapping("/product/{productId}")
    @SaCheckLogin
    public R<ProductVO> updateProduct(@PathVariable Long productId,
                                      @Validated @RequestBody ProductUpdateDTO updateDTO) {
        return R.ok(productService.updateProduct(productId, updateDTO));
    }

    @DeleteMapping("/product/{productId}")
    @SaCheckLogin
    public R<Void> deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
        return R.ok();
    }

    @GetMapping("/product/list")
    @SaCheckLogin
    public R<List<ProductVO>> listProducts(@RequestParam(value = "categoryId", required = false) Long categoryId) {
        return R.ok(productService.listProducts(categoryId));
    }

    @PostMapping("/order/create")
    @SaCheckLogin
    public R<PayedVO> createMerchantOrder(@Validated @RequestBody MerchantOrderSubmitDTO submitDTO) {
        return R.ok(orderMainService.submitMerchantOrder(submitDTO));
    }

    @GetMapping("/order/list")
    @SaCheckLogin
    public TableDataInfo<OrderMain> listOrders(OrderQuery orderQuery, PageQuery pageQuery) {
        return orderMainService.pageMerchantOrders(orderQuery, pageQuery);
    }

    @PostMapping("/order/{orderId}/accept")
    @SaCheckLogin
    public R<Void> merchantAccept(@PathVariable Long orderId) {
        orderMainService.merchantAccept(orderId);
        return R.ok();
    }

    @PostMapping("/order/{orderId}/prepared")
    @SaCheckLogin
    public R<Void> merchantPrepared(@PathVariable Long orderId) {
        orderMainService.merchantPrepared(orderId);
        return R.ok();
    }
}
