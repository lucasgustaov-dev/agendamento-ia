package Agendamento.java.spring.agendamento;

import Agendamento.java.spring.dto.AgendamentoRequest;
import Agendamento.java.spring.dto.AgendamentoResponse;
import Agendamento.java.spring.entity.Agendamento;
import Agendamento.java.spring.entity.StatusAgendamento;
import Agendamento.java.spring.shared.exception.BusinessException;
import Agendamento.java.spring.mapper.AgendamentoMapper;
import Agendamento.java.spring.repository.AgendamentoRepository;
import Agendamento.java.spring.service.AgendamentoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository repository;

    @Mock
    private AgendamentoMapper mapper;

    @InjectMocks
    private AgendamentoService service;

    @Test
    void deveCriarAgendamentoQuandoNaoHaConflito() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        LocalDateTime fim = inicio.plusHours(1);
        AgendamentoRequest request = new AgendamentoRequest(1L, "João", "11999998888", inicio, fim);

        when(repository.findConflitos(1L, inicio, fim)).thenReturn(List.of());
        Agendamento entity = Agendamento.builder().id(1L).status(StatusAgendamento.AGUARDANDO_CONFIRMACAO).build();
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(new AgendamentoResponse(1L, 1L, "João", inicio, fim, StatusAgendamento.AGUARDANDO_CONFIRMACAO));

        AgendamentoResponse response = service.criar(request);

        assertNotNull(response);
        assertEquals(StatusAgendamento.AGUARDANDO_CONFIRMACAO, response.status());
        verify(repository, times(1)).save(entity);
    }

    @Test
    void deveLancarExcecaoQuandoHaConflito() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        LocalDateTime fim = inicio.plusHours(1);
        AgendamentoRequest request = new AgendamentoRequest(1L, "João", "11999998888", inicio, fim);

        when(repository.findConflitos(1L, inicio, fim)).thenReturn(List.of(new Agendamento()));

        BusinessException ex = assertThrows(BusinessException.class, () -> service.criar(request));
        assertEquals("Horário indisponível para este profissional", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void deveConfirmarAgendamentoAguardandoConfirmacao() {
        Agendamento agendamento = Agendamento.builder()
                .id(1L).status(StatusAgendamento.AGUARDANDO_CONFIRMACAO).build();
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(agendamento));
        when(mapper.toResponse(agendamento)).thenReturn(
                new AgendamentoResponse(1L, 1L, "João", null, null, StatusAgendamento.CONFIRMADO));

        AgendamentoResponse response = service.confirmar(1L);

        assertEquals(StatusAgendamento.CONFIRMADO, response.status());
        assertEquals(StatusAgendamento.CONFIRMADO, agendamento.getStatus());
    }

    @Test
    void naoDeveConfirmarAgendamentoJaCancelado() {
        Agendamento agendamento = Agendamento.builder()
                .id(1L).status(StatusAgendamento.CANCELADO).build();
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(agendamento));

        BusinessException ex = assertThrows(BusinessException.class, () -> service.confirmar(1L));
        assertTrue(ex.getMessage().contains("aguardando confirmação"));
    }
}