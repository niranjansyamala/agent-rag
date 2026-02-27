package com.oracle.ai.adf.rag.config;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface PersonalAssistant {
    @SystemMessage("""
        You are a personal assistant. 
        Answer the user's questions using ONLY the provided document context.
        If you don't know the answer, say you don't know.
        """)
    String ask(String question);
}
