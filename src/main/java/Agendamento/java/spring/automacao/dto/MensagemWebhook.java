package Agendamento.java.spring.automacao.dto;

public record MensagemWebhook(
        String pacienteNome,
        String pacienteTelefone,
        String sintomas
) {}