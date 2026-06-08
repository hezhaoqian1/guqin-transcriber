package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.GuqinSchool;

/**
 * 琴派Mapper接口
 * 
 * @author ruoyi
 */
public interface GuqinSchoolMapper
{
    public GuqinSchool selectSchoolById(Long schoolId);

    public List<GuqinSchool> selectSchoolList(GuqinSchool school);

    public int insertSchool(GuqinSchool school);

    public int updateSchool(GuqinSchool school);

    public int deleteSchoolById(Long schoolId);

    public int deleteSchoolByIds(Long[] schoolIds);
}
