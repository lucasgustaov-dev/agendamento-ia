package Agendamento.java.spring.triagem.dto;

import Agendamento.java.spring.triagem.entity.ClassificacaoTriagem;

public record TriagemResponse(
        Long id,
        String pacienteNome,
        String sintomas,
        ClassificacaoTriagem classificacao,
        String especialidadeSugerida
) {}