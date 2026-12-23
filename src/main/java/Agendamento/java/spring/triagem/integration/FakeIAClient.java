package Agendamento.java.spring.triagem.integration;

import Agendamento.java.spring.triagem.dto.ClassificacaoIA;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class FakeIAClient implements IAClient {

    @Override
    public ClassificacaoIA classificar(String sintomas) {
        String s = sintomas.toLowerCase();
        if (s.contains("dor no peito") || s.contains("falta de ar") || s.contains("hemorragia")){
            return new ClassificacaoIA("URGENTE", "Cardiologia");
        }
        return new ClassificacaoIA("ELETIVO", "Clínico Geral");
    }
}