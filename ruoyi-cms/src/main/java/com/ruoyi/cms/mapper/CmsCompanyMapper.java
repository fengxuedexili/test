package com.ruoyi.cms.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.cms.domain.CmsCompanyItem;

/**
 * 公司展示 Mapper
 *
 * @author site
 */
public interface CmsCompanyMapper
{
    public List<CmsCompanyItem> selectCompanyList(CmsCompanyItem query);

    public List<CmsCompanyItem> selectSiteCompanyItems(@Param("type") String type);

    public CmsCompanyItem selectCompanyItemById(Long itemId);

    public int insertCompanyItem(CmsCompanyItem item);

    public int updateCompanyItem(CmsCompanyItem item);

    public int deleteCompanyItemByIds(Long[] itemIds);
}
