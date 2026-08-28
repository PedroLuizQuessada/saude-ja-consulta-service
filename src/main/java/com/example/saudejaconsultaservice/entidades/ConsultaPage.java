package com.example.saudejaconsultaservice.entidades;

import com.example.saudejaconsultaservice.exceptions.BadArgumentException;
import dtos.abstrato.Page;

import java.util.List;
import java.util.Objects;

public class ConsultaPage extends Page<Consulta> {
    public ConsultaPage(int page, int size, List<Consulta> content) {
        super(page, size, content);
        validarConsultaList(content);
    }

    private void validarConsultaList(List<Consulta> content) {
        content.forEach(consulta -> {
            if (Objects.isNull(consulta)) {
                throw new BadArgumentException("A consulta não pode ser nula.");
            }
        });
    }
}
