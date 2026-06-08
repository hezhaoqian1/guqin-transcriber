package com.ruoyi.system.domain;

import java.util.List;
import javax.validation.constraints.NotBlank;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 定弦对象 guqin_tuning
 * 
 * @author ruoyi
 */
public class GuqinTuning extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 定弦ID */
    @Excel(name = "定弦ID")
    private Long tuningId;

    /** 定弦名称 */
    @Excel(name = "定弦名称")
    private String name;

    /** 别名 */
    @Excel(name = "别名")
    private String alias;

    /** 描述 */
    @Excel(name = "描述")
    private String description;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 弦位列表 */
    private List<GuqinTuningString> strings;

    public Long getTuningId()
    {
        return tuningId;
    }

    public void setTuningId(Long tuningId)
    {
        this.tuningId = tuningId;
    }

    @NotBlank(message = "定弦名称不能为空")
    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getAlias()
    {
        return alias;
    }

    public void setAlias(String alias)
    {
        this.alias = alias;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public List<GuqinTuningString> getStrings()
    {
        return strings;
    }

    public void setStrings(List<GuqinTuningString> strings)
    {
        this.strings = strings;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("tuningId", getTuningId())
            .append("name", getName())
            .append("alias", getAlias())
            .append("status", getStatus())
            .toString();
    }
}
