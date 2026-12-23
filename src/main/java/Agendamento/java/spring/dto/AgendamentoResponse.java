package Agendamento.java.spring.dto;

import Agendamento.java.spring.entity.StatusAgendamento;

import java.time.LocalDateTime;

public record AgendamentoResponse(
        Long id,
        Long profissionalId,
        String pacienteNome,
        LocalDateTime inicio,
        LocalDateTime fim,
        StatusAgendamento status
) {}