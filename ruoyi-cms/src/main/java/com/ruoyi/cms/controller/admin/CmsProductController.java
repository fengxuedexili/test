package com.ruoyi.cms.controller.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.cms.domain.CmsProduct;
import com.ruoyi.cms.service.ICmsProductService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 后台 - 产品管理
 *
 * @author site
 */
@Tag(name = "后台-产品管理", description = "官网产品：图集、卖点、参数、下载、看点长图")
@RestController
@RequestMapping("/cms/product")
public class CmsProductController extends BaseController
{
    @Autowired
    private ICmsProductService productService;

    @Operation(summary = "分页查询产品", description = "支持名称、型号、栏目、系列、状态过滤")
    @PreAuthorize("@ss.hasPermi('cms:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(CmsProduct product)
    {
        startPage();
        return getDataTable(productService.selectProductList(product));
    }

    @Operation(summary = "获取产品详情", description = "返回产品并解析 images / sellingPoints / params / downloads 等 JSON 字段")
    @PreAuthorize("@ss.hasPermi('cms:product:query')")
    @GetMapping("/{productId}")
    public AjaxResult getInfo(@PathVariable Long productId)
    {
        return AjaxResult.success(productService.selectProductById(productId));
    }

    @Operation(summary = "新增产品")
    @Log(title = "产品管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('cms:product:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CmsProduct product)
    {
        return toAjax(productService.insertProduct(product));
    }

    @Operation(summary = "修改产品")
    @Log(title = "产品管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('cms:product:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CmsProduct product)
    {
        return toAjax(productService.updateProduct(product));
    }

    @Operation(summary = "删除产品（软删）")
    @Log(title = "产品管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('cms:product:remove')")
    @DeleteMapping("/{productIds}")
    public AjaxResult remove(@PathVariable Long[] productIds)
    {
        return toAjax(productService.deleteProductByIds(productIds));
    }
}
