package com.ruoyi.system.domain.vo;

public class GuqinRecognitionPieceCandidateVo
{
    private Long pieceId;
    private String title;
    private String versionName;
    private String tuning;
    private String reason;

    public Long getPieceId()
    {
        return pieceId;
    }

    public void setPieceId(Long pieceId)
    {
        this.pieceId = pieceId;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getVersionName()
    {
        return versionName;
    }

    public void setVersionName(String versionName)
    {
        this.versionName = versionName;
    }

    public String getTuning()
    {
        return tuning;
    }

    public void setTuning(String tuning)
    {
        this.tuning = tuning;
    }

    public String getReason()
    {
        return reason;
    }

    public void setReason(String reason)
    {
        this.reason = reason;
    }
}
