package com.disconnect.controller;

import static spark.Spark.delete;
import static spark.Spark.get;
import static spark.Spark.post;
import static spark.Spark.put;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import com.disconnect.domain.Participacao;
import com.disconnect.service.ParticipacaoService;
import com.disconnect.dto.ParticipacaoRequestDTO;
import com.disconnect.dto.ParticipacaoResponseDTO;
import com.google.gson.Gson;

public class ParticipacaoController {

    private final ParticipacaoService participacaoService;
    private final Gson gson;

    public ParticipacaoController() {
        this.participacaoService = new ParticipacaoService();
        this.gson = new Gson();
    }

    public void registerRoutes() {

        post("/api/participacao", (request, response) -> {
            response.type("aplication/json");
            try {
                ParticipacaoRequestDTO participacaoRequest = gson.fromJson(request.body(),
                        ParticipacaoRequestDTO.class);

                if (participacaoRequest == null) {
                    throw new IllegalArgumentException("Corpo da requisicao invalido.");
                }

                ParticipacaoResponseDTO participacaoResponse = new ParticipacaoResponseDTO(
                        participacaoService.solicitarParticipacao(participacaoRequest.getId_solicitante(),
                                participacaoRequest.getId_evento(), participacaoRequest.getMensagem_solicitacao()));

                response.status(201);
                return gson.toJson(participacaoResponse);
            } catch (IllegalArgumentException | IllegalStateException e) {
                response.status(400);
                return gson.toJson(Map.of("error", e.getMessage()));
            } catch (Exception e) {
                response.status(500);
                return gson.toJson(Map.of("error", "Erro interno do servidor: " + e.getMessage()));
            }
        });

    }

}
