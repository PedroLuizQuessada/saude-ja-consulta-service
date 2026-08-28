package com.example.saudejaconsultaservice.datasources;

import com.example.saudejaconsultaservice.dtos.ConsultaDto;
import com.example.saudejaconsultaservice.dtos.ConsultaDtoPage;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ConsultaDataSource {
    ConsultaDto saveConsulta(ConsultaDto consultaDto);
    Optional<ConsultaDto> getConsultaById(Long id);
    void deleteConsultaById(Long id);
    ConsultaDtoPage getConsultaByPacienteId(int page, int size, Long pacienteId);
    ConsultaDtoPage getConsultaByMedicoId(int page, int size, Long medicoId);
    void anularPacienteById(Long id);
    void anularMedicoById(Long id);
    Long countByMedicoAndDataInicioAndDataFim(Long medicoId, LocalDateTime inicio, LocalDateTime fim);
}
