package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 定弦弦位对象 guqin_tuning_string
 * 
 * @author ruoyi
 */
public class GuqinTuningString
{
    /** ID */
    private Long id;

    /** 定弦ID */
    private Long tuningId;

    /** 弦号(1-7) */
    private Integer stringNumber;

    /** 散音音名 */
    private String openPitch;

    /** 唱名 */
    private String solfege;

    /** 音名 */
    private String noteName;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getTuningId()
    {
        return tuningId;
    }

    public void setTuningId(Long tuningId)
    {
        this.tuningId = tuningId;
    }

    public Integer getStringNumber()
    {
        return stringNumber;
    }

    public void setStringNumber(Integer stringNumber)
    {
        this.stringNumber = stringNumber;
    }

    public String getOpenPitch()
    {
        return openPitch;
    }

    public void setOpenPitch(String openPitch)
    {
        this.openPitch = openPitch;
    }

    public String getSolfege()
    {
        return solfege;
    }

    public void setSolfege(String solfege)
    {
        this.solfege = solfege;
    }

    public String getNoteName()
    {
        return noteName;
    }

    public void setNoteName(String noteName)
    {
        this.noteName = noteName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("tuningId", getTuningId())
            .append("stringNumber", getStringNumber())
            .append("openPitch", getOpenPitch())
            .append("solfege", getSolfege())
            .append("noteName", getNoteName())
            .toString();
    }
}
