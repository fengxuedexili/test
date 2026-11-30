package com.ruoyi.cms.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 公司展示项 cms_company_item
 *
 * @author site
 */
public class CmsCompanyItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long itemId;

    /** achievement 历年成就 / partner 供应商 / innovation 产品创新 */
    private String type;

    private String year;

    private String title;

    private String subtitle;

    private String description;

    private String image;

    private String linkUrl;

    /** 供应商类型：1 上游 / 2 下游 */
    private String partnerType;

    private Integer sort;

    private String status;

    private String delFlag;

    public Long getItemId()
    {
        return itemId;
    }

    public void setItemId(Long itemId)
    {
        this.itemId = itemId;
    }

    public String getType()
    {
        return type;
    }

    public void setType(String type)
    {
        this.type = type;
    }

    public String getYear()
    {
        return year;
    }

    public void setYear(String year)
    {
        this.year = year;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getSubtitle()
    {
        return subtitle;
    }

    public void setSubtitle(String subtitle)
    {
        this.subtitle = subtitle;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getImage()
    {
        return image;
    }

    public void setImage(String image)
    {
        this.image = image;
    }

    public String getLinkUrl()
    {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl)
    {
        this.linkUrl = linkUrl;
    }

    public String getPartnerType()
    {
        return partnerType;
    }

    public void setPartnerType(String partnerType)
    {
        this.partnerType = partnerType;
    }

    public Integer getSort()
    {
        return sort;
    }

    public void setSort(Integer sort)
    {
        this.sort = sort;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }
}
