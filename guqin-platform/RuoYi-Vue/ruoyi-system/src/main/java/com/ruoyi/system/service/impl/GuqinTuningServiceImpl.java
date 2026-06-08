package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.system.domain.GuqinTuning;
import com.ruoyi.system.domain.GuqinTuningString;
import com.ruoyi.system.mapper.GuqinTuningMapper;
import com.ruoyi.system.service.IGuqinTuningService;

/**
 * 定弦 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class GuqinTuningServiceImpl implements IGuqinTuningService
{
    @Autowired
    private GuqinTuningMapper tuningMapper;

    @Override
    public GuqinTuning selectTuningById(Long tuningId)
    {
        GuqinTuning tuning = tuningMapper.selectTuningById(tuningId);
        if (tuning != null)
        {
            tuning.setStrings(tuningMapper.selectStringsByTuningId(tuningId));
        }
        return tuning;
    }

    @Override
    public List<GuqinTuning> selectTuningList(GuqinTuning tuning)
    {
        List<GuqinTuning> list = tuningMapper.selectTuningList(tuning);
        for (GuqinTuning t : list)
        {
            t.setStrings(tuningMapper.selectStringsByTuningId(t.getTuningId()));
        }
        return list;
    }

    @Override
    @Transactional
    public int insertTuning(GuqinTuning tuning)
    {
        int rows = tuningMapper.insertTuning(tuning);
        insertStrings(tuning);
        return rows;
    }

    @Override
    @Transactional
    public int updateTuning(GuqinTuning tuning)
    {
        tuningMapper.deleteTuningStringByTuningId(tuning.getTuningId());
        insertStrings(tuning);
        return tuningMapper.updateTuning(tuning);
    }

    @Override
    @Transactional
    public int deleteTuningById(Long tuningId)
    {
        tuningMapper.deleteTuningStringByTuningId(tuningId);
        return tuningMapper.deleteTuningById(tuningId);
    }

    @Override
    @Transactional
    public int deleteTuningByIds(Long[] tuningIds)
    {
        tuningMapper.deleteTuningStringByTuningIds(tuningIds);
        return tuningMapper.deleteTuningByIds(tuningIds);
    }

    private void insertStrings(GuqinTuning tuning)
    {
        List<GuqinTuningString> strings = tuning.getStrings();
        if (strings != null && strings.size() > 0)
        {
            for (GuqinTuningString str : strings)
            {
                str.setTuningId(tuning.getTuningId());
                tuningMapper.insertTuningString(str);
            }
        }
    }
}
