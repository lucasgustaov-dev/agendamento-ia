package Agendamento.java.spring.triagem.dto;

import jakarta.validation.constraints.NotBlank;

public record TriagemRequest(
        @NotBlank String pacienteNome,
        @NotBlank String pacienteTelefone,
        @NotBlank String sintomas
) {}