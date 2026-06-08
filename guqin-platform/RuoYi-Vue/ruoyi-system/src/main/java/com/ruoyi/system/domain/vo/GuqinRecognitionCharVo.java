package com.ruoyi.system.domain.vo;

public class GuqinRecognitionCharVo
{
    private Long id;
    private String charName;
    private GuqinRecognitionComponentVo components;
    private GuqinRecognitionPitchVo pitch;
    private Double confidence;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getChar()
    {
        return charName;
    }

    public void setChar(String charName)
    {
        this.charName = charName;
    }

    public GuqinRecognitionComponentVo getComponents()
    {
        return components;
    }

    public void setComponents(GuqinRecognitionComponentVo components)
    {
        this.components = components;
    }

    public GuqinRecognitionPitchVo getPitch()
    {
        return pitch;
    }

    public void setPitch(GuqinRecognitionPitchVo pitch)
    {
        this.pitch = pitch;
    }

    public Double getConfidence()
    {
        return confidence;
    }

    public void setConfidence(Double confidence)
    {
        this.confidence = confidence;
    }
}
