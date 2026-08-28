package com.example.saudejaconsultaservice.controllers;

import com.example.saudejaconsultaservice.datasources.ConsultaDataSource;
import com.example.saudejaconsultaservice.datasources.NotificacaoDataSource;
import com.example.saudejaconsultaservice.datasources.UsuarioDataSource;
import com.example.saudejaconsultaservice.entidades.Consulta;
import com.example.saudejaconsultaservice.entidades.ConsultaPage;
import com.example.saudejaconsultaservice.gateways.ConsultaGateway;
import com.example.saudejaconsultaservice.gateways.NotificacaoGateway;
import com.example.saudejaconsultaservice.gateways.UsuarioGateway;
import com.example.saudejaconsultaservice.mappers.ConsultaMapper;
import com.example.saudejaconsultaservice.usecases.*;
import dtos.requests.AgendarConsultaRequest;
import dtos.requests.CriarConsultaRequest;
import dtos.requests.RealizarConsultaRequest;
import dtos.responses.ConsultaPageResponse;
import dtos.responses.ConsultaResponse;

public class ConsultaController {
    private final ConsultaDataSource consultaDataSource;
    private final UsuarioDataSource usuarioDataSource;
    private final NotificacaoDataSource notificacaoDataSource;

    public ConsultaController(ConsultaDataSource consultaDataSource, UsuarioDataSource usuarioDataSource, NotificacaoDataSource notificacaoDataSource) {
        this.consultaDataSource = consultaDataSource;
        this.usuarioDataSource = usuarioDataSource;
        this.notificacaoDataSource = notificacaoDataSource;
    }

    public ConsultaResponse criarConsulta(Long pacienteId, CriarConsultaRequest criarConsultaRequest) {
        ConsultaGateway consultaGateway = new ConsultaGateway(consultaDataSource);
        UsuarioGateway usuarioGateway = new UsuarioGateway(usuarioDataSource);
        NotificacaoGateway notificacaoGateway = new NotificacaoGateway(notificacaoDataSource);
        CriarConsultaUseCase useCase = new CriarConsultaUseCase(consultaGateway, usuarioGateway, notificacaoGateway);

        Consulta consulta = useCase.executar(pacienteId, criarConsultaRequest);

        return ConsultaMapper.toResponse(consulta);
    }

    public ConsultaResponse agendarConsulta(Long consultaId, AgendarConsultaRequest agendarConsultaRequest) {
        ConsultaGateway consultaGateway = new ConsultaGateway(consultaDataSource);
        UsuarioGateway usuarioGateway = new UsuarioGateway(usuarioDataSource);
        NotificacaoGateway notificacaoGateway = new NotificacaoGateway(notificacaoDataSource);
        AgendarConsultaUseCase useCase = new AgendarConsultaUseCase(consultaGateway, usuarioGateway, notificacaoGateway);

        Consulta consulta = useCase.executar(consultaId, agendarConsultaRequest);

        return ConsultaMapper.toResponse(consulta);
    }

    public ConsultaResponse realizarConsulta(Long consultaId, RealizarConsultaRequest realizarConsultaRequest) {
        ConsultaGateway consultaGateway = new ConsultaGateway(consultaDataSource);
        RealizarConsultaUseCase useCase = new RealizarConsultaUseCase(consultaGateway);

        Consulta consulta = useCase.executar(consultaId, realizarConsultaRequest);

        return ConsultaMapper.toResponse(consulta);
    }

    public ConsultaResponse cancelarConsulta(Long consultaId) {
        ConsultaGateway consultaGateway = new ConsultaGateway(consultaDataSource);
        UsuarioGateway usuarioGateway = new UsuarioGateway(usuarioDataSource);
        NotificacaoGateway notificacaoGateway = new NotificacaoGateway(notificacaoDataSource);
        CancelarConsultaUseCase useCase = new CancelarConsultaUseCase(consultaGateway, usuarioGateway, notificacaoGateway);

        Consulta consulta = useCase.executar(consultaId);

        return ConsultaMapper.toResponse(consulta);
    }

    public void apagarConsulta(Long consultaId) {
        ConsultaGateway consultaGateway = new ConsultaGateway(consultaDataSource);
        ApagarConsultaUseCase useCase = new ApagarConsultaUseCase(consultaGateway);

        useCase.executar(consultaId);
    }

    public void anularPaciente(Long pacienteId) {
        ConsultaGateway consultaGateway = new ConsultaGateway(consultaDataSource);
        AnularPacienteUseCase useCase = new AnularPacienteUseCase(consultaGateway);

        useCase.executar(pacienteId);
    }

    public void anularMedico(Long medicoId) {
        ConsultaGateway consultaGateway = new ConsultaGateway(consultaDataSource);
        AnularMedicoUseCase useCase = new AnularMedicoUseCase(consultaGateway);

        useCase.executar(medicoId);
    }

    public ConsultaPageResponse getConsultaByPacienteId(int page, int size, Long pacienteId) {
        ConsultaGateway consultaGateway = new ConsultaGateway(consultaDataSource);
        GetConsultaByPacienteIdUseCase useCase = new GetConsultaByPacienteIdUseCase(consultaGateway);

        ConsultaPage consultaPage = useCase.executar(page, size, pacienteId);

        return new ConsultaPageResponse(consultaPage.getPage(), consultaPage.getSize(), consultaPage.getContent().stream().map(ConsultaMapper::toResponse).toList());
    }

    public ConsultaPageResponse getConsultaByMedicoId(int page, int size, Long medicoId) {
        ConsultaGateway consultaGateway = new ConsultaGateway(consultaDataSource);
        GetConsultaByMedicoIdUseCase useCase = new GetConsultaByMedicoIdUseCase(consultaGateway);

        ConsultaPage consultaPage = useCase.executar(page, size, medicoId);

        return new ConsultaPageResponse(consultaPage.getPage(), consultaPage.getSize(), consultaPage.getContent().stream().map(ConsultaMapper::toResponse).toList());
    }
}
