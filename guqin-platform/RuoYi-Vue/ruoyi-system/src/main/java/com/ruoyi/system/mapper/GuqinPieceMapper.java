package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.GuqinPiece;
import com.ruoyi.system.domain.GuqinPieceVersion;

/**
 * 古琴曲目Mapper接口
 * 
 * @author ruoyi
 */
public interface GuqinPieceMapper
{
    public GuqinPiece selectPieceById(Long pieceId);

    public List<GuqinPiece> selectPieceList(GuqinPiece piece);

    public int insertPiece(GuqinPiece piece);

    public int updatePiece(GuqinPiece piece);

    public int deletePieceById(Long pieceId);

    public int deletePieceByIds(Long[] pieceIds);

    public List<GuqinPieceVersion> selectVersionsByPieceId(Long pieceId);

    public int insertVersion(GuqinPieceVersion version);

    public int deleteVersionByPieceId(Long pieceId);

    public int deleteVersionByPieceIds(Long[] pieceIds);
}
