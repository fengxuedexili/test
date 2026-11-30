package com.ruoyi.cms.service.impl;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.cms.domain.CmsCompanyItem;
import com.ruoyi.cms.domain.vo.SiteCompanyVo;
import com.ruoyi.cms.mapper.CmsCompanyMapper;
import com.ruoyi.cms.service.ICmsCompanyService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;

/**
 * 公司展示 Service 实现
 *
 * @author site
 */
@Service
public class CmsCompanyServiceImpl implements ICmsCompanyService
{
    private static final Set<String> TYPES = Set.of("achievement", "partner", "innovation");

    @Autowired
    private CmsCompanyMapper companyMapper;

    @Override
    public List<CmsCompanyItem> selectCompanyList(CmsCompanyItem query)
    {
        return companyMapper.selectCompanyList(query);
    }

    @Override
    public CmsCompanyItem selectCompanyItemById(Long itemId)
    {
        return companyMapper.selectCompanyItemById(itemId);
    }

    @Override
    public SiteCompanyVo selectSiteCompany()
    {
        SiteCompanyVo vo = new SiteCompanyVo();
        vo.setAchievements(companyMapper.selectSiteCompanyItems("achievement"));
        vo.setInnovations(companyMapper.selectSiteCompanyItems("innovation"));

        List<CmsCompanyItem> partners = companyMapper.selectSiteCompanyItems("partner");
        for (CmsCompanyItem partner : partners)
        {
            if ("1".equals(partner.getPartnerType()))
            {
                vo.getUpstream().add(partner);
            }
            else
            {
                vo.getDownstream().add(partner);
            }
        }
        return vo;
    }

    @Override
    public int insertCompanyItem(CmsCompanyItem item)
    {
        validate(item);
        if (item.getSort() == null)
        {
            item.setSort(0);
        }
        if (item.getStatus() == null)
        {
            item.setStatus("0");
        }
        if ("partner".equals(item.getType()) && StringUtils.isEmpty(item.getPartnerType()))
        {
            item.setPartnerType("1");
        }
        item.setCreateBy(SecurityUtils.getUsername());
        return companyMapper.insertCompanyItem(item);
    }

    @Override
    public int updateCompanyItem(CmsCompanyItem item)
    {
        if (item.getItemId() == null)
        {
            throw new ServiceException("展示项ID不能为空");
        }
        validate(item);
        item.setUpdateBy(SecurityUtils.getUsername());
        return companyMapper.updateCompanyItem(item);
    }

    @Override
    public int deleteCompanyItemByIds(Long[] itemIds)
    {
        return companyMapper.deleteCompanyItemByIds(itemIds);
    }

    private void validate(CmsCompanyItem item)
    {
        if (StringUtils.isEmpty(item.getType()) || !TYPES.contains(item.getType()))
        {
            throw new ServiceException("展示类型必须为 achievement / partner / innovation");
        }
        if (StringUtils.isEmpty(item.getTitle()))
        {
            throw new ServiceException("标题不能为空");
        }
        if ("partner".equals(item.getType()) && StringUtils.isNotEmpty(item.getPartnerType())
                && !"1".equals(item.getPartnerType()) && !"2".equals(item.getPartnerType()))
        {
            throw new ServiceException("供应商类型必须为 1（上游）或 2（下游）");
        }
    }
}
