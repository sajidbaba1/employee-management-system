package com.example.mvpapplication.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Component
public class LangflowClient {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${langflow.webhook.url:http://localhost:7860/api/v1/webhook/cb6c00d1-a443-4eb7-99e4-f48c2b413ca2}")
    private String webhookUrl;

    @Value("${langflow.run.url:http://localhost:7860/api/v1/run/cb6c00d1-a443-4eb7-99e4-f48c2b413ca2}")
    private String runUrl;

    @Value("${langflow.mode:webhook}") // values: webhook | run
    private String mode;

    @Value("${langflow.auth.enabled:false}")
    private boolean authEnabled;

    @Value("${langflow.auth.header:Authorization}")
    private String authHeaderName;

    @Value("${langflow.auth.token:}")
    private String authToken;

    @Value("${langflow.poll.maxMillis:30000}")
    private long pollMaxMillis;

    @Value("${langflow.poll.intervalMillis:500}")
    private long pollIntervalMillis;

    public Map<String, Object> call(String prompt, Map<String, Object> context) {
        if ("run".equalsIgnoreCase(mode)) {
            return callRunApi(prompt, context);
        }
        Map<String, Object> payload = new HashMap<>();
        payload.put("input_value", prompt);

        Map<String, Object> inputs = new HashMap<>();
        if (context != null) inputs.put("context", context);
        payload.put("inputs", inputs);

        Map<String, Object> config = new HashMap<>();
        config.put("use_cache", false);
        payload.put("config", config);

        payload.put("tweaks", new HashMap<>());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (authEnabled && authToken != null && !authToken.isBlank()) {
            headers.set(authHeaderName, authToken);
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
        Map<String, Object> initial = restTemplate.postForObject(webhookUrl, entity, Map.class);

        // If Langflow returns an async task response, poll until completed
        if (initial != null) {
            Object status = initial.get("status");
            Object taskId = initial.get("task_id");
            if (Objects.equals(status, "in progress") && taskId != null) {
                return pollTask(String.valueOf(taskId), headers);
            }
        }

        return initial;
    }

    private Map<String, Object> callRunApi(String prompt, Map<String, Object> context) {
        // Compose a single input_value including optional context
        StringBuilder sb = new StringBuilder();
        if (context != null && !context.isEmpty()) {
            sb.append("Context (JSON): ").append(context).append("\n\n");
        }
        sb.append(prompt);

        Map<String, Object> payload = new HashMap<>();
        payload.put("output_type", "text");
        payload.put("input_type", "text");
        payload.put("input_value", sb.toString());
        payload.put("session_id", UUID.randomUUID().toString());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (authEnabled && authToken != null && !authToken.isBlank()) {
            headers.set(authHeaderName, authToken);
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
        return restTemplate.postForObject(runUrl, entity, Map.class);
    }

    private Map<String, Object> pollTask(String taskId, HttpHeaders headers) {
        long start = System.currentTimeMillis();
        String url = webhookBase(tasksBase(webhookUrl)) + "/" + taskId;
        while (System.currentTimeMillis() - start < pollMaxMillis) {
            try {
                HttpEntity<Void> req = new HttpEntity<>(headers);
                ResponseEntity<Map> resp = restTemplate.exchange(url, org.springframework.http.HttpMethod.GET, req, Map.class);
                Map<String, Object> body = resp.getBody();
                if (body == null) {
                    Thread.sleep(pollIntervalMillis);
                    continue;
                }
                Object status = body.get("status");
                if (Objects.equals(status, "completed")) {
                    Object result = body.get("result");
                    if (result instanceof Map<?, ?> rmap) {
                        //noinspection unchecked
                        return (Map<String, Object>) rmap;
                    }
                    return body;
                }
                if (Objects.equals(status, "failed") || Objects.equals(status, "error")) {
                    return body; // let upper layer surface error
                }
                Thread.sleep(pollIntervalMillis);
            } catch (Exception ignored) {
                try { Thread.sleep(pollIntervalMillis); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
        Map<String, Object> timeout = new HashMap<>();
        timeout.put("status", "timeout");
        timeout.put("message", "Langflow task polling exceeded max wait time");
        timeout.put("task_id", taskId);
        return timeout;
    }

    // Derive tasks endpoint base from webhook URL
    private String tasksBase(String url) {
        // typical webhook: http://host/api/v1/webhook/{flow_id}
        // tasks base: http://host/api/v1/tasks
        int idx = url.indexOf("/api/");
        if (idx > -1) {
            String host = url.substring(0, idx);
            return host + "/api/v1/tasks";
        }
        return url.replace("/webhook", "/tasks");
    }

    // Build full tasks URL
    private String webhookBase(String tasksBase) {
        return tasksBase;
    }
}
