package com.project.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class ExtractedDataDto {

    private Map<String, String> data;

    public ExtractedDataDto() {
        this.data = new LinkedHashMap<>();
    }

    public ExtractedDataDto(Map<String, String> data) {
        this.data = data;
    }

    public Map<String, String> getData() {
        return data;
    }

    public void setData(Map<String, String> data) {
        this.data = data;
    }

    public String getInvoiceNumber() {
        if (data != null) {
            if (data.containsKey("Invoice Number")) {
                return data.get("Invoice Number");
            }
            if (data.containsKey("Order ID")) {
                return data.get("Order ID");
            }
        }
        return null;
    }
}
