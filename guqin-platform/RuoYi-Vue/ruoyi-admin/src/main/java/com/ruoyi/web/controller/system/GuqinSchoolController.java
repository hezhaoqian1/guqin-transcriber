package com.ruoyi.web.controller.system;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.GuqinSchool;
import com.ruoyi.system.service.IGuqinSchoolService;

/**
 * 琴派管理 Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/guqin/school")
public class GuqinSchoolController extends BaseController
{
    @Autowired
    private IGuqinSchoolService schoolService;

    @PreAuthorize("@ss.hasPermi('guqin:school:list')")
    @GetMapping("/list")
    public TableDataInfo list(GuqinSchool school)
    {
        startPage();
        List<GuqinSchool> list = schoolService.selectSchoolList(school);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('guqin:school:export')")
    @Log(title = "琴派管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GuqinSchool school)
    {
        List<GuqinSchool> list = schoolService.selectSchoolList(school);
        ExcelUtil<GuqinSchool> util = new ExcelUtil<GuqinSchool>(GuqinSchool.class);
        util.exportExcel(response, list, "琴派数据");
    }

    @PreAuthorize("@ss.hasPermi('guqin:school:query')")
    @GetMapping(value = "/{schoolId}")
    public AjaxResult getInfo(@PathVariable Long schoolId)
    {
        return success(schoolService.selectSchoolById(schoolId));
    }

    @PreAuthorize("@ss.hasPermi('guqin:school:add')")
    @Log(title = "琴派管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody GuqinSchool school)
    {
        school.setCreateBy(getUsername());
        return toAjax(schoolService.insertSchool(school));
    }

    @PreAuthorize("@ss.hasPermi('guqin:school:edit')")
    @Log(title = "琴派管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody GuqinSchool school)
    {
        school.setUpdateBy(getUsername());
        return toAjax(schoolService.updateSchool(school));
    }

    @PreAuthorize("@ss.hasPermi('guqin:school:remove')")
    @Log(title = "琴派管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{schoolIds}")
    public AjaxResult remove(@PathVariable Long[] schoolIds)
    {
        return toAjax(schoolService.deleteSchoolByIds(schoolIds));
    }
}
