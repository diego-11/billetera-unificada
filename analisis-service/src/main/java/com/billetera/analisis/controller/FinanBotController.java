package com.billetera.analisis.controller;

import com.billetera.analisis.dto.ChatRequest;
import com.billetera.analisis.dto.ChatResponse;
import com.billetera.analisis.service.FinanBotService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Chat con FinanBot: /api/analisis/chat */
@RestController
@RequestMapping("/api/analisis")
public class FinanBotController {

    private final FinanBotService finanBot;

    public FinanBotController(FinanBotService finanBot) {
        this.finanBot = finanBot;
    }

    /** POST /api/analisis/chat  {"titularId": 1, "pregunta": "¿En qué estoy gastando más este mes?"} */
    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest req) {
        return finanBot.responder(req);
    }
}
