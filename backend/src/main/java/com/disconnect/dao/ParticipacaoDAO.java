package com.disconnect.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import com.disconnect.domain.Evento;
import com.disconnect.domain.Participacao;
import com.disconnect.domain.Usuario;
import com.disconnect.domain.enums.FrequenciaEvento;
import com.disconnect.domain.enums.StatusParticipacao;
import com.disconnect.util.ConnectionFactory;

public class ParticipacaoDAO {

    private final EventoDAO eventoDAO;
    private final UsuarioDAO usuarioDAO;

    public ParticipacaoDAO() {
        this.eventoDAO = new EventoDAO();
        this.usuarioDAO = new UsuarioDAO();
    }

    public Participacao inserir(Participacao participacao) {
        String sql = "INSERT INTO Participacao (Id_evento, Id_solicitante, Status, Data_solicitacao, Mensagem_solicitacao) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, participacao.getEvento().getId());
                stmt.setInt(2, participacao.getsolicitante().getId());
                stmt.setString(3, participacao.getStatus().name());
                stmt.setTimestamp(4, Timestamp.valueOf(participacao.getDataSolicitacao()));
                stmt.setString(5, participacao.getMensagemResposta());
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("Nao foi possivel criar participacao.");
                    }
                    return participacao; // Por enquanto
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao persistir Participacao no banco: " + e.getMessage(), e);
        }
    }

    public List<Participacao> listarPorEvento(Integer idEvento) {
        String sql = "SELECT * FROM Participacao WHERE Id_evento = ?";
        return listarPorParametro(sql, idEvento);

    }

    public List<Participacao> listarPorUsuario(Integer idUsuario) {
        String sql = "SELECT * FROM Participacao WHERE Id_solicitante = ?";
        return listarPorParametro(sql, idUsuario);

    }

    private List<Participacao> listarPorParametro(String sql, Integer parametro) {
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, parametro);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Participacao> participacoes = new ArrayList<>();
                while (rs.next()) {
                    participacoes.add(mapParticipacao(rs));
                }
                return participacoes;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar Participacoes: " + e.getMessage(), e);
        }
    }

    private Participacao mapParticipacao(ResultSet rs) throws SQLException {
        Participacao participacao = new Participacao();

        String status = rs.getString("Status");
        if (status != null && !status.isBlank()) {
            participacao.setStatus(StatusParticipacao.valueOf(status));
        }

        Timestamp dataSolicitacao = rs.getTimestamp("Data_solicitacao");
        if (dataSolicitacao != null) {
            participacao.setDataSolicitacao(dataSolicitacao.toLocalDateTime());
        }

        participacao.setMensagemSolicitacao(rs.getString("Mensagem_solicitacao"));
        participacao.setMensagemResposta(rs.getString("Mensagem_resposta"));

        Timestamp dataResposta = rs.getTimestamp("Data_resposta");
        if (dataResposta != null) {
            participacao.setDataResposta(dataResposta.toLocalDateTime());
        }

        Usuario solicitante = usuarioDAO.buscarPorId(rs.getInt("Id_usuario"));
        Evento evento = eventoDAO.buscarPorId(rs.getInt("Id_evento"));
        participacao.setsolicitante(solicitante);
        participacao.setEvento(evento);
        return participacao;
    }
}
