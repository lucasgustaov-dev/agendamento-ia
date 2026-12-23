package Agendamento.java.spring.triagem.integration;

import Agendamento.java.spring.triagem.dto.ClassificacaoIA;

public interface IAClient {
    ClassificacaoIA classificar(String sintomas);
}