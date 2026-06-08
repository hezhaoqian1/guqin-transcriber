package com.ruoyi.system.domain;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 琴派对象 guqin_school
 * 
 * @author ruoyi
 */
public class GuqinSchool extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 琴派ID */
    @Excel(name = "琴派ID")
    private Long schoolId;

    /** 琴派名称 */
    @Excel(name = "琴派名称")
    private String name;

    /** 地区 */
    @Excel(name = "地区")
    private String region;

    /** 创始人 */
    @Excel(name = "创始人")
    private String founder;

    /** 时期 */
    @Excel(name = "时期")
    private String era;

    /** 风格特点 */
    @Excel(name = "风格特点")
    private String style;

    /** 代表琴谱 */
    @Excel(name = "代表琴谱")
    private String representative;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    public Long getSchoolId()
    {
        return schoolId;
    }

    public void setSchoolId(Long schoolId)
    {
        this.schoolId = schoolId;
    }

    @NotBlank(message = "琴派名称不能为空")
    @Size(min = 0, max = 50, message = "琴派名称长度不能超过50个字符")
    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getRegion()
    {
        return region;
    }

    public void setRegion(String region)
    {
        this.region = region;
    }

    public String getFounder()
    {
        return founder;
    }

    public void setFounder(String founder)
    {
        this.founder = founder;
    }

    public String getEra()
    {
        return era;
    }

    public void setEra(String era)
    {
        this.era = era;
    }

    public String getStyle()
    {
        return style;
    }

    public void setStyle(String style)
    {
        this.style = style;
    }

    public String getRepresentative()
    {
        return representative;
    }

    public void setRepresentative(String representative)
    {
        this.representative = representative;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("schoolId", getSchoolId())
            .append("name", getName())
            .append("region", getRegion())
            .append("founder", getFounder())
            .append("era", getEra())
            .append("style", getStyle())
            .append("status", getStatus())
            .toString();
    }
}
