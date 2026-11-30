package com.ruoyi.cms.controller.site;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.cms.domain.vo.SitePageVo;
import com.ruoyi.cms.service.ICmsPageService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 前台 - 单页（品牌/隐私/服务说明）
 *
 * @author site
 */
@Tag(name = "前台-单页", description = "按 slug 返回单页与 blocks 区块（匿名只读）")
@SecurityRequirements
@Anonymous
@RestController
@RequestMapping("/api/site/page")
public class SitePageController
{
    @Autowired
    private ICmsPageService pageService;

    @Operation(summary = "按别名获取单页", description = "slug 如 privacy / about")
    @GetMapping("/{slug}")
    public AjaxResult getBySlug(@PathVariable String slug)
    {
        SitePageVo vo = pageService.selectSitePageBySlug(slug);
        if (vo == null)
        {
            return AjaxResult.error("页面不存在或已下线");
        }
        return AjaxResult.success(vo);
    }
}
