package com.example.saudejaconsultaservice.infrastructure.persistence.jpa.mappers;

import com.example.saudejaconsultaservice.dtos.ConsultaDto;
import com.example.saudejaconsultaservice.infrastructure.persistence.jpa.models.ConsultaJpa;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("jpa")
public class ConsultaJpaDtoMapper {

    public ConsultaJpa toJpa(ConsultaDto consultaDto) {
        return new  ConsultaJpa(consultaDto.id(), consultaDto.paciente(), consultaDto.medico(),
                consultaDto.data(), consultaDto.status(), consultaDto.comentarios(), consultaDto.domiciliar());
    }

    public ConsultaDto toDto(ConsultaJpa consultaJpa) {
        return new  ConsultaDto(consultaJpa.getId(), consultaJpa.getPaciente(), consultaJpa.getMedico(),
                consultaJpa.getData(), consultaJpa.getStatus(), consultaJpa.getComentarios(), consultaJpa.getDomiciliar());
    }

}
