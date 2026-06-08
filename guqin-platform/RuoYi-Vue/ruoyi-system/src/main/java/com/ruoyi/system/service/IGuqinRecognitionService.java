package com.ruoyi.system.service;

import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.system.domain.vo.GuqinRecognitionResultVo;

public interface IGuqinRecognitionService
{
    GuqinRecognitionResultVo recognize(MultipartFile file);
}
