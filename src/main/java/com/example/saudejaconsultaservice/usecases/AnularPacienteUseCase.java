package com.example.saudejaconsultaservice.usecases;

import com.example.saudejaconsultaservice.entidades.Consulta;
import com.example.saudejaconsultaservice.entidades.ConsultaPage;
import com.example.saudejaconsultaservice.gateways.ConsultaGateway;

import java.util.Objects;

public class AnularPacienteUseCase {
    private final ConsultaGateway consultaGateway;

    public AnularPacienteUseCase(ConsultaGateway consultaGateway) {
        this.consultaGateway = consultaGateway;
    }

    public void executar(Long pacienteId) {
        int page = 0;
        int size = 200;
        int resultados = size;
        while (Objects.equals(resultados, size)) {
            ConsultaPage consultaPage = consultaGateway.getConsultaByPacienteId(page, size, pacienteId);

            for (Consulta consulta : consultaPage.getContent()) {
                if (Objects.isNull(consulta.getMedico()))
                    consultaGateway.deleteConsultaById(consulta.getId());
                else
                    consultaGateway.anularPacienteById(consulta.getId());
            }

            resultados = consultaPage.getContent().size();
        }
    }
}
