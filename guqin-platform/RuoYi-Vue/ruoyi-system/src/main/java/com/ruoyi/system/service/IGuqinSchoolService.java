package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.GuqinSchool;

/**
 * 琴派 服务层
 * 
 * @author ruoyi
 */
public interface IGuqinSchoolService
{
    public GuqinSchool selectSchoolById(Long schoolId);

    public List<GuqinSchool> selectSchoolList(GuqinSchool school);

    public int insertSchool(GuqinSchool school);

    public int updateSchool(GuqinSchool school);

    public int deleteSchoolById(Long schoolId);

    public int deleteSchoolByIds(Long[] schoolIds);
}
