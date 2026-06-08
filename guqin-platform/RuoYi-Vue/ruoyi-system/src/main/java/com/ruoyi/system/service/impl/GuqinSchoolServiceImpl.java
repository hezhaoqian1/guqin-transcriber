package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.GuqinSchool;
import com.ruoyi.system.mapper.GuqinSchoolMapper;
import com.ruoyi.system.service.IGuqinSchoolService;

/**
 * 琴派 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class GuqinSchoolServiceImpl implements IGuqinSchoolService
{
    @Autowired
    private GuqinSchoolMapper schoolMapper;

    @Override
    public GuqinSchool selectSchoolById(Long schoolId)
    {
        return schoolMapper.selectSchoolById(schoolId);
    }

    @Override
    public List<GuqinSchool> selectSchoolList(GuqinSchool school)
    {
        return schoolMapper.selectSchoolList(school);
    }

    @Override
    public int insertSchool(GuqinSchool school)
    {
        return schoolMapper.insertSchool(school);
    }

    @Override
    public int updateSchool(GuqinSchool school)
    {
        return schoolMapper.updateSchool(school);
    }

    @Override
    public int deleteSchoolById(Long schoolId)
    {
        return schoolMapper.deleteSchoolById(schoolId);
    }

    @Override
    public int deleteSchoolByIds(Long[] schoolIds)
    {
        return schoolMapper.deleteSchoolByIds(schoolIds);
    }
}
