package com.example.saudejaconsultaservice.usecases;

import com.example.saudejaconsultaservice.entidades.Consulta;
import com.example.saudejaconsultaservice.entidades.ConsultaPage;
import com.example.saudejaconsultaservice.gateways.ConsultaGateway;

import java.util.Objects;

public class AnularMedicoUseCase {
    private final ConsultaGateway consultaGateway;

    public AnularMedicoUseCase(ConsultaGateway consultaGateway) {
        this.consultaGateway = consultaGateway;
    }

    public void executar(Long medicoId) {
        int page = 0;
        int size = 200;
        int resultados = size;
        while (Objects.equals(resultados, size)) {
            ConsultaPage consultaPage = consultaGateway.getConsultaByMedicoId(page, size, medicoId);

            for (Consulta consulta : consultaPage.getContent()) {
                if (Objects.isNull(consulta.getPaciente()))
                    consultaGateway.deleteConsultaById(consulta.getId());
                else
                    consultaGateway.anularMedicoById(consulta.getId());
            }

            resultados = consultaPage.getContent().size();
        }
    }
}
