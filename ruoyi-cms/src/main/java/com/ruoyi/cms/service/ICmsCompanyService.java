package com.ruoyi.cms.service;

import java.util.List;

import com.ruoyi.cms.domain.CmsCompanyItem;
import com.ruoyi.cms.domain.vo.SiteCompanyVo;

/**
 * 公司展示 Service
 *
 * @author site
 */
public interface ICmsCompanyService
{
    public List<CmsCompanyItem> selectCompanyList(CmsCompanyItem query);

    public CmsCompanyItem selectCompanyItemById(Long itemId);

    public SiteCompanyVo selectSiteCompany();

    public int insertCompanyItem(CmsCompanyItem item);

    public int updateCompanyItem(CmsCompanyItem item);

    public int deleteCompanyItemByIds(Long[] itemIds);
}
