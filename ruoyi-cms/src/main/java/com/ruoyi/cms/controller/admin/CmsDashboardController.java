package com.ruoyi.cms.controller.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.cms.service.ICmsDashboardService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 后台 - 首页看板
 *
 * @author site
 */
@Tag(name = "后台-运营看板", description = "统计计数、7 日线索趋势、最近线索与最新文章")
@RestController
@RequestMapping("/cms/dashboard")
public class CmsDashboardController extends BaseController
{
    @Autowired
    private ICmsDashboardService dashboardService;

    @Operation(summary = "看板汇总数据", description = "产品/文章/线索/门店/单页计数 + 最近线索 + 最新文章 + 7 日趋势")
    @PreAuthorize("@ss.hasPermi('cms:dashboard:view')")
    @GetMapping("/summary")
    public AjaxResult summary()
    {
        return AjaxResult.success(dashboardService.selectSummary());
    }
}
