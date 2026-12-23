package Agendamento.java.spring.mapper;

import Agendamento.java.spring.dto.AgendamentoRequest;
import Agendamento.java.spring.dto.AgendamentoResponse;
import Agendamento.java.spring.entity.Agendamento;
import Agendamento.java.spring.entity.StatusAgendamento;
import org.springframework.stereotype.Component;

@Component
public class AgendamentoMapper {

    public Agendamento toEntity(AgendamentoRequest req) {
        return Agendamento.builder()
                .profissionalId(req.profissionalId())
                .pacienteNome(req.pacienteNome())
                .pacienteTelefone(req.pacienteTelefone())
                .inicio(req.inicio())
                .fim(req.fim())
                .status(StatusAgendamento.AGUARDANDO_CONFIRMACAO)
                .build();
    }

    public AgendamentoResponse toResponse(Agendamento a) {
        return new AgendamentoResponse(
                a.getId(),
                a.getProfissionalId(),
                a.getPacienteNome(),
                a.getInicio(),
                a.getFim(),
                a.getStatus()
        );
    }
}