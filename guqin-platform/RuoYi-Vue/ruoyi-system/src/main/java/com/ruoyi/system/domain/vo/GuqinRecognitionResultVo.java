package com.ruoyi.system.domain.vo;

import java.util.ArrayList;
import java.util.List;

public class GuqinRecognitionResultVo
{
    private String fileName;
    private String fileType;
    private long fileSize;
    private String detectionMode;
    private String summary;
    private String sourceHint;
    private boolean matched;
    private List<String> warnings = new ArrayList<String>();
    private List<GuqinRecognitionCharVo> recognizedChars = new ArrayList<GuqinRecognitionCharVo>();
    private List<GuqinRecognitionPieceCandidateVo> pieceCandidates = new ArrayList<GuqinRecognitionPieceCandidateVo>();

    public String getFileName()
    {
        return fileName;
    }

    public void setFileName(String fileName)
    {
        this.fileName = fileName;
    }

    public String getFileType()
    {
        return fileType;
    }

    public void setFileType(String fileType)
    {
        this.fileType = fileType;
    }

    public long getFileSize()
    {
        return fileSize;
    }

    public void setFileSize(long fileSize)
    {
        this.fileSize = fileSize;
    }

    public String getDetectionMode()
    {
        return detectionMode;
    }

    public void setDetectionMode(String detectionMode)
    {
        this.detectionMode = detectionMode;
    }

    public String getSummary()
    {
        return summary;
    }

    public void setSummary(String summary)
    {
        this.summary = summary;
    }

    public String getSourceHint()
    {
        return sourceHint;
    }

    public void setSourceHint(String sourceHint)
    {
        this.sourceHint = sourceHint;
    }

    public boolean isMatched()
    {
        return matched;
    }

    public void setMatched(boolean matched)
    {
        this.matched = matched;
    }

    public List<String> getWarnings()
    {
        return warnings;
    }

    public void setWarnings(List<String> warnings)
    {
        this.warnings = warnings;
    }

    public List<GuqinRecognitionCharVo> getRecognizedChars()
    {
        return recognizedChars;
    }

    public void setRecognizedChars(List<GuqinRecognitionCharVo> recognizedChars)
    {
        this.recognizedChars = recognizedChars;
    }

    public List<GuqinRecognitionPieceCandidateVo> getPieceCandidates()
    {
        return pieceCandidates;
    }

    public void setPieceCandidates(List<GuqinRecognitionPieceCandidateVo> pieceCandidates)
    {
        this.pieceCandidates = pieceCandidates;
    }
}
