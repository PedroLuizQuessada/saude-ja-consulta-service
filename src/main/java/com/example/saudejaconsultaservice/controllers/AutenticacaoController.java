package com.example.saudejaconsultaservice.controllers;

import com.example.saudejaconsultaservice.datasources.AutenticacaoDataSource;
import com.example.saudejaconsultaservice.gateways.AutenticacaoGateway;
import com.example.saudejaconsultaservice.usecases.GerarTokenServicoUseCase;

public class AutenticacaoController {

    private final AutenticacaoDataSource autenticacaoDataSource;

    public AutenticacaoController(AutenticacaoDataSource autenticacaoDataSource) {
        this.autenticacaoDataSource = autenticacaoDataSource;
    }

    public String gerarTokenServico(String audiencia) {
        AutenticacaoGateway autenticacaoGateway = new AutenticacaoGateway(autenticacaoDataSource);
        GerarTokenServicoUseCase useCase = new GerarTokenServicoUseCase(autenticacaoGateway);

        return useCase.executar(audiencia);
    }
}
