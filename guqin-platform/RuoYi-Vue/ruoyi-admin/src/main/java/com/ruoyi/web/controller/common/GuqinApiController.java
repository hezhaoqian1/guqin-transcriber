package com.ruoyi.web.controller.common;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.GuqinPiece;
import com.ruoyi.system.domain.GuqinSchool;
import com.ruoyi.system.domain.GuqinTechnique;
import com.ruoyi.system.domain.GuqinTuning;
import com.ruoyi.system.service.IGuqinPieceService;
import com.ruoyi.system.service.IGuqinRecognitionService;
import com.ruoyi.system.service.IGuqinSchoolService;
import com.ruoyi.system.service.IGuqinTechniqueService;
import com.ruoyi.system.service.IGuqinTuningService;

/**
 * 古琴开放API（供前端项目调用，无需登录认证）
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/api/guqin")
public class GuqinApiController extends BaseController
{
    @Autowired
    private IGuqinPieceService pieceService;

    @Autowired
    private IGuqinSchoolService schoolService;

    @Autowired
    private IGuqinTechniqueService techniqueService;

    @Autowired
    private IGuqinTuningService tuningService;

    @Autowired
    private IGuqinRecognitionService recognitionService;

    /**
     * 获取曲目列表（分页）
     */
    @GetMapping("/pieces")
    public TableDataInfo listPieces(GuqinPiece piece)
    {
        startPage();
        piece.setStatus("0");
        List<GuqinPiece> list = pieceService.selectPieceList(piece);
        return getDataTable(list);
    }

    /**
     * 获取全部曲目列表（不分页）
     */
    @GetMapping("/pieces/all")
    public AjaxResult listAllPieces(GuqinPiece piece)
    {
        piece.setStatus("0");
        return success(pieceService.selectPieceList(piece));
    }

    /**
     * 获取曲目详情
     */
    @GetMapping("/pieces/{pieceId}")
    public AjaxResult getPiece(@PathVariable Long pieceId)
    {
        return success(pieceService.selectPieceById(pieceId));
    }

    /**
     * 获取全部琴派列表
     */
    @GetMapping("/schools")
    public AjaxResult listSchools()
    {
        GuqinSchool school = new GuqinSchool();
        school.setStatus("0");
        return success(schoolService.selectSchoolList(school));
    }

    /**
     * 获取全部指法列表
     */
    @GetMapping("/techniques")
    public AjaxResult listTechniques(@RequestParam(required = false) String handType)
    {
        GuqinTechnique technique = new GuqinTechnique();
        technique.setStatus("0");
        if (handType != null && !handType.isEmpty())
        {
            technique.setHandType(handType);
        }
        return success(techniqueService.selectTechniqueList(technique));
    }

    /**
     * 获取指法详情
     */
    @GetMapping("/techniques/{techniqueId}")
    public AjaxResult getTechnique(@PathVariable Long techniqueId)
    {
        return success(techniqueService.selectTechniqueById(techniqueId));
    }

    /**
     * 获取全部定弦列表（含弦位信息）
     */
    @GetMapping("/tunings")
    public AjaxResult listTunings()
    {
        GuqinTuning tuning = new GuqinTuning();
        tuning.setStatus("0");
        return success(tuningService.selectTuningList(tuning));
    }

    /**
     * 获取定弦详情
     */
    @GetMapping("/tunings/{tuningId}")
    public AjaxResult getTuning(@PathVariable Long tuningId)
    {
        return success(tuningService.selectTuningById(tuningId));
    }

    /**
     * 用户上传曲目（开放接口）
     */
    @PostMapping("/piece")
    public AjaxResult addPiece(@RequestBody GuqinPiece piece)
    {
        piece.setStatus("0");
        piece.setDelFlag("0");
        if (piece.getCoverColor() == null || piece.getCoverColor().isEmpty())
        {
            piece.setCoverColor("#DEB887");
        }
        return toAjax(pieceService.insertPiece(piece));
    }

    /**
     * 音谱识别
     */
    @PostMapping("/recognition/analyze")
    public AjaxResult analyzeScore(MultipartFile file)
    {
        return success(recognitionService.recognize(file));
    }
}
