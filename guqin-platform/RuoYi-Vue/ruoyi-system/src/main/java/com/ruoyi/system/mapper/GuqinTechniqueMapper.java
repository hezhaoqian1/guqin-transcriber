package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.GuqinTechnique;

/**
 * 指法Mapper接口
 * 
 * @author ruoyi
 */
public interface GuqinTechniqueMapper
{
    public GuqinTechnique selectTechniqueById(Long techniqueId);

    public List<GuqinTechnique> selectTechniqueList(GuqinTechnique technique);

    public int insertTechnique(GuqinTechnique technique);

    public int updateTechnique(GuqinTechnique technique);

    public int deleteTechniqueById(Long techniqueId);

    public int deleteTechniqueByIds(Long[] techniqueIds);
}
