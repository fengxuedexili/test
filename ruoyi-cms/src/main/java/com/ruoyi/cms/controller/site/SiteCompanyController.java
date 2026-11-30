package com.ruoyi.cms.controller.site;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.cms.service.ICmsCompanyService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 前台 - 公司展示
 *
 * @author site
 */
@Tag(name = "前台-公司展示", description = "历年成就、上下游供应商、产品创新（匿名只读）")
@SecurityRequirements
@Anonymous
@RestController
@RequestMapping("/api/site/company")
public class SiteCompanyController
{
    @Autowired
    private ICmsCompanyService companyService;

    @Operation(summary = "获取公司展示聚合数据", description = "按类型分组返回：achievements / upstream / downstream / innovations")
    @GetMapping
    public AjaxResult company()
    {
        return AjaxResult.success(companyService.selectSiteCompany());
    }
}
