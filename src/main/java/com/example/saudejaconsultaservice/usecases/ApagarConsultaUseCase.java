package com.example.saudejaconsultaservice.usecases;

import com.example.saudejaconsultaservice.entidades.Consulta;
import com.example.saudejaconsultaservice.gateways.ConsultaGateway;

public class ApagarConsultaUseCase {
    private final ConsultaGateway consultaGateway;

    public ApagarConsultaUseCase(ConsultaGateway consultaGateway) {
        this.consultaGateway = consultaGateway;
    }

    public void executar(Long consultaId) {
        Consulta consulta = consultaGateway.getConsultaById(consultaId);
        consultaGateway.deleteConsultaById(consulta.getId());
    }
}
