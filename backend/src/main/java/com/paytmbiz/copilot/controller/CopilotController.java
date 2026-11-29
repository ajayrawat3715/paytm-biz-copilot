package com.paytmbiz.copilot.controller;

import com.paytmbiz.copilot.dto.Requests;
import com.paytmbiz.copilot.service.CopilotChatService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/copilot")
public class CopilotController {

    private final CopilotChatService copilotChatService;

    public CopilotController(CopilotChatService copilotChatService) {
        this.copilotChatService = copilotChatService;
    }

    @PostMapping("/chat")
    public Requests.ChatResponseDto chat(@RequestBody Requests.ChatRequest request) {
        return copilotChatService.ask(request);
    }
}
