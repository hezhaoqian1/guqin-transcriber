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
import com.ruoyi.system.domain.GuqinTechnique;
import com.ruoyi.system.service.IGuqinTechniqueService;

/**
 * 指法管理 Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/guqin/technique")
public class GuqinTechniqueController extends BaseController
{
    @Autowired
    private IGuqinTechniqueService techniqueService;

    @PreAuthorize("@ss.hasPermi('guqin:technique:list')")
    @GetMapping("/list")
    public TableDataInfo list(GuqinTechnique technique)
    {
        startPage();
        List<GuqinTechnique> list = techniqueService.selectTechniqueList(technique);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('guqin:technique:export')")
    @Log(title = "指法管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GuqinTechnique technique)
    {
        List<GuqinTechnique> list = techniqueService.selectTechniqueList(technique);
        ExcelUtil<GuqinTechnique> util = new ExcelUtil<GuqinTechnique>(GuqinTechnique.class);
        util.exportExcel(response, list, "指法数据");
    }

    @PreAuthorize("@ss.hasPermi('guqin:technique:query')")
    @GetMapping(value = "/{techniqueId}")
    public AjaxResult getInfo(@PathVariable Long techniqueId)
    {
        return success(techniqueService.selectTechniqueById(techniqueId));
    }

    @PreAuthorize("@ss.hasPermi('guqin:technique:add')")
    @Log(title = "指法管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody GuqinTechnique technique)
    {
        technique.setCreateBy(getUsername());
        return toAjax(techniqueService.insertTechnique(technique));
    }

    @PreAuthorize("@ss.hasPermi('guqin:technique:edit')")
    @Log(title = "指法管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody GuqinTechnique technique)
    {
        technique.setUpdateBy(getUsername());
        return toAjax(techniqueService.updateTechnique(technique));
    }

    @PreAuthorize("@ss.hasPermi('guqin:technique:remove')")
    @Log(title = "指法管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{techniqueIds}")
    public AjaxResult remove(@PathVariable Long[] techniqueIds)
    {
        return toAjax(techniqueService.deleteTechniqueByIds(techniqueIds));
    }
}
