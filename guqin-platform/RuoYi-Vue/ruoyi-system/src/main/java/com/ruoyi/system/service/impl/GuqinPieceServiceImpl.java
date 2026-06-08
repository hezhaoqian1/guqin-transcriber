package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.system.domain.GuqinPiece;
import com.ruoyi.system.domain.GuqinPieceVersion;
import com.ruoyi.system.mapper.GuqinPieceMapper;
import com.ruoyi.system.service.IGuqinPieceService;

/**
 * 古琴曲目 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class GuqinPieceServiceImpl implements IGuqinPieceService
{
    @Autowired
    private GuqinPieceMapper pieceMapper;

    @Override
    public GuqinPiece selectPieceById(Long pieceId)
    {
        GuqinPiece piece = pieceMapper.selectPieceById(pieceId);
        if (piece != null)
        {
            piece.setVersions(pieceMapper.selectVersionsByPieceId(pieceId));
        }
        return piece;
    }

    @Override
    public List<GuqinPiece> selectPieceList(GuqinPiece piece)
    {
        List<GuqinPiece> list = pieceMapper.selectPieceList(piece);
        for (GuqinPiece p : list)
        {
            p.setVersions(pieceMapper.selectVersionsByPieceId(p.getPieceId()));
        }
        return list;
    }

    @Override
    @Transactional
    public int insertPiece(GuqinPiece piece)
    {
        int rows = pieceMapper.insertPiece(piece);
        insertVersions(piece);
        return rows;
    }

    @Override
    @Transactional
    public int updatePiece(GuqinPiece piece)
    {
        pieceMapper.deleteVersionByPieceId(piece.getPieceId());
        insertVersions(piece);
        return pieceMapper.updatePiece(piece);
    }

    @Override
    @Transactional
    public int deletePieceById(Long pieceId)
    {
        pieceMapper.deleteVersionByPieceId(pieceId);
        return pieceMapper.deletePieceById(pieceId);
    }

    @Override
    @Transactional
    public int deletePieceByIds(Long[] pieceIds)
    {
        pieceMapper.deleteVersionByPieceIds(pieceIds);
        return pieceMapper.deletePieceByIds(pieceIds);
    }

    /**
     * 新增曲目版本信息
     */
    private void insertVersions(GuqinPiece piece)
    {
        List<GuqinPieceVersion> versions = piece.getVersions();
        if (versions != null && versions.size() > 0)
        {
            for (GuqinPieceVersion version : versions)
            {
                version.setPieceId(piece.getPieceId());
                version.setCreateBy(piece.getCreateBy() != null ? piece.getCreateBy() : piece.getUpdateBy());
                pieceMapper.insertVersion(version);
            }
        }
    }
}
