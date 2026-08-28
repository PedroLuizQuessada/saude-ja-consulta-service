package com.example.saudejaconsultaservice.dtos;

import enums.StatusConsultaEnum;

import java.time.LocalDateTime;

public record ConsultaDto(Long id, Long paciente, Long medico, LocalDateTime data, StatusConsultaEnum status, String comentarios, Boolean domiciliar) {
}
