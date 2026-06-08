package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.GuqinPiece;

/**
 * 古琴曲目 服务层
 * 
 * @author ruoyi
 */
public interface IGuqinPieceService
{
    public GuqinPiece selectPieceById(Long pieceId);

    public List<GuqinPiece> selectPieceList(GuqinPiece piece);

    public int insertPiece(GuqinPiece piece);

    public int updatePiece(GuqinPiece piece);

    public int deletePieceById(Long pieceId);

    public int deletePieceByIds(Long[] pieceIds);
}
