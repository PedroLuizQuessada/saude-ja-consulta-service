package com.example.saudejaconsultaservice.gateways;

import com.example.saudejaconsultaservice.datasources.ConsultaDataSource;
import com.example.saudejaconsultaservice.dtos.ConsultaDto;
import com.example.saudejaconsultaservice.dtos.ConsultaDtoPage;
import com.example.saudejaconsultaservice.entidades.Consulta;
import com.example.saudejaconsultaservice.entidades.ConsultaPage;
import com.example.saudejaconsultaservice.exceptions.NaoEncontradoException;
import com.example.saudejaconsultaservice.mappers.ConsultaMapper;

import java.time.LocalDateTime;
import java.util.Optional;

public class ConsultaGateway {
    private final ConsultaDataSource consultaDataSource;

    public ConsultaGateway(ConsultaDataSource consultaDataSource) {
        this.consultaDataSource = consultaDataSource;
    }

    public Consulta saveConsulta(ConsultaDto consultaDto) {
        ConsultaDto consultaDtoSalva =  consultaDataSource.saveConsulta(consultaDto);
        return ConsultaMapper.toEntidade(consultaDtoSalva);
    }

    public Consulta getConsultaById(Long consultaId) {
        Optional<ConsultaDto> optionalConsultaDto = consultaDataSource.getConsultaById(consultaId);
        if (optionalConsultaDto.isEmpty())
            throw new NaoEncontradoException(String.format("Consulta %d não encontrada.", consultaId));
        return ConsultaMapper.toEntidade(optionalConsultaDto.get());
    }

    public void deleteConsultaById(Long id) {
        consultaDataSource.deleteConsultaById(id);
    }

    public ConsultaPage getConsultaByPacienteId(int page, int size, Long pacienteId) {
        ConsultaDtoPage consultaDtoPage = consultaDataSource.getConsultaByPacienteId(page, size, pacienteId);
        return new ConsultaPage(consultaDtoPage.getPage(), consultaDtoPage.getSize(), consultaDtoPage.getContent().stream().map(ConsultaMapper::toEntidade).toList());
    }

    public ConsultaPage getConsultaByMedicoId(int page, int size, Long medicoId) {
        ConsultaDtoPage consultaDtoPage = consultaDataSource.getConsultaByMedicoId(page, size, medicoId);
        return new ConsultaPage(consultaDtoPage.getPage(), consultaDtoPage.getSize(), consultaDtoPage.getContent().stream().map(ConsultaMapper::toEntidade).toList());
    }

    public void anularPacienteById(Long consultaId) {
        consultaDataSource.anularPacienteById(consultaId);
    }

    public void anularMedicoById(Long consultaId) {
        consultaDataSource.anularMedicoById(consultaId);
    }

    public Long countByMedicoAndDataInicioAndDataFim(Long medicoId, LocalDateTime inicio, LocalDateTime fim) {
        return consultaDataSource.countByMedicoAndDataInicioAndDataFim(medicoId, inicio, fim);
    }
}
