package Agendamento.java.spring.automacao.dto;

public record RespostaAutomacao(
        String telefone,
        String mensagem,
        String classificacao
) {}