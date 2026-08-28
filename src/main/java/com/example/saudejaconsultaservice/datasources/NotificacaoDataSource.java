package com.example.saudejaconsultaservice.datasources;

import dtos.requests.EnviarNotificacaoRequest;

public interface NotificacaoDataSource {
    void enviarNotificacao(EnviarNotificacaoRequest enviarNotificacaoRequest);
}
