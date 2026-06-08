package com.ruoyi.system.domain;

import java.util.List;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 古琴曲目对象 guqin_piece
 * 
 * @author ruoyi
 */
public class GuqinPiece extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 曲目ID */
    @Excel(name = "曲目ID")
    private Long pieceId;

    /** 曲目名称 */
    @Excel(name = "曲目名称")
    private String title;

    /** 朝代 */
    @Excel(name = "朝代")
    private String dynasty;

    /** 作者 */
    @Excel(name = "作者")
    private String author;

    /** 定弦 */
    @Excel(name = "定弦")
    private String tuning;

    /** 分类 */
    @Excel(name = "分类")
    private String category;

    /** 难度(1-5) */
    @Excel(name = "难度")
    private Integer difficulty;

    /** 时长 */
    @Excel(name = "时长")
    private String duration;

    /** 曲目简介 */
    private String description;

    /** 标签(逗号分隔) */
    @Excel(name = "标签")
    private String tags;

    /** 封面颜色 */
    private String coverColor;

    /** 示范音频URL */
    private String audioUrl;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 删除标志（0存在 2删除） */
    private String delFlag;

    /** 版本列表 */
    private List<GuqinPieceVersion> versions;

    public void setPieceId(Long pieceId)
    {
        this.pieceId = pieceId;
    }

    public Long getPieceId()
    {
        return pieceId;
    }

    @NotBlank(message = "曲目名称不能为空")
    @Size(min = 0, max = 100, message = "曲目名称长度不能超过100个字符")
    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getDynasty()
    {
        return dynasty;
    }

    public void setDynasty(String dynasty)
    {
        this.dynasty = dynasty;
    }

    public String getAuthor()
    {
        return author;
    }

    public void setAuthor(String author)
    {
        this.author = author;
    }

    public String getTuning()
    {
        return tuning;
    }

    public void setTuning(String tuning)
    {
        this.tuning = tuning;
    }

    public String getCategory()
    {
        return category;
    }

    public void setCategory(String category)
    {
        this.category = category;
    }

    public Integer getDifficulty()
    {
        return difficulty;
    }

    public void setDifficulty(Integer difficulty)
    {
        this.difficulty = difficulty;
    }

    public String getDuration()
    {
        return duration;
    }

    public void setDuration(String duration)
    {
        this.duration = duration;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getTags()
    {
        return tags;
    }

    public void setTags(String tags)
    {
        this.tags = tags;
    }

    public String getCoverColor()
    {
        return coverColor;
    }

    public void setCoverColor(String coverColor)
    {
        this.coverColor = coverColor;
    }

    public String getAudioUrl()
    {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl)
    {
        this.audioUrl = audioUrl;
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

    public List<GuqinPieceVersion> getVersions()
    {
        return versions;
    }

    public void setVersions(List<GuqinPieceVersion> versions)
    {
        this.versions = versions;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("pieceId", getPieceId())
            .append("title", getTitle())
            .append("dynasty", getDynasty())
            .append("author", getAuthor())
            .append("category", getCategory())
            .append("difficulty", getDifficulty())
            .append("status", getStatus())
            .append("createTime", getCreateTime())
            .toString();
    }
}
