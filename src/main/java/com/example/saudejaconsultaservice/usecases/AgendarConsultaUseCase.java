package com.example.saudejaconsultaservice.usecases;

import com.example.saudejaconsultaservice.entidades.Consulta;
import com.example.saudejaconsultaservice.exceptions.BadArgumentException;
import com.example.saudejaconsultaservice.gateways.ConsultaGateway;
import com.example.saudejaconsultaservice.gateways.NotificacaoGateway;
import com.example.saudejaconsultaservice.gateways.UsuarioGateway;
import com.example.saudejaconsultaservice.mappers.ConsultaMapper;
import com.example.saudejaconsultaservice.utils.DataUtil;
import dtos.requests.AgendarConsultaRequest;
import dtos.requests.EnviarNotificacaoRequest;
import dtos.requests.PacienteIdPageRequest;
import dtos.responses.UsuarioEmailPageResponse;
import enums.StatusConsultaEnum;

import java.util.List;
import java.util.Objects;

public class AgendarConsultaUseCase {

    private static final String ASSUNTO_NOTIFICACAO = "Sua consulta foi agendada.";
    private static final String MENSAGEM_NOTIFICACAO = "Sua consulta foi agendada no posto de saúde do Saúde Já para %s.";

    private final ConsultaGateway consultaGateway;
    private final UsuarioGateway usuarioGateway;
    private final NotificacaoGateway notificacaoGateway;

    public AgendarConsultaUseCase(ConsultaGateway consultaGateway, UsuarioGateway usuarioGateway, NotificacaoGateway notificacaoGateway) {
        this.consultaGateway = consultaGateway;
        this.usuarioGateway = usuarioGateway;
        this.notificacaoGateway = notificacaoGateway;
    }

    public Consulta executar(Long consultaId, AgendarConsultaRequest agendarConsultaRequest) {
        Consulta consulta = consultaGateway.getConsultaById(consultaId);

        if (!Objects.equals(consulta.getStatus(), StatusConsultaEnum.SOLICITADA) &&
                !Objects.equals(consulta.getStatus(), StatusConsultaEnum.AGENDADA))
            throw new BadArgumentException("Apenas consultas com status de solicitada e agendada podem ser agendadas.");

        String mensagemErro = "";
        try {
            consulta.setData(agendarConsultaRequest.data());
        }
        catch (RuntimeException e) {
            mensagemErro = mensagemErro + " " + e.getMessage();
        }
        try {
            consulta.setMedico(agendarConsultaRequest.medico());
        }
        catch (RuntimeException e) {
            mensagemErro = mensagemErro + " " + e.getMessage();
        }
        try {
            consulta.setStatus(StatusConsultaEnum.AGENDADA);
        }
        catch (RuntimeException e) {
            mensagemErro = mensagemErro + " " + e.getMessage();
        }

        if (!mensagemErro.isEmpty())
            throw new BadArgumentException(mensagemErro);

        if (consultaGateway.countByMedicoAndDataInicioAndDataFim(consulta.getMedico(), consulta.getData().minusMinutes(30), consulta.getData().plusMinutes(30)) > 0)
            throw new BadArgumentException(String.format("Médico %d já possui outro agendamento para o horário informado", consulta.getMedico()));

        Consulta consultaAgendada = consultaGateway.saveConsulta(ConsultaMapper.toDto(consulta));

        PacienteIdPageRequest pacienteIdPageRequest = new PacienteIdPageRequest(0, 1, List.of(consultaAgendada.getPaciente()));
        UsuarioEmailPageResponse usuarioEmailPageResponse = usuarioGateway.getUsuarioPacienteEmailFromId(pacienteIdPageRequest);

        if (Objects.isNull(usuarioEmailPageResponse.getContent()) || usuarioEmailPageResponse.getContent().isEmpty() ||
                Objects.isNull(usuarioEmailPageResponse.getContent().getFirst()) || usuarioEmailPageResponse.getContent().getFirst().isBlank())
            throw new BadArgumentException("E-mail do paciente não encontrado.");

        notificacaoGateway.enviarNotificacao(new EnviarNotificacaoRequest(usuarioEmailPageResponse.getContent().getFirst(),
                ASSUNTO_NOTIFICACAO, String.format(MENSAGEM_NOTIFICACAO, DataUtil.getDataFormatada(consulta.getData()))));

        return consultaAgendada;
    }
}
