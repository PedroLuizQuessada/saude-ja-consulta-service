package com.example.saudejaconsultaservice.usecases;

import com.example.saudejaconsultaservice.entidades.ConsultaPage;
import com.example.saudejaconsultaservice.gateways.ConsultaGateway;

public class GetConsultaByMedicoIdUseCase {
    private final ConsultaGateway consultaGateway;

    public GetConsultaByMedicoIdUseCase(ConsultaGateway consultaGateway) {
        this.consultaGateway = consultaGateway;
    }

    public ConsultaPage executar(int page, int size, Long medicoId) {
        return consultaGateway.getConsultaByMedicoId(page, size, medicoId);
    }
}
