package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.GuqinTechnique;
import com.ruoyi.system.mapper.GuqinTechniqueMapper;
import com.ruoyi.system.service.IGuqinTechniqueService;

/**
 * 指法 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class GuqinTechniqueServiceImpl implements IGuqinTechniqueService
{
    @Autowired
    private GuqinTechniqueMapper techniqueMapper;

    @Override
    public GuqinTechnique selectTechniqueById(Long techniqueId)
    {
        return techniqueMapper.selectTechniqueById(techniqueId);
    }

    @Override
    public List<GuqinTechnique> selectTechniqueList(GuqinTechnique technique)
    {
        return techniqueMapper.selectTechniqueList(technique);
    }

    @Override
    public int insertTechnique(GuqinTechnique technique)
    {
        return techniqueMapper.insertTechnique(technique);
    }

    @Override
    public int updateTechnique(GuqinTechnique technique)
    {
        return techniqueMapper.updateTechnique(technique);
    }

    @Override
    public int deleteTechniqueById(Long techniqueId)
    {
        return techniqueMapper.deleteTechniqueById(techniqueId);
    }

    @Override
    public int deleteTechniqueByIds(Long[] techniqueIds)
    {
        return techniqueMapper.deleteTechniqueByIds(techniqueIds);
    }
}
