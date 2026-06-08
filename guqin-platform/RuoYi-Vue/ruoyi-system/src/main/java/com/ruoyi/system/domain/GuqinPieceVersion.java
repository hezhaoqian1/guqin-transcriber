package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 古琴曲目版本对象 guqin_piece_version
 * 
 * @author ruoyi
 */
public class GuqinPieceVersion extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 版本ID */
    private Long versionId;

    /** 曲目ID */
    private Long pieceId;

    /** 版本名称 */
    private String versionName;

    /** 琴派 */
    private String school;

    /** 出版年份 */
    private String publishYear;

    public Long getVersionId()
    {
        return versionId;
    }

    public void setVersionId(Long versionId)
    {
        this.versionId = versionId;
    }

    public Long getPieceId()
    {
        return pieceId;
    }

    public void setPieceId(Long pieceId)
    {
        this.pieceId = pieceId;
    }

    public String getVersionName()
    {
        return versionName;
    }

    public void setVersionName(String versionName)
    {
        this.versionName = versionName;
    }

    public String getSchool()
    {
        return school;
    }

    public void setSchool(String school)
    {
        this.school = school;
    }

    public String getPublishYear()
    {
        return publishYear;
    }

    public void setPublishYear(String publishYear)
    {
        this.publishYear = publishYear;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("versionId", getVersionId())
            .append("pieceId", getPieceId())
            .append("versionName", getVersionName())
            .append("school", getSchool())
            .append("publishYear", getPublishYear())
            .toString();
    }
}
