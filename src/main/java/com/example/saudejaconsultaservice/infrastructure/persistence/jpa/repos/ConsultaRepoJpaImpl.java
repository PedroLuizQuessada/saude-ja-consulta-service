package com.example.saudejaconsultaservice.infrastructure.persistence.jpa.repos;

import com.example.saudejaconsultaservice.datasources.ConsultaDataSource;
import com.example.saudejaconsultaservice.dtos.ConsultaDto;
import com.example.saudejaconsultaservice.dtos.ConsultaDtoPage;
import com.example.saudejaconsultaservice.infrastructure.persistence.jpa.mappers.ConsultaJpaDtoMapper;
import com.example.saudejaconsultaservice.infrastructure.persistence.jpa.models.ConsultaJpa;
import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
@Profile("jpa")
public class ConsultaRepoJpaImpl implements ConsultaDataSource {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private ConsultaJpaDtoMapper consultaJpaDtoMapper;

    @Override
    @Transactional
    public ConsultaDto saveConsulta(ConsultaDto consultaDto) {
        ConsultaJpa consultaJpa = consultaJpaDtoMapper.toJpa(consultaDto);
        consultaJpa = entityManager.merge(consultaJpa);
        return consultaJpaDtoMapper.toDto(consultaJpa);
    }

    @Override
    public Optional<ConsultaDto> getConsultaById(Long id) {
        Query query = entityManager.createQuery("SELECT consulta FROM ConsultaJpa consulta WHERE consulta.id = :id");
        query.setParameter("id", id);
        try {
            ConsultaJpa consultaJpa = (ConsultaJpa) query.getSingleResult();
            return Optional.of(consultaJpaDtoMapper.toDto(consultaJpa));
        }
        catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public void deleteConsultaById(Long id) {
        Query query = entityManager.createQuery("DELETE FROM ConsultaJpa consultaJpa WHERE consultaJpa.id = :id");
        query.setParameter("id", id);
        query.executeUpdate();
    }

    @Override
    public ConsultaDtoPage getConsultaByPacienteId(int page, int size, Long pacienteId) {
        int offset = page * size;

        String jpql =
                "SELECT p FROM ConsultaJpa p " +
                        "WHERE p.paciente = :pacienteId " +
                        "ORDER BY p.id DESC";

        TypedQuery<ConsultaJpa> query = entityManager
                .createQuery(jpql, ConsultaJpa.class)
                .setParameter("pacienteId", pacienteId)
                .setFirstResult(offset)
                .setMaxResults(size);

        return new ConsultaDtoPage(
                page,
                size,
                query.getResultList()
                        .stream()
                        .map(consultaJpaDtoMapper::toDto)
                        .toList()
        );
    }

    @Override
    public ConsultaDtoPage getConsultaByMedicoId(int page, int size, Long medicoId) {
        int offset = page * size;

        String jpql =
                "SELECT p FROM ConsultaJpa p " +
                        "WHERE p.medico = :medicoId " +
                        "ORDER BY p.id DESC";

        TypedQuery<ConsultaJpa> query = entityManager
                .createQuery(jpql, ConsultaJpa.class)
                .setParameter("medicoId", medicoId)
                .setFirstResult(offset)
                .setMaxResults(size);

        return new ConsultaDtoPage(
                page,
                size,
                query.getResultList()
                        .stream()
                        .map(consultaJpaDtoMapper::toDto)
                        .toList()
        );
    }

    @Override
    public void anularPacienteById(Long id) {
        Query query = entityManager.createQuery("UPDATE ConsultaJpa consultaJpa SET consultaJpa.paciente = null WHERE consultaJpa.id = :id");
        query.setParameter("id", id);
        query.executeUpdate();
    }

    @Override
    public void anularMedicoById(Long id) {
        Query query = entityManager.createQuery("UPDATE ConsultaJpa consultaJpa SET consultaJpa.medico = null WHERE consultaJpa.id = :id");
        query.setParameter("id", id);
        query.executeUpdate();
    }

    @Override
    public Long countByMedicoAndDataInicioAndDataFim(Long medicoId, LocalDateTime inicio, LocalDateTime fim) {
        Query query = entityManager.createQuery("SELECT count(*) FROM ConsultaJpa consultaJpa " +
                "WHERE consultaJpa.medico = :medicoId " +
                "AND consultaJpa.data > :inicio AND consultaJpa.data > :fim");
        query.setParameter("medicoId", medicoId);
        query.setParameter("inicio", inicio);
        query.setParameter("fim", fim);
        return (Long) query.getSingleResult();
    }
}
