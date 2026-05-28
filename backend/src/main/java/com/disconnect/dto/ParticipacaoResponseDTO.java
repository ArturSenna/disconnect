package com.disconnect.dto;

import java.time.LocalDateTime;

import com.disconnect.domain.Evento;
import com.disconnect.domain.Participacao;
import com.disconnect.domain.Usuario;
import com.disconnect.domain.enums.StatusParticipacao;

public class ParticipacaoResponseDTO {

    private Usuario solicitante;
    private Evento evento;
    private StatusParticipacao status;
    private LocalDateTime dataSolicitacao;
    private String mensagemSolicitacao;
    private String mensagemResposta;
    private LocalDateTime dataResposta;

    public ParticipacaoResponseDTO(Participacao participacao) {
        this.solicitante = participacao.getsolicitante();
        this.evento = participacao.getEvento();
        this.status = participacao.getStatus();
        this.dataSolicitacao = participacao.getDataSolicitacao();
        this.mensagemSolicitacao = participacao.getMensagemSolicitacao();
        this.mensagemResposta = participacao.getMensagemResposta();
        this.dataResposta = participacao.getDataResposta();
    }

    public Usuario getsolicitante() {
        return solicitante;
    }

    public void setsolicitante(Usuario solicitante) {
        this.solicitante = solicitante;
    }

    public Evento getEvento() {
        return evento;
    }

    public void setEvento(Evento evento) {
        this.evento = evento;
    }

    public StatusParticipacao getStatus() {
        return status;
    }

    public void setStatus(StatusParticipacao status) {
        this.status = status;
    }

    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }

    public void setDataSolicitacao(LocalDateTime dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }

    public String getMensagemSolicitacao() {
        return mensagemSolicitacao;
    }

    public void setMensagemSolicitacao(String mensagemSolicitacao) {
        this.mensagemSolicitacao = mensagemSolicitacao;
    }

    public String getMensagemResposta() {
        return mensagemResposta;
    }

    public void setMensagemResposta(String mensagemResposta) {
        this.mensagemResposta = mensagemResposta;
    }

    public LocalDateTime getDataResposta() {
        return dataResposta;
    }

    public void setDataResposta(LocalDateTime dataResposta) {
        this.dataResposta = dataResposta;
    }
}
