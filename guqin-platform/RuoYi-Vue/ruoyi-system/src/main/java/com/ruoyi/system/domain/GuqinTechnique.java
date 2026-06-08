package com.ruoyi.system.domain;

import javax.validation.constraints.NotBlank;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 指法对象 guqin_technique
 * 
 * @author ruoyi
 */
public class GuqinTechnique extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 指法ID */
    @Excel(name = "指法ID")
    private Long techniqueId;

    /** 指法字符 */
    @Excel(name = "指法字符")
    private String charName;

    /** 手型(L左手 R右手) */
    @Excel(name = "手型", readConverterExp = "L=左手,R=右手")
    private String handType;

    /** 拼音 */
    @Excel(name = "拼音")
    private String pinyin;

    /** 手指/部位 */
    @Excel(name = "手指/部位")
    private String finger;

    /** 方向 */
    @Excel(name = "方向")
    private String direction;

    /** 技法类型 */
    @Excel(name = "技法类型")
    private String position;

    /** 中文描述 */
    @Excel(name = "中文描述")
    private String description;

    /** 英文描述 */
    @Excel(name = "英文描述")
    private String english;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    public Long getTechniqueId()
    {
        return techniqueId;
    }

    public void setTechniqueId(Long techniqueId)
    {
        this.techniqueId = techniqueId;
    }

    @NotBlank(message = "指法字符不能为空")
    public String getCharName()
    {
        return charName;
    }

    public void setCharName(String charName)
    {
        this.charName = charName;
    }

    @NotBlank(message = "手型不能为空")
    public String getHandType()
    {
        return handType;
    }

    public void setHandType(String handType)
    {
        this.handType = handType;
    }

    public String getPinyin()
    {
        return pinyin;
    }

    public void setPinyin(String pinyin)
    {
        this.pinyin = pinyin;
    }

    public String getFinger()
    {
        return finger;
    }

    public void setFinger(String finger)
    {
        this.finger = finger;
    }

    public String getDirection()
    {
        return direction;
    }

    public void setDirection(String direction)
    {
        this.direction = direction;
    }

    public String getPosition()
    {
        return position;
    }

    public void setPosition(String position)
    {
        this.position = position;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getEnglish()
    {
        return english;
    }

    public void setEnglish(String english)
    {
        this.english = english;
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
            .append("techniqueId", getTechniqueId())
            .append("charName", getCharName())
            .append("handType", getHandType())
            .append("pinyin", getPinyin())
            .append("description", getDescription())
            .append("status", getStatus())
            .toString();
    }
}
