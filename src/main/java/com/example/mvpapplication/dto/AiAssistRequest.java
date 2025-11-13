package com.example.mvpapplication.dto;

import java.util.Map;

public class AiAssistRequest {
    private String prompt;
    private Map<String, Object> context;

    public AiAssistRequest() {}

    public AiAssistRequest(String prompt, Map<String, Object> context) {
        this.prompt = prompt;
        this.context = context;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public Map<String, Object> getContext() {
        return context;
    }

    public void setContext(Map<String, Object> context) {
        this.context = context;
    }
}
