package org.example.ebankbot.controllers;

import jakarta.ws.rs.core.MediaType;
import org.example.ebankbot.agents.EbankAIAgent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.awt.*;

@RestController
public class EbankChatbotControllers {
    private EbankAIAgent ebankAIAgent;
    public EbankChatbotControllers(EbankAIAgent ebankAIAgent) {
        this.ebankAIAgent = ebankAIAgent;
    }

    @GetMapping(value = "/chat",produces= MediaType.TEXT_PLAIN)
    public String chat(@RequestParam(name = "query",defaultValue = "Bonjour") String query){
  return ebankAIAgent.chat(new Prompt(query));
    }
    @GetMapping(value = "/chatStream", produces = MediaType.TEXT_PLAIN)
    public Flux<String> chatStream(
            @RequestParam(name = "query", defaultValue = "Bonjour") String query){
        return ebankAIAgent.chatStream(new Prompt(query));
    }
}
