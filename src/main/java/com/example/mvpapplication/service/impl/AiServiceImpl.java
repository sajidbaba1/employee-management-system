package com.example.mvpapplication.service.impl;

import com.example.mvpapplication.dto.AiAssistRequest;
import com.example.mvpapplication.dto.AiAssistResponse;
import com.example.mvpapplication.integration.LangflowClient;
import com.example.mvpapplication.service.AiService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class AiServiceImpl implements AiService {

    private final LangflowClient langflowClient;

    public AiServiceImpl(LangflowClient langflowClient) {
        this.langflowClient = langflowClient;
    }

    @Override
    public AiAssistResponse assist(AiAssistRequest request) {
        Map<String, Object> result = langflowClient.call(request.getPrompt(), request.getContext());
        String text = extractText(result);
        return new AiAssistResponse(text, result);
    }

    // Tries to extract the common Langflow response shape
    private String extractText(Map<String, Object> result) {
        try {
            Object outputsObj = result.get("outputs");
            if (outputsObj instanceof List<?> outputs && !outputs.isEmpty()) {
                Object item0 = outputs.get(0);
                if (item0 instanceof Map<?, ?> m0) {
                    Object innerOutputs = m0.get("outputs");
                    if (innerOutputs instanceof List<?> inList && !inList.isEmpty()) {
                        Object in0 = inList.get(0);
                        if (in0 instanceof Map<?, ?> m1) {
                            Object resultsObj = m1.get("results");
                            if (resultsObj instanceof List<?> rList && !rList.isEmpty()) {
                                Object r0 = rList.get(0);
                                if (r0 instanceof Map<?, ?> rMap) {
                                    Object textObj = rMap.get("text");
                                    if (textObj != null) return String.valueOf(textObj);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return result != null ? result.toString() : "";
    }
}
