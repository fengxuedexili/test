package com.ruoyi.cms.domain.vo;

import java.util.ArrayList;
import java.util.List;

import com.ruoyi.cms.domain.CmsCompanyItem;

/**
 * 前台公司展示聚合数据
 *
 * @author site
 */
public class SiteCompanyVo
{
    private List<CmsCompanyItem> achievements = new ArrayList<>();

    private List<CmsCompanyItem> upstream = new ArrayList<>();

    private List<CmsCompanyItem> downstream = new ArrayList<>();

    private List<CmsCompanyItem> innovations = new ArrayList<>();

    public List<CmsCompanyItem> getAchievements()
    {
        return achievements;
    }

    public void setAchievements(List<CmsCompanyItem> achievements)
    {
        this.achievements = achievements;
    }

    public List<CmsCompanyItem> getUpstream()
    {
        return upstream;
    }

    public void setUpstream(List<CmsCompanyItem> upstream)
    {
        this.upstream = upstream;
    }

    public List<CmsCompanyItem> getDownstream()
    {
        return downstream;
    }

    public void setDownstream(List<CmsCompanyItem> downstream)
    {
        this.downstream = downstream;
    }

    public List<CmsCompanyItem> getInnovations()
    {
        return innovations;
    }

    public void setInnovations(List<CmsCompanyItem> innovations)
    {
        this.innovations = innovations;
    }
}
