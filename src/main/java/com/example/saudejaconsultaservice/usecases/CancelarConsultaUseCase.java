package com.example.saudejaconsultaservice.usecases;

import com.example.saudejaconsultaservice.entidades.Consulta;
import com.example.saudejaconsultaservice.exceptions.BadArgumentException;
import com.example.saudejaconsultaservice.gateways.ConsultaGateway;
import com.example.saudejaconsultaservice.gateways.NotificacaoGateway;
import com.example.saudejaconsultaservice.gateways.UsuarioGateway;
import com.example.saudejaconsultaservice.mappers.ConsultaMapper;
import com.example.saudejaconsultaservice.utils.DataUtil;
import dtos.requests.EnviarNotificacaoRequest;
import dtos.requests.PacienteIdPageRequest;
import dtos.responses.UsuarioEmailPageResponse;
import enums.StatusConsultaEnum;

import java.util.List;
import java.util.Objects;

public class CancelarConsultaUseCase {

    private static final String ASSUNTO_NOTIFICACAO = "Sua consulta foi cancelada.";
    private static final String MENSAGEM_NOTIFICACAO = "Sua consulta de %s foi cancelada no posto de saúde do Saúde Já.";
    private final ConsultaGateway consultaGateway;
    private final UsuarioGateway usuarioGateway;
    private final NotificacaoGateway notificacaoGateway;

    public CancelarConsultaUseCase(ConsultaGateway consultaGateway, UsuarioGateway usuarioGateway, NotificacaoGateway notificacaoGateway) {
        this.consultaGateway = consultaGateway;
        this.usuarioGateway = usuarioGateway;
        this.notificacaoGateway = notificacaoGateway;
    }

    public Consulta executar(Long consultaId) {
        Consulta consulta = consultaGateway.getConsultaById(consultaId);

        if (Objects.equals(consulta.getStatus(), StatusConsultaEnum.CANCELADA) ||
                Objects.equals(consulta.getStatus(), StatusConsultaEnum.REALIZADA))
            throw new BadArgumentException("Consultas com status cancelada e realizada não podem ser canceladas.");

        String mensagemErro = "";
        try {
            consulta.setStatus(StatusConsultaEnum.CANCELADA);
        }
        catch (RuntimeException e) {
            mensagemErro = mensagemErro + " " + e.getMessage();
        }

        if (!mensagemErro.isEmpty())
            throw new BadArgumentException(mensagemErro);

        Consulta consultaCancelada = consultaGateway.saveConsulta(ConsultaMapper.toDto(consulta));

        PacienteIdPageRequest pacienteIdPageRequest = new PacienteIdPageRequest(0, 1, List.of(consultaCancelada.getPaciente()));
        UsuarioEmailPageResponse usuarioEmailPageResponse = usuarioGateway.getUsuarioPacienteEmailFromId(pacienteIdPageRequest);

        if (Objects.isNull(usuarioEmailPageResponse.getContent()) || usuarioEmailPageResponse.getContent().isEmpty() ||
                Objects.isNull(usuarioEmailPageResponse.getContent().getFirst()) || usuarioEmailPageResponse.getContent().getFirst().isBlank())
            throw new BadArgumentException("E-mail do paciente não encontrado.");

        notificacaoGateway.enviarNotificacao(new EnviarNotificacaoRequest(usuarioEmailPageResponse.getContent().getFirst(),
                ASSUNTO_NOTIFICACAO, String.format(MENSAGEM_NOTIFICACAO, DataUtil.getDataFormatada(consulta.getData()))));

        return consultaCancelada;
    }
}
