package com.example.saudejaconsultaservice.infrastructure.input.api.controllers.consulta;

import com.example.saudejaconsultaservice.controllers.ConsultaController;
import com.example.saudejaconsultaservice.datasources.ConsultaDataSource;
import com.example.saudejaconsultaservice.datasources.NotificacaoDataSource;
import com.example.saudejaconsultaservice.datasources.UsuarioDataSource;
import com.example.saudejaconsultaservice.infrastructure.exceptions.TipoTokenException;
import dtos.requests.AgendarConsultaRequest;
import dtos.requests.CriarConsultaRequest;
import dtos.requests.RealizarConsultaRequest;
import dtos.responses.ConsultaPageResponse;
import dtos.responses.ConsultaResponse;
import enums.TipoTokenEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@Slf4j
@RestController
@RequestMapping(path = "/api/v1/consultas")
@Tag(name = "Consultas API V1", description = "Versão 1 do controlador referente a consultas")
@Profile("api")
public class ConsultaControllerV1 {

    private final ConsultaController consultaController;

    public ConsultaControllerV1(ConsultaDataSource consultaDataSource, UsuarioDataSource usuarioDataSource, NotificacaoDataSource notificacaoDataSource) {
        this.consultaController = new ConsultaController(consultaDataSource, usuarioDataSource, notificacaoDataSource);
    }

