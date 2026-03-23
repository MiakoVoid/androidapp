package com.example.greenfinance.data.model;

import java.util.List;

import lombok.Data;

@Data
public class OcrBillParseResult {
    private Boolean billScene;
    private Integer sceneConfidence;
    private List<Bill> bills;

}
