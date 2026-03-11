package com.nallijaku.backend.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/chat")
public class ChatProxyController {
    
    private static final String CLOUD_FUNCTION_URL = "https://asia-northeast3-nalizaku.cloudfunctions.net/otherchat";
    
    @PostMapping("/otherchat")
    public ResponseEntity<String> proxyToCloudFunction(@RequestBody String requestBody) {
        RestTemplate restTemplate = new RestTemplate();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
        
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                CLOUD_FUNCTION_URL,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getBody());
                
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
