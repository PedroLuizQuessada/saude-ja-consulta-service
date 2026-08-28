package com.example.saudejaconsultaservice.dtos;

import dtos.abstrato.Page;

import java.util.List;

public class ConsultaDtoPage extends Page<ConsultaDto> {
    public ConsultaDtoPage(int page, int size, List<ConsultaDto> content) {
        super(page, size, content);
    }
}
