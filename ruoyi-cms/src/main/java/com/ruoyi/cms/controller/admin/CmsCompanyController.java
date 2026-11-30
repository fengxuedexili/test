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

import com.ruoyi.cms.domain.CmsCompanyItem;
import com.ruoyi.cms.service.ICmsCompanyService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 后台 - 公司展示
 *
 * @author site
 */
@Tag(name = "后台-公司展示", description = "历年成就 / 上下游供应商 / 产品创新")
@RestController
@RequestMapping("/cms/company")
public class CmsCompanyController extends BaseController
{
    @Autowired
    private ICmsCompanyService companyService;

    @Operation(summary = "分页查询展示项", description = "支持类型、标题、年份、供应商类型、状态过滤")
    @PreAuthorize("@ss.hasPermi('cms:company:list')")
    @GetMapping("/list")
    public TableDataInfo list(CmsCompanyItem query)
    {
        startPage();
        return getDataTable(companyService.selectCompanyList(query));
    }

    @Operation(summary = "获取展示项详情")
    @PreAuthorize("@ss.hasPermi('cms:company:query')")
    @GetMapping("/{itemId}")
    public AjaxResult getInfo(@PathVariable Long itemId)
    {
        return AjaxResult.success(companyService.selectCompanyItemById(itemId));
    }

    @Operation(summary = "新增展示项")
    @Log(title = "公司展示", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('cms:company:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CmsCompanyItem item)
    {
        return toAjax(companyService.insertCompanyItem(item));
    }

    @Operation(summary = "修改展示项")
    @Log(title = "公司展示", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('cms:company:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CmsCompanyItem item)
    {
        return toAjax(companyService.updateCompanyItem(item));
    }

    @Operation(summary = "删除展示项（软删）")
    @Log(title = "公司展示", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('cms:company:remove')")
    @DeleteMapping("/{itemIds}")
    public AjaxResult remove(@PathVariable Long[] itemIds)
    {
        return toAjax(companyService.deleteCompanyItemByIds(itemIds));
    }
}
