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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.cms.domain.CmsCategory;
import com.ruoyi.cms.service.ICmsCategoryService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 后台 - 栏目管理
 *
 * @author site
 */
@Tag(name = "后台-栏目管理", description = "官网栏目树维护（产品栏目 / 资讯栏目）")
@RestController
@RequestMapping("/cms/category")
public class CmsCategoryController extends BaseController
{
    @Autowired
    private ICmsCategoryService categoryService;

    @Operation(summary = "查询栏目列表")
    @PreAuthorize("@ss.hasPermi('cms:category:list')")
    @GetMapping("/list")
    public AjaxResult list(CmsCategory category)
    {
        return AjaxResult.success(categoryService.selectCategoryList(category));
    }

    @Operation(summary = "查询栏目树", description = "type：1 产品栏目 / 2 资讯栏目，不传则全部")
    @PreAuthorize("@ss.hasPermi('cms:category:list')")
    @GetMapping("/tree")
    public AjaxResult tree(@RequestParam(value = "type", required = false) String type)
    {
        return AjaxResult.success(categoryService.selectCategoryTree(type));
    }

    @Operation(summary = "获取栏目详情")
    @PreAuthorize("@ss.hasPermi('cms:category:query')")
    @GetMapping("/{categoryId}")
    public AjaxResult getInfo(@PathVariable Long categoryId)
    {
        return AjaxResult.success(categoryService.selectCategoryById(categoryId));
    }

    @Operation(summary = "新增栏目")
    @Log(title = "栏目管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('cms:category:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CmsCategory category)
    {
        return toAjax(categoryService.insertCategory(category));
    }

    @Operation(summary = "修改栏目")
    @Log(title = "栏目管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('cms:category:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CmsCategory category)
    {
        return toAjax(categoryService.updateCategory(category));
    }

    @Operation(summary = "删除栏目（软删）")
    @Log(title = "栏目管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('cms:category:remove')")
    @DeleteMapping("/{categoryIds}")
    public AjaxResult remove(@PathVariable Long[] categoryIds)
    {
        return toAjax(categoryService.deleteCategoryByIds(categoryIds));
    }
}

