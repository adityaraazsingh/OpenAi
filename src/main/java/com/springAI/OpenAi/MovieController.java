package com.springAI.OpenAi;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class MovieController {

    private ChatClient chatClient;

    public MovieController(OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @GetMapping("movies")
    public List<String> getMovies(@RequestParam String name){
        String message = """
                    List top 5 movie of {name}
                    {format}
                """;
        ListOutputConverter opCon = new ListOutputConverter(new DefaultConversionService());

        PromptTemplate template = new PromptTemplate(message);
        Prompt prompt = template.create(Map.of(
                        "name", name,
                        "format", opCon.getFormat()
                )
        );

        List<String> movies = opCon.convert(chatClient.prompt(prompt).call().content());

        return movies;
    }

    @GetMapping("movie")
    public List<Movie> getMovieData(@RequestParam String name){
        String message = """
                    List top 5 movie of {name}
                    {format}
                """;

        BeanOutputConverter<List<Movie>> opCon = new BeanOutputConverter<>(
//                Movie.class
                new ParameterizedTypeReference<List<Movie>>() {}
        );

        PromptTemplate template = new PromptTemplate(message);
        Prompt prompt = template.create(Map.of(
                        "name", name,
                        "format", opCon.getFormat()
                )
        );

        List<Movie> movie = (List<Movie>) opCon.convert(chatClient.prompt(prompt).call().content());

        return movie;
    }
}
