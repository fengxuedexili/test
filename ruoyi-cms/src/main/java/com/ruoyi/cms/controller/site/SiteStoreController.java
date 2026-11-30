package com.ruoyi.cms.controller.site;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.cms.domain.CmsStore;
import com.ruoyi.cms.service.ICmsStoreService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 前台 - 门店
 *
 * @author site
 */
@Tag(name = "前台-门店", description = "门店列表与省份筛选项（匿名只读）")
@SecurityRequirements
@Anonymous
@RestController
@RequestMapping("/api/site/store")
public class SiteStoreController
{
    @Autowired
    private ICmsStoreService storeService;

    /**
     * 门店列表（可选省/市/类型过滤）
     */
    @Operation(summary = "门店列表", description = "只返回启用门店；支持 province / city / type 过滤")
    @GetMapping
    public AjaxResult list(@RequestParam(value = "province", required = false) String province,
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "type", required = false) String type)
    {
        CmsStore query = new CmsStore();
        query.setProvince(province);
        query.setCity(city);
        query.setType(type);
        return AjaxResult.success(storeService.selectSiteStoreList(query));
    }

    /**
     * 可筛选省份列表
     */
    @Operation(summary = "可筛选省份列表", description = "取启用门店的省份去重")
    @GetMapping("/provinces")
    public AjaxResult provinces()
    {
        return AjaxResult.success(storeService.selectProvinces());
    }
}
