package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.GuqinTechnique;

/**
 * 指法 服务层
 * 
 * @author ruoyi
 */
public interface IGuqinTechniqueService
{
    public GuqinTechnique selectTechniqueById(Long techniqueId);

    public List<GuqinTechnique> selectTechniqueList(GuqinTechnique technique);

    public int insertTechnique(GuqinTechnique technique);

    public int updateTechnique(GuqinTechnique technique);

    public int deleteTechniqueById(Long techniqueId);

    public int deleteTechniqueByIds(Long[] techniqueIds);
}
