package com.ruoyi.cms.controller.site;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.cms.domain.CmsLead;
import com.ruoyi.cms.service.ICmsLeadService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.RateLimiter;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.ip.IpUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 前台 - 线索提交（预约/加盟/招聘/售后）
 *
 * @author site
 */
@Tag(name = "前台-线索", description = "匿名提交线索：验证码 + 频控 + 蜜罐 + 幂等")
@SecurityRequirements
@Anonymous
@RestController
@RequestMapping("/api/site/lead")
public class SiteLeadController
{
    @Autowired
    private ICmsLeadService leadService;

    /**
     * 提交线索（匿名 + 频控；详细频控在 service 内按手机号/IP 细分）
     */
    @Operation(summary = "提交线索", description = "需携带验证码 code/uuid 与 requestId；频繁提交返回业务码 4003")
    @RateLimiter(time = 60, count = 30)
    @PostMapping
    public AjaxResult submit(@RequestBody CmsLead lead, HttpServletRequest request)
    {
        lead.setIp(IpUtils.getIpAddr(request));
        leadService.submitSiteLead(lead);
        return AjaxResult.success("提交成功，我们会尽快联系您");
    }
}
