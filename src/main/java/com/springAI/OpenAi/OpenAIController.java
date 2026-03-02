package com.springAI.OpenAi;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Component
@RestController
public class OpenAIController {

    private OpenAiChatModel chatModel;
    private ChatClient chatClient;
    ChatMemory chatMemory = MessageWindowChatMemory.builder().build();

    public OpenAIController(OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    // via this we can work with diffrent Ai chat models
//    public OpenAIController(ChatClient.Builder builder){
//        this.chatClient = builder.defaultAdvisors(MessageChatMemoryAdvisor).builder(chatMemory).build();
//    }

    @GetMapping("/api/{message}")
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

        @PostMapping("/api/recommend")
        public String username(@RequestParam String type ,
                               @RequestParam String year , @RequestParam String lang){
            String temp = """
                        I want to watch a {type} movie tonight with 
                        good rating looking for movie of {year} of {lang}
                        
                    """;


            PromptTemplate promptTemplate = new PromptTemplate(temp);
            Prompt prompt = promptTemplate.create(Map.of("type", type, "year", year, "lang", lang));


            String response = chatClient
                        .prompt(prompt)
                        .call()
                        .content();

            return response;
        }

        @Autowired
        private EmbeddingModel embeddingModel;
        @RequestMapping("/api/embedding")
        public float[] embeddings(@RequestParam String text){
            return embeddingModel.embed(text);
        }

        @PostMapping("/api/similarity")
        private double getSimilarity(@RequestParam String text1 , @RequestParam String text2){

            float[] embedding1 = embeddingModel.embed(text1);
            float[] embedding2 = embeddingModel.embed(text2);

            double dotProduct = 0;
            double norm1 = 0;
            double norm2 = 0;

            for(int i = 0 ; i< embedding1.length ; i++){
                dotProduct += embedding1[i] *embedding2[i];
                norm1 += Math.pow(embedding1[i], 2);
                norm2 += Math.pow(embedding2[i], 2);
            }

            return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));

        }

        @Autowired
        private VectorStore vectorStore;

        @PostMapping("/api/product")
        public List<Document> getProducts(@RequestParam String text){
//            return  vectorStore.similaritySearch(text);
            return vectorStore.similaritySearch(SearchRequest.builder().query(text).topK(2).build());
        }
    //notworking
    // it will give the - Kid Color kit upon , asking "suggest a art kit for kids"
    @PostMapping("/api/ask")
    public String getAnswerUsingRag(@RequestBody String query) {

        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(5)
                .build();

        return chatClient
                .prompt(query)
                .advisors(
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .searchRequest(searchRequest)
                                .build()
                )
                .call()
                .content();
    }

}
