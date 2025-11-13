package com.example.mvpapplication.service;

import com.example.mvpapplication.dto.AiAssistRequest;
import com.example.mvpapplication.dto.AiAssistResponse;

public interface AiService {
    AiAssistResponse assist(AiAssistRequest request);
}
