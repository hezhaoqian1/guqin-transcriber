package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.GuqinTuning;
import com.ruoyi.system.domain.GuqinTuningString;

/**
 * 定弦Mapper接口
 * 
 * @author ruoyi
 */
public interface GuqinTuningMapper
{
    public GuqinTuning selectTuningById(Long tuningId);

    public List<GuqinTuning> selectTuningList(GuqinTuning tuning);

    public int insertTuning(GuqinTuning tuning);

    public int updateTuning(GuqinTuning tuning);

    public int deleteTuningById(Long tuningId);

    public int deleteTuningByIds(Long[] tuningIds);

    public List<GuqinTuningString> selectStringsByTuningId(Long tuningId);

    public int insertTuningString(GuqinTuningString tuningString);

    public int deleteTuningStringByTuningId(Long tuningId);

    public int deleteTuningStringByTuningIds(Long[] tuningIds);
}
