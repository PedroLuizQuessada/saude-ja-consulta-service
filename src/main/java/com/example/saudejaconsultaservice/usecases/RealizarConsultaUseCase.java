package com.example.saudejaconsultaservice.usecases;

import com.example.saudejaconsultaservice.entidades.Consulta;
import com.example.saudejaconsultaservice.exceptions.BadArgumentException;
import com.example.saudejaconsultaservice.gateways.ConsultaGateway;
import com.example.saudejaconsultaservice.mappers.ConsultaMapper;
import dtos.requests.RealizarConsultaRequest;
import enums.StatusConsultaEnum;

import java.util.Objects;

public class RealizarConsultaUseCase {
    private final ConsultaGateway consultaGateway;

    public RealizarConsultaUseCase(ConsultaGateway consultaGateway) {
        this.consultaGateway = consultaGateway;
    }

    public Consulta executar(Long consultaId, RealizarConsultaRequest realizarConsultaRequest) {
        Consulta consulta = consultaGateway.getConsultaById(consultaId);

        if (!Objects.equals(consulta.getStatus(), StatusConsultaEnum.AGENDADA))
            throw new BadArgumentException("Apenas consultas com status agendada podem ser realizadas.");

        String mensagemErro = "";
        try {
            consulta.setComentarios(realizarConsultaRequest.comentarios());
        }
        catch (RuntimeException e) {
            mensagemErro = mensagemErro + " " + e.getMessage();
        }
        try {
            consulta.setStatus(StatusConsultaEnum.REALIZADA);
        }
        catch (RuntimeException e) {
            mensagemErro = mensagemErro + " " + e.getMessage();
        }

        if (!mensagemErro.isEmpty())
            throw new BadArgumentException(mensagemErro);

        return consultaGateway.saveConsulta(ConsultaMapper.toDto(consulta));
    }
}
