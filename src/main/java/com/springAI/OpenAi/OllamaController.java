package com.springAI.OpenAi;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Component
@RestController
public class OllamaController {
    private ChatClient chatClient;

//    public OpenAIController(OpenAiChatModel chatModel) {
//        this.chatClient = ChatClient.create(chatModel);
//    }

    // via this we can work with diffrent Ai chat models
//    public OpenAIController(ChatClient.Builder builder){
//        this.chatClient = builder.defaultAdvisors(MessageChatMemoryAdvisor).builder(chatMemory).build();
//    }

//    @GetMapping("/api/{message}")
    public String getAnswer(@PathVariable String message){
//            String response = chatModel.call(message);
//            String response = chatClient
//                    .prompt(message)
//                    .call()
//                    .content();

        ChatResponse chatResponse = chatClient
                .prompt(message)
                .call()
                .chatResponse();

        System.out.println(chatResponse.getMetadata().getModel());

        String response = chatResponse
                .getResult()
                .getOutput()
                .getText();

        return "Using Chat Client  : "+ response;
    }
}
