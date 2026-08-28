package com.example.saudejaconsultaservice.usecases;

import com.example.saudejaconsultaservice.entidades.Consulta;
import com.example.saudejaconsultaservice.exceptions.BadArgumentException;
import com.example.saudejaconsultaservice.gateways.ConsultaGateway;
import com.example.saudejaconsultaservice.gateways.NotificacaoGateway;
import com.example.saudejaconsultaservice.gateways.UsuarioGateway;
import com.example.saudejaconsultaservice.mappers.ConsultaMapper;
import com.example.saudejaconsultaservice.utils.DataUtil;
import dtos.requests.CriarConsultaRequest;
import dtos.requests.EnviarNotificacaoRequest;
import dtos.requests.PacienteIdPageRequest;
import dtos.responses.UsuarioEmailPageResponse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class CriarConsultaUseCase {

    private static final String ASSUNTO_NOTIFICACAO = "Sua consulta foi criada.";
    private static final String MENSAGEM_NOTIFICACAO = "Sua consulta foi criada e solicitada para %s no posto de saúde do Saúde Já.";

    private final ConsultaGateway consultaGateway;
    private final UsuarioGateway usuarioGateway;
    private final NotificacaoGateway notificacaoGateway;

    public CriarConsultaUseCase(ConsultaGateway consultaGateway, UsuarioGateway usuarioGateway, NotificacaoGateway notificacaoGateway) {
        this.consultaGateway = consultaGateway;
        this.usuarioGateway = usuarioGateway;
        this.notificacaoGateway = notificacaoGateway;
    }

    public Consulta executar(Long pacienteId, CriarConsultaRequest criarConsultaRequest) {
        Consulta consulta = ConsultaMapper.toEntidade(pacienteId, criarConsultaRequest);

        if (consulta.getData().isBefore(LocalDateTime.now()))
            throw new BadArgumentException("Consultas não podem ser criadas com data retroativa.");

        Consulta consultaCriada = consultaGateway.saveConsulta(ConsultaMapper.toDto(consulta));

        PacienteIdPageRequest pacienteIdPageRequest = new PacienteIdPageRequest(0, 1, List.of(consultaCriada.getPaciente()));
        UsuarioEmailPageResponse usuarioEmailPageResponse = usuarioGateway.getUsuarioPacienteEmailFromId(pacienteIdPageRequest);

        if (Objects.isNull(usuarioEmailPageResponse.getContent()) || usuarioEmailPageResponse.getContent().isEmpty() ||
                Objects.isNull(usuarioEmailPageResponse.getContent().getFirst()) || usuarioEmailPageResponse.getContent().getFirst().isBlank())
            throw new BadArgumentException("E-mail do paciente não encontrado.");

        notificacaoGateway.enviarNotificacao(new EnviarNotificacaoRequest(usuarioEmailPageResponse.getContent().getFirst(),
                ASSUNTO_NOTIFICACAO, String.format(MENSAGEM_NOTIFICACAO, DataUtil.getDataFormatada(consulta.getData()))));

        return consultaCriada;
    }
}
