package Agendamento.java.spring.triagem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "triagens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Triagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String pacienteNome;

    private String pacienteTelefone;

    @Column(length = 2000)
    private String sintomas;

    @Enumerated(EnumType.STRING)
    private ClassificacaoTriagem classificacao;

    private String especialidadeSugerida;

    private LocalDateTime criadoEm;
}