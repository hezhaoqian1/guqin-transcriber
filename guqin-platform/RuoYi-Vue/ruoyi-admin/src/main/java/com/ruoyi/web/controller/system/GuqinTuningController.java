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
import com.ruoyi.system.domain.GuqinTuning;
import com.ruoyi.system.service.IGuqinTuningService;

/**
 * 定弦管理 Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/guqin/tuning")
public class GuqinTuningController extends BaseController
{
    @Autowired
    private IGuqinTuningService tuningService;

    @PreAuthorize("@ss.hasPermi('guqin:tuning:list')")
    @GetMapping("/list")
    public TableDataInfo list(GuqinTuning tuning)
    {
        startPage();
        List<GuqinTuning> list = tuningService.selectTuningList(tuning);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('guqin:tuning:export')")
    @Log(title = "定弦管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GuqinTuning tuning)
    {
        List<GuqinTuning> list = tuningService.selectTuningList(tuning);
        ExcelUtil<GuqinTuning> util = new ExcelUtil<GuqinTuning>(GuqinTuning.class);
        util.exportExcel(response, list, "定弦数据");
    }

    @PreAuthorize("@ss.hasPermi('guqin:tuning:query')")
    @GetMapping(value = "/{tuningId}")
    public AjaxResult getInfo(@PathVariable Long tuningId)
    {
        return success(tuningService.selectTuningById(tuningId));
    }

    @PreAuthorize("@ss.hasPermi('guqin:tuning:add')")
    @Log(title = "定弦管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody GuqinTuning tuning)
    {
        tuning.setCreateBy(getUsername());
        return toAjax(tuningService.insertTuning(tuning));
    }

    @PreAuthorize("@ss.hasPermi('guqin:tuning:edit')")
    @Log(title = "定弦管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody GuqinTuning tuning)
    {
        tuning.setUpdateBy(getUsername());
        return toAjax(tuningService.updateTuning(tuning));
    }

    @PreAuthorize("@ss.hasPermi('guqin:tuning:remove')")
    @Log(title = "定弦管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{tuningIds}")
    public AjaxResult remove(@PathVariable Long[] tuningIds)
    {
        return toAjax(tuningService.deleteTuningByIds(tuningIds));
    }
}
