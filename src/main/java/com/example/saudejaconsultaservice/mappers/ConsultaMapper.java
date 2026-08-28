package com.example.saudejaconsultaservice.mappers;

import com.example.saudejaconsultaservice.dtos.ConsultaDto;
import com.example.saudejaconsultaservice.entidades.Consulta;
import dtos.requests.CriarConsultaRequest;
import dtos.responses.ConsultaResponse;
import enums.StatusConsultaEnum;

public class ConsultaMapper {
    private ConsultaMapper() {}

    public static Consulta toEntidade(Long pacienteId, CriarConsultaRequest criarConsultaRequest) {
        return new Consulta(null, pacienteId, null, criarConsultaRequest.data(), StatusConsultaEnum.SOLICITADA,
                null, criarConsultaRequest.domiciliar());
    }

    public static Consulta toEntidade(ConsultaDto consultaDto) {
        return new Consulta(consultaDto.id(), consultaDto.paciente(), consultaDto.medico(), consultaDto.data(), consultaDto.status(),
                consultaDto.comentarios(), consultaDto.domiciliar());
    }

    public static ConsultaDto toDto(Consulta consulta) {
        return new ConsultaDto(consulta.getId(), consulta.getPaciente(), consulta.getMedico(), consulta.getData(), consulta.getStatus(),
                consulta.getComentarios(), consulta.getDomiciliar());
    }

    public static ConsultaResponse toResponse(Consulta consulta) {
        return new ConsultaResponse(consulta.getId(), consulta.getPaciente(), consulta.getMedico(), consulta.getData(), consulta.getStatus(),
                consulta.getComentarios(), consulta.getDomiciliar());
    }
}