    @Operation(summary = "Cria uma consulta",
            description = "Endpoint restrito a usuários PACIENTE",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "201",
                    description = "Consulta criada com sucesso",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ConsultaResponse.class))),
            @ApiResponse(responseCode = "400",
                    description = "Valores inválidos para os atributos da consulta a ser criada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401",
                    description = "Credenciais de acesso inválidas",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403",
                    description = "Usuário autenticado não é 'PACIENTE'",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
    })
    @PostMapping
    public ResponseEntity<ConsultaResponse> criarConsulta(@AuthenticationPrincipal Jwt jwt,
                                                        @RequestBody @Valid CriarConsultaRequest criarConsultaRequest) {
        log.info("Paciente {} criando uma consulta para {}", jwt.getSubject(), criarConsultaRequest.data());
        ConsultaResponse consultaResponse = consultaController.criarConsulta(Long.valueOf(jwt.getSubject()), criarConsultaRequest);
        log.info("Paciente {} criou uma consulta para {}", jwt.getSubject(), criarConsultaRequest.data());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(consultaResponse);
    }

    @Operation(summary = "Agenda uma consulta",
            description = "Endpoint restrito a usuários MEDICO ou ENFERMEIRO",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Consulta agendada com sucesso",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ConsultaResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Credenciais de acesso inválidas",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403",
                    description = "Usuário autenticado não é 'MEDICO' ou 'ENFERMEIRO'",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404",
                    description = "Consulta não encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
    })
    @PutMapping("/agendar/{consultaId}")
    public ResponseEntity<ConsultaResponse> agendarConsulta(@AuthenticationPrincipal Jwt jwt,
                                                             @PathVariable("consultaId") Long consultaId,
                                                             @RequestBody @Valid AgendarConsultaRequest agendarConsultaRequest) {
        log.info("Médico ou enfermeiro {} agendando a consulta {}", jwt.getSubject(), consultaId);
        ConsultaResponse consultaResponse = consultaController.agendarConsulta(consultaId, agendarConsultaRequest);
        log.info("Médico ou enfermeiro {} agendou a consulta {}", jwt.getSubject(), consultaId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(consultaResponse);
    }

    @Operation(summary = "Realiza uma consulta",
            description = "Endpoint restrito a usuários MEDICO",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Consulta realizada com sucesso",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ConsultaResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Credenciais de acesso inválidas",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403",
                    description = "Usuário autenticado não é 'MEDICO'",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404",
                    description = "Consulta não encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
    })
    @PutMapping("/realizar/{consultaId}")
    public ResponseEntity<ConsultaResponse> realizarConsulta(@AuthenticationPrincipal Jwt jwt,
                                                            @PathVariable("consultaId") Long consultaId,
                                                            @RequestBody @Valid RealizarConsultaRequest realizarConsultaRequest) {
        log.info("Médico {} realizando a consulta {}", jwt.getSubject(), consultaId);
        ConsultaResponse consultaResponse = consultaController.realizarConsulta(consultaId, realizarConsultaRequest);
        log.info("Médico {} realizou a consulta {}", jwt.getSubject(), consultaId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(consultaResponse);
    }

    @Operation(summary = "Cancela uma consulta",
            description = "Endpoint restrito a usuários MEDICO e ENFERMEIRO",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Consulta cancelada com sucesso",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ConsultaResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Credenciais de acesso inválidas",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403",
                    description = "Usuário autenticado não é 'MEDICO' ou 'ENFERMEIRO'",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404",
                    description = "Consulta não encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
    })
    @PutMapping("/cancelar/{consultaId}")
    public ResponseEntity<ConsultaResponse> cancelarConsulta(@AuthenticationPrincipal Jwt jwt,
                                                             @PathVariable("consultaId") Long consultaId) {
        log.info("Médico ou enfermeiro {} cancelando a consulta {}", jwt.getSubject(), consultaId);
        ConsultaResponse consultaResponse = consultaController.cancelarConsulta(consultaId);
        log.info("Médico ou enfermeiro {} cancelou a consulta {}", jwt.getSubject(), consultaId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(consultaResponse);
    }

    @Operation(summary = "Apaga consulta",
            description = "Endpoint restrito a usuários 'ADMIN'",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "204",
                    description = "Consulta apagada com sucesso"),
            @ApiResponse(responseCode = "401",
                    description = "Credenciais de acesso inválidas",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403",
                    description = "Usuário autenticado não é 'ADMIN'",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404",
                    description = "Consulta não encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
    })
    @DeleteMapping("/{consultaId}")
    public ResponseEntity<Void> apagarConsulta(@AuthenticationPrincipal Jwt jwt, @PathVariable("consultaId") Long consultaId) {
        log.info("Admin {} apagando consulta {}", jwt.getSubject(), consultaId);
        consultaController.apagarConsulta(consultaId);
        log.info("Admin {} apagou consulta {}", jwt.getSubject(), consultaId);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    @Operation(summary = "Anula o paciente",
            description = "Endpoint restrito a serviços",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "204",
                    description = "Consulta cancelada com sucesso"),
            @ApiResponse(responseCode = "401",
                    description = "Credenciais de acesso inválidas",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403",
                    description = "Token autenticado não é de serviço",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
    })
    @PutMapping("/anular/paciente/{pacienteId}")
    public ResponseEntity<Void> anularPaciente(@AuthenticationPrincipal Jwt jwt,
                                                             @PathVariable("pacienteId") Long pacienteId) {
        if (!Objects.equals(TipoTokenEnum.valueOf((String) jwt.getClaims().get("tipo_token")), TipoTokenEnum.SERVICO))
            throw new TipoTokenException();
        log.info("Serviço {} anulando o paciente {}", jwt.getSubject(), pacienteId);
        consultaController.anularPaciente(pacienteId);
        log.info("Serviço {} anulou o paciente {}", jwt.getSubject(), pacienteId);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    @Operation(summary = "Anula o médico",
            description = "Endpoint restrito a serviços",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "204",
                    description = "Consulta cancelada com sucesso"),
            @ApiResponse(responseCode = "401",
                    description = "Credenciais de acesso inválidas",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403",
                    description = "Token autenticado não é de serviço",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
    })
    @PutMapping("/anular/medico/{medicoId}")
    public ResponseEntity<Void> anularMedico(@AuthenticationPrincipal Jwt jwt,
                                               @PathVariable("medicoId") Long medicoId) {
        if (!Objects.equals(TipoTokenEnum.valueOf((String) jwt.getClaims().get("tipo_token")), TipoTokenEnum.SERVICO))
            throw new TipoTokenException();
        log.info("Serviço {} anulando o médico {}", jwt.getSubject(), medicoId);
        consultaController.anularMedico(medicoId);
        log.info("Serviço {} anulou o médico {}", jwt.getSubject(), medicoId);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    @Operation(summary = "Recupera consultas através do paciente",
            description = "Endpoint liberado a profissionais da saúde",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Consultas recuperados com sucesso",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ConsultaPageResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Credenciais de acesso inválidas",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403",
                    description = "Usuário autenticado não é profissional da saúde",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
    })
    @GetMapping("/pacientes/{pacienteId}")
    public ResponseEntity<ConsultaPageResponse> getConsultaByPacienteId(@AuthenticationPrincipal Jwt jwt,
                                                                @RequestParam int page,
                                                                @RequestParam int size,
                                                                @PathVariable("pacienteId") Long pacienteId) {
        log.info("Profissional da saúde {} recuperando consultas do paciente {}", jwt.getSubject(), pacienteId);
        ConsultaPageResponse consultaPageResponse = consultaController.getConsultaByPacienteId(page, size, pacienteId);
        log.info("Profissional da saúde {} recuperou consultas do paciente {}", jwt.getSubject(), pacienteId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(consultaPageResponse);
    }

    @Operation(summary = "Recupera consultas através do médico",
            description = "Endpoint liberado a profissionais da saúde",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Consultas recuperados com sucesso",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ConsultaPageResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "Credenciais de acesso inválidas",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403",
                    description = "Usuário autenticado não é profissional da saúde",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemDetail.class))),
    })
    @GetMapping("/medicos/{medicoId}")
    public ResponseEntity<ConsultaPageResponse> getConsultaByMedicoId(@AuthenticationPrincipal Jwt jwt,
                                                                        @RequestParam int page,
                                                                        @RequestParam int size,
                                                                        @PathVariable("medicoId") Long medicoId) {
        log.info("Profissional da saúde {} recuperando consultas do médico {}", jwt.getSubject(), medicoId);
        ConsultaPageResponse consultaPageResponse = consultaController.getConsultaByMedicoId(page, size, medicoId);
        log.info("Profissional da saúde {} recuperou consultas do médico {}", jwt.getSubject(), medicoId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(consultaPageResponse);
    }
}
