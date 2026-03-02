package com.springAI.OpenAi;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.ai.openai.api.OpenAiImageApi;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ImageGenController {

    private ChatClient chatClient;

    private OpenAiImageModel openAiImageModel;

    public ImageGenController(OpenAiImageModel openAiImageModel, OpenAiChatModel chatModel){
        this.openAiImageModel = openAiImageModel;
        chatClient = ChatClient.create(chatModel);
    }
    //image Options - help give properties in the image we are getting
    @GetMapping("image/{query}")
    public String genImage(@PathVariable String query){
        ImagePrompt prompt = new ImagePrompt(query, OpenAiImageOptions
                .builder()
                .quality("hd")
                .height(100)
                .style("natural")
                .build());
        ImageResponse imageResponse = openAiImageModel.call(prompt);

        return imageResponse.getResult().getOutput().getUrl();
    }

    @PostMapping("image/describe")
    public String descImage(@RequestParam String query , @RequestParam MultipartFile multipartFile){

//        System.out.println(multipartFile.getName());
        return chatClient.prompt()
                .user(us->us.text(query)
                        .media(MimeTypeUtils.IMAGE_JPEG, multipartFile.getResource()))
                .call()
                .content();
    }
}
