package com.example.saudejaconsultaservice.gateways;

import com.example.saudejaconsultaservice.datasources.AutenticacaoDataSource;

public class AutenticacaoGateway {

    private final AutenticacaoDataSource autenticacaoDataSource;

    public AutenticacaoGateway(AutenticacaoDataSource autenticacaoDataSource) {
        this.autenticacaoDataSource = autenticacaoDataSource;
    }

    public String gerarTokenServico(String audiencia) {
        return autenticacaoDataSource.gerarTokenServico(audiencia);
    }
}
