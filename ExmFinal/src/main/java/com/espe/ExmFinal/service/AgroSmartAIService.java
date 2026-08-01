package com.espe.ExmFinal.service;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;


@AiService
public interface AgroSmartAIService {


    @UserMessage("""
            Redacta una frase publicitaria de máximo 100 caracteres
            para vender {{producto}} dirigido a {{audiencia}}.
            """)
    String generarPublicidad(
            @V("producto") String producto,
            @V("audiencia") String audiencia
    );

}