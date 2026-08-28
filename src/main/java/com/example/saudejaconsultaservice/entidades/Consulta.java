package com.example.saudejaconsultaservice.entidades;

import com.example.saudejaconsultaservice.exceptions.BadArgumentException;
import enums.StatusConsultaEnum;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public class Consulta {
    private final Long id;
    @Setter
    private Long paciente;
    @Setter
    private Long medico;
    private LocalDateTime data;
    private StatusConsultaEnum status;
    @Setter
    private String comentarios;
    private final Boolean domiciliar;

    public Consulta(Long id, Long paciente, Long medico, LocalDateTime data, StatusConsultaEnum status, String comentarios, Boolean domiciliar) {
        String mensagemErro = "";

        try {
            validarData(data);
        }
        catch (RuntimeException e) {
            mensagemErro = mensagemErro + " " + e.getMessage();
        }

        try {
            validarStatus(status);
        }
        catch (RuntimeException e) {
            mensagemErro = mensagemErro + " " + e.getMessage();
        }

        try {
            validarDomiciliar(domiciliar);
        }
        catch (RuntimeException e) {
            mensagemErro = mensagemErro + " " + e.getMessage();
        }

        if (!mensagemErro.isEmpty())
            throw new BadArgumentException(mensagemErro);

        this.id = id;
        this.paciente = paciente;
        this.medico = medico;
        this.data = data;
        this.status = status;
        this.comentarios = comentarios;
        this.domiciliar = domiciliar;
    }

    public void setData(LocalDateTime data) {
        validarData(data);
        this.data = data;
    }

    public void setStatus(StatusConsultaEnum status) {
        validarStatus(status);
        this.status = status;
    }

    private void validarData(LocalDateTime data) {
        if (Objects.isNull(data))
            throw new BadArgumentException("A consulta deve possuir uma data.");
    }

    private void validarStatus(StatusConsultaEnum status) {
        if (Objects.isNull(status))
            throw new BadArgumentException("A consulta deve possuir um status.");
    }

    private void validarDomiciliar(Boolean domiciliar) {
        if (Objects.isNull(domiciliar))
            throw new BadArgumentException("A consulta deve possuir um indicativo se é domiciliar.");
    }
}
