package com.example.greenfinance.data.remote.response;

import com.example.greenfinance.data.model.Bill;
import java.util.List;
import lombok.Data;

/**
 * OCR 识别结果响应
 */
@Data
public class OcrResponseVo {
    /**
     * 场景识别结果
     */
    private String billScene;
    
    /**
     * 场景识别置信度
     */
    private Double sceneConfidence;
    
    /**
     * 识别出的账单列表
     */
    private List<Bill> bills;
}
