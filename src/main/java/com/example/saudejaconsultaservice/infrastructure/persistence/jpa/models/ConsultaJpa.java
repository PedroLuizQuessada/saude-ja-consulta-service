package com.example.saudejaconsultaservice.infrastructure.persistence.jpa.models;

import com.example.saudejaconsultaservice.infrastructure.exceptions.BadJpaArgumentException;
import enums.StatusConsultaEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Profile;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "consultas")
@Getter
@NoArgsConstructor
@Profile("jpa")
public class ConsultaJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long paciente;

    @Column
    private Long medico;

    @Column(nullable = false)
    private LocalDateTime data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusConsultaEnum status;

    @Column
    private String comentarios;

    @Column(nullable = false)
    private Boolean domiciliar;

    public ConsultaJpa(Long id, Long paciente, Long medico, LocalDateTime data, StatusConsultaEnum status, String comentarios, Boolean domiciliar) {
        String message = "";

        try {
            validarData(data);
        }
        catch (RuntimeException e) {
            message = message + " " + e.getMessage();
        }
        try {
            validarStatus(status);
        }
        catch (RuntimeException e) {
            message = message + " " + e.getMessage();
        }
        try {
            validarComentarios(comentarios);
        }
        catch (RuntimeException e) {
            message = message + " " + e.getMessage();
        }
        try {
            validarDomiciliar(domiciliar);
        }
        catch (RuntimeException e) {
            message = message + " " + e.getMessage();
        }

        if (!message.isEmpty())
            throw new BadJpaArgumentException(message);

        this.id = id;
        this.paciente = paciente;
        this.medico = medico;
        this.data = data;
        this.status = status;
        this.comentarios = comentarios;
        this.domiciliar = domiciliar;
    }

    private void validarData(LocalDateTime data) {
        if (Objects.isNull(data))
            throw new BadJpaArgumentException("A consulta deve possuir uma data para ser armazenada no banco de dados.");
    }

    private void validarStatus(StatusConsultaEnum status) {
        if (Objects.isNull(status))
            throw new BadJpaArgumentException("A consulta deve possuir um status para ser armazenada no banco de dados.");
    }

    private void validarComentarios(String comentarios) {
        if (!Objects.isNull(comentarios) && comentarios.length() > 255)
            throw new BadJpaArgumentException("Os comentários da consulta devem possuir até 255 caracteres para ser armazenada no banco de dados.");
    }

    private void validarDomiciliar(Boolean domiciliar) {
        if (Objects.isNull(domiciliar))
            throw new BadJpaArgumentException("A consulta deve possuir um indicativo se é domiciliar para ser armazenada no banco de dados.");
    }
}
