package com.example.saudejaconsultaservice.usecases;

import com.example.saudejaconsultaservice.entidades.ConsultaPage;
import com.example.saudejaconsultaservice.gateways.ConsultaGateway;

public class GetConsultaByPacienteIdUseCase {
    private final ConsultaGateway consultaGateway;

    public GetConsultaByPacienteIdUseCase(ConsultaGateway consultaGateway) {
        this.consultaGateway = consultaGateway;
    }

    public ConsultaPage executar(int page, int size, Long pacienteId) {
        return consultaGateway.getConsultaByPacienteId(page, size, pacienteId);
    }
}
