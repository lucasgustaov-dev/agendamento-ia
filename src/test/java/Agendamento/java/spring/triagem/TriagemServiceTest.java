package Agendamento.java.spring.triagem;

import Agendamento.java.spring.shared.exception.BusinessException;
import Agendamento.java.spring.triagem.dto.ClassificacaoIA;
import Agendamento.java.spring.triagem.dto.TriagemRequest;
import Agendamento.java.spring.triagem.dto.TriagemResponse;
import Agendamento.java.spring.triagem.entity.ClassificacaoTriagem;
import Agendamento.java.spring.triagem.entity.Triagem;
import Agendamento.java.spring.triagem.integration.IAClient;
import Agendamento.java.spring.triagem.repository.TriagemRepository;
import Agendamento.java.spring.triagem.service.TriagemService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TriagemServiceTest {

    @Mock
    private TriagemRepository repository;

    @Mock
    private IAClient iaClient;

    @InjectMocks
    private TriagemService service;

    @Test
    void deveClassificarComoSugeridoPelaIA() {
        TriagemRequest request = new TriagemRequest("Maria", "11988887777", "Dor no peito");
        when(iaClient.classificar("Dor no peito"))
                .thenReturn(new ClassificacaoIA("URGENTE", "Cardiologia"));
        when(repository.save(any(Triagem.class))).thenAnswer(inv -> {
            Triagem t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });

        TriagemResponse response = service.criar(request);

        assertEquals(ClassificacaoTriagem.URGENTE, response.classificacao());
        assertEquals("Cardiologia", response.especialidadeSugerida());
    }

    @Test
    void deveLancarExcecaoSeIAretornarClassificacaoInvalida() {
        TriagemRequest request = new TriagemRequest("Maria", "11988887777", "Sintoma");
        when(iaClient.classificar("Sintoma"))
                .thenReturn(new ClassificacaoIA("INEXISTENTE", "X"));

        BusinessException ex = assertThrows(BusinessException.class, () -> service.criar(request));
        assertTrue(ex.getMessage().contains("inválida"));
    }

    @Test
    void deveLancarExcecaoSeUrgenteSemEspecialidade() {
        TriagemRequest request = new TriagemRequest("Maria", "11988887777", "Dor no peito");
        when(iaClient.classificar("Dor no peito"))
                .thenReturn(new ClassificacaoIA("URGENTE", null));

        BusinessException ex = assertThrows(BusinessException.class, () -> service.criar(request));
        assertTrue(ex.getMessage().contains("especialidade"));
    }
}