package com.ruoyi.web.controller.system;

import java.util.List;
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
import com.ruoyi.system.domain.GuqinPiece;
import com.ruoyi.system.service.IGuqinPieceService;
import javax.servlet.http.HttpServletResponse;

/**
 * 古琴曲目管理 Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/guqin/piece")
public class GuqinPieceController extends BaseController
{
    @Autowired
    private IGuqinPieceService pieceService;

    /**
     * 获取曲目列表
     */
    @PreAuthorize("@ss.hasPermi('guqin:piece:list')")
    @GetMapping("/list")
    public TableDataInfo list(GuqinPiece piece)
    {
        startPage();
        List<GuqinPiece> list = pieceService.selectPieceList(piece);
        return getDataTable(list);
    }

    /**
     * 导出曲目列表
     */
    @PreAuthorize("@ss.hasPermi('guqin:piece:export')")
    @Log(title = "曲目管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, GuqinPiece piece)
    {
        List<GuqinPiece> list = pieceService.selectPieceList(piece);
        ExcelUtil<GuqinPiece> util = new ExcelUtil<GuqinPiece>(GuqinPiece.class);
        util.exportExcel(response, list, "曲目数据");
    }

    /**
     * 根据曲目ID获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('guqin:piece:query')")
    @GetMapping(value = "/{pieceId}")
    public AjaxResult getInfo(@PathVariable Long pieceId)
    {
        return success(pieceService.selectPieceById(pieceId));
    }

    /**
     * 新增曲目
     */
    @PreAuthorize("@ss.hasPermi('guqin:piece:add')")
    @Log(title = "曲目管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody GuqinPiece piece)
    {
        piece.setCreateBy(getUsername());
        return toAjax(pieceService.insertPiece(piece));
    }

    /**
     * 修改曲目
     */
    @PreAuthorize("@ss.hasPermi('guqin:piece:edit')")
    @Log(title = "曲目管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody GuqinPiece piece)
    {
        piece.setUpdateBy(getUsername());
        return toAjax(pieceService.updatePiece(piece));
    }

    /**
     * 删除曲目
     */
    @PreAuthorize("@ss.hasPermi('guqin:piece:remove')")
    @Log(title = "曲目管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{pieceIds}")
    public AjaxResult remove(@PathVariable Long[] pieceIds)
    {
        return toAjax(pieceService.deletePieceByIds(pieceIds));
    }
}
