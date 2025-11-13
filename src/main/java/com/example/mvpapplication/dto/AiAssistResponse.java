package com.example.mvpapplication.dto;

import java.util.Map;

public class AiAssistResponse {
    private String text;
    private Map<String, Object> raw;

    public AiAssistResponse() {}

    public AiAssistResponse(String text, Map<String, Object> raw) {
        this.text = text;
        this.raw = raw;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Map<String, Object> getRaw() {
        return raw;
    }

    public void setRaw(Map<String, Object> raw) {
        this.raw = raw;
    }
}
