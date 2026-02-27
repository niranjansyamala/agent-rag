package com.oracle.ai.adf.rag.controller;

import com.oracle.ai.adf.rag.config.PersonalAssistant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final PersonalAssistant personalAssistant;
    public AssistantController(PersonalAssistant personalAssistant) {
        this.personalAssistant = personalAssistant;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String question) {
        return personalAssistant.ask(question);
    }



}
