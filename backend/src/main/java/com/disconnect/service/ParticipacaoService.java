package com.disconnect.service;

import java.time.LocalDateTime;
import java.util.*;

import com.disconnect.domain.Evento;
import com.disconnect.domain.Participacao;
import com.disconnect.domain.Usuario;
import com.disconnect.domain.enums.StatusParticipacao;
import com.disconnect.dao.ParticipacaoDAO;
import com.disconnect.dao.EventoDAO;
import com.disconnect.dao.UsuarioDAO;

public class ParticipacaoService {

    private final EventoDAO eventoDAO;
    private final UsuarioDAO usuarioDAO;
    private final ParticipacaoDAO participacaoDAO;

    public ParticipacaoService() {
        this.eventoDAO = new EventoDAO();
        this.usuarioDAO = new UsuarioDAO();
        this.participacaoDAO = new ParticipacaoDAO();
    }

    public Participacao solicitarParticipacao(Integer id_solicitante, Integer id_evento, String mensagem_solicitacao) {
        Usuario usuario = usuarioDAO.buscarPorId(id_solicitante);
        Evento evento = eventoDAO.buscarPorId(id_evento);

        if (usuario == null || evento == null) {
            throw new IllegalArgumentException("Usuario ou Evento nao encontrado.");
        }

        if (evento.getDataEvento().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Nao e possivel solicitar participacao em eventos passados.");
        }

        if (evento.getOrganizador().getId().equals(id_solicitante)) {
            throw new IllegalStateException("Organizador nao pode solicitar participacao em seu proprio evento.");
        }

        if (participacaoDAO.buscarPorUsuarioEEvento(id_solicitante, id_evento) != null) {
            throw new IllegalStateException("Usuario ja solicitou participacao neste evento.");
        }

        Participacao participacao = new Participacao(usuario, evento, mensagem_solicitacao);

        return participacaoDAO.inserir(participacao);
    }

    public List<Participacao> listarPorEvento(Integer id_evento) {

        Evento evento = eventoDAO.buscarPorId(id_evento);

        if (evento == null) {
            throw new IllegalArgumentException("Evento nao encontrado.");
        }

        return participacaoDAO.listarPorEvento(id_evento);
    }

    public List<Participacao> listarPorUsuario(Integer id_usuario) {

        Usuario usuario = usuarioDAO.buscarPorId(id_usuario);

        if (usuario == null) {
            throw new IllegalArgumentException("Usuario nao encontrado.");
        }

        return participacaoDAO.listarPorUsuario(id_usuario);
    }

    public boolean deletar(Integer id_evento, Integer id_solicitante) {
        Participacao participacao = participacaoDAO.buscarPorUsuarioEEvento(id_solicitante, id_evento);

        if (participacao == null) {
            throw new IllegalArgumentException("Participacao nao encontrada.");
        }

        if (participacao.getStatus() == StatusParticipacao.APROVADO) {
            throw new IllegalStateException("Nao e possivel deletar participacao aprovada.");
        }

        return participacaoDAO.deletar(id_evento, id_solicitante);
    }

    public Participacao atualizar(Participacao participacao) {
        Participacao participacaoExistente = participacaoDAO
                .buscarPorUsuarioEEvento(participacao.getsolicitante().getId(), participacao.getEvento().getId());

        if (participacaoExistente == null) {
            throw new IllegalArgumentException("Participacao nao encontrada.");
        }

        if (participacaoExistente.getStatus() != StatusParticipacao.PENDENTE) {
            throw new IllegalStateException("Nao e possivel atualizar participacao respondida.");
        }

        return participacaoDAO.atualizar(participacao);
    }

    public Participacao responderSolicitacao(Participacao participacao) {
        Participacao participacaoExistente = participacaoDAO
                .buscarPorUsuarioEEvento(participacao.getsolicitante().getId(), participacao.getEvento().getId());

        if (participacaoExistente == null) {
            throw new IllegalArgumentException("Participacao nao encontrada.");
        }

        if (participacaoExistente.getStatus() != StatusParticipacao.PENDENTE) {
            throw new IllegalStateException("Nao e possivel responder solicitacao ja respondida.");
        }

        return participacaoDAO.responderSolicitacao(participacao);
    }

}
