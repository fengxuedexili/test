package com.ruoyi.cms.controller.admin;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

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

import com.ruoyi.cms.domain.CmsLead;
import com.ruoyi.cms.service.ICmsLeadService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 后台 - 线索管理
 *
 * @author site
 */
@Tag(name = "后台-线索管理", description = "预约/加盟/招聘/售后线索的跟进与导出")
@RestController
@RequestMapping("/cms/lead")
public class CmsLeadController extends BaseController
{
    @Autowired
    private ICmsLeadService leadService;

    @Operation(summary = "分页查询线索", description = "支持类型、状态、手机号、地区、时间范围过滤")
    @PreAuthorize("@ss.hasPermi('cms:lead:list')")
    @GetMapping("/list")
    public TableDataInfo list(CmsLead lead)
    {
        startPage();
        return getDataTable(leadService.selectLeadList(lead));
    }

    @Operation(summary = "获取线索详情")
    @PreAuthorize("@ss.hasPermi('cms:lead:query')")
    @GetMapping("/{leadId}")
    public AjaxResult getInfo(@PathVariable Long leadId)
    {
        return AjaxResult.success(leadService.selectLeadById(leadId));
    }

    @Operation(summary = "更新线索跟进", description = "更新状态、处理人、备注等")
    @Log(title = "线索管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('cms:lead:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CmsLead lead)
    {
        return toAjax(leadService.updateLead(lead));
    }

    @Operation(summary = "删除线索")
    @Log(title = "线索管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('cms:lead:remove')")
    @DeleteMapping("/{leadIds}")
    public AjaxResult remove(@PathVariable Long[] leadIds)
    {
        return toAjax(leadService.deleteLeadByIds(leadIds));
    }

    @Operation(summary = "导出线索 Excel", description = "按当前筛选条件导出 xlsx")
    @Log(title = "线索管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('cms:lead:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, CmsLead lead)
    {
        List<CmsLead> list = leadService.selectLeadList(lead);
        ExcelUtil<CmsLead> util = new ExcelUtil<>(CmsLead.class);
        util.exportExcel(response, list, "线索数据");
    }
}
