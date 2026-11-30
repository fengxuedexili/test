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

import com.ruoyi.cms.domain.CmsPage;
import com.ruoyi.cms.service.ICmsPageService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 后台 - 单页管理
 *
 * @author site
 */
@Tag(name = "后台-单页管理", description = "品牌/隐私等单页，blocks 区块（富文本 / 图文）")
@RestController
@RequestMapping("/cms/page")
public class CmsPageController extends BaseController
{
    @Autowired
    private ICmsPageService pageService;

    @Operation(summary = "查询单页列表", description = "不分页；支持别名、标题、状态过滤")
    @PreAuthorize("@ss.hasPermi('cms:page:list')")
    @GetMapping("/list")
    public AjaxResult list(CmsPage page)
    {
        return AjaxResult.success(pageService.selectPageList(page));
    }

    @Operation(summary = "获取单页详情", description = "blocks 为 JSON 字符串")
    @PreAuthorize("@ss.hasPermi('cms:page:query')")
    @GetMapping("/{pageId}")
    public AjaxResult getInfo(@PathVariable Long pageId)
    {
        return AjaxResult.success(pageService.selectPageById(pageId));
    }

    @Operation(summary = "新增单页")
    @Log(title = "单页管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('cms:page:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CmsPage page)
    {
        return toAjax(pageService.insertPage(page));
    }

    @Operation(summary = "修改单页")
    @Log(title = "单页管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('cms:page:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CmsPage page)
    {
        return toAjax(pageService.updatePage(page));
    }

    @Operation(summary = "删除单页")
    @Log(title = "单页管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('cms:page:remove')")
    @DeleteMapping("/{pageIds}")
    public AjaxResult remove(@PathVariable Long[] pageIds)
    {
        return toAjax(pageService.deletePageByIds(pageIds));
    }
}
