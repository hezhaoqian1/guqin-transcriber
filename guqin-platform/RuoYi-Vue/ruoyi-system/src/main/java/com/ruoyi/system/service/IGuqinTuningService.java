package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.GuqinTuning;

/**
 * 定弦 服务层
 * 
 * @author ruoyi
 */
public interface IGuqinTuningService
{
    public GuqinTuning selectTuningById(Long tuningId);

    public List<GuqinTuning> selectTuningList(GuqinTuning tuning);

    public int insertTuning(GuqinTuning tuning);

    public int updateTuning(GuqinTuning tuning);

    public int deleteTuningById(Long tuningId);

    public int deleteTuningByIds(Long[] tuningIds);
}
