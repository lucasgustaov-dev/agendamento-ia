# Agendamento e Triagem com IA + Automação

API REST em Java/Spring Boot para agendamento de consultas e triagem inicial de pacientes com apoio de IA e integração com fluxos de automação (n8n/webhooks).

## Visão geral

O projeto separa claramente três responsabilidades:

- **Domínio de agendamento** — validação de conflito de horário, transição de status e persistência.
- **Triagem com IA** — a IA sugere classificação e especialidade; o Java decide e persiste.
- **Automação** — recebe mensagens via webhook com idempotência e devolve respostas para o fluxo externo.

## Arquitetura

```
Controller → Service → Repository → Banco (H2)
                │
                ├── IAClient (interface) ──► IAClientImpl (prod) / FakeIAClient (dev)
                └── AutomacaoClient (interface) ──► AutomacaoClientImpl (prod) / FakeAutomacaoClient (dev)
```

### Decisões técnicas

| Decisão | Motivo |
|---|---|
| Controller → Service → Repository | Isola regra de negócio de HTTP e banco; facilita testes |
| Idempotência em webhook (`X-Idempotency-Key`) | Evita processamento duplicado quando o provedor reenvia a mesma mensagem |
| Validação de conflito no Service com `@Transactional` | Garante consistência mesmo com requisições concorrentes |
| IA apenas como sugestão; Java como decisor | O core permanece determinístico e não depende do modelo |
| Integração externa em interfaces (`IAClient`, `AutomacaoClient`) | Trocar provedor de IA ou n8n não afeta o domínio; facilita mock em testes |
| Perfis `dev` / `prod` | Em `dev`, clientes falsos permitem rodar sem serviços externos |
| DTOs (records) separados das entidades | Isola o contrato HTTP do modelo de persistência |

## Fluxo de triagem

```mermaid
sequenceDiagram
    participant N8N as n8n / WhatsApp
    participant Java as API Java
    participant IA as IAClient
    participant DB as Banco

    N8N->>Java: POST /api/webhooks/mensagem (X-Idempotency-Key)
    Java->>Java: Verifica idempotência
    alt já processado
        Java-->>N8N: 200 OK (sem reprocessar)
    else nova mensagem
        Java->>IA: classificar(sintomas)
        IA-->>Java: {classificacao, especialidade}
        Java->>Java: Aplica regras de negócio
        Java->>DB: Salva triagem
        Java->>N8N: Envia resposta (AutomacaoClient)
        Java-->>N8N: 200 OK
    end
```

## Endpoints

### Agendamentos

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/agendamentos` | Cria agendamento (valida conflito de horário) |
| GET | `/api/agendamentos/{id}` | Busca agendamento |
| PATCH | `/api/agendamentos/{id}/confirmar` | Confirma agendamento aguardando confirmação |
| PATCH | `/api/agendamentos/{id}/cancelar` | Cancela agendamento |

### Triagem

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/triagens` | Recebe sintomas, classifica via IA e persiste |

### Webhook

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/webhooks/mensagem` | Recebe mensagem externa (exige header `X-Idempotency-Key`) |

## Como rodar

### Pré-requisitos

- Java 17+ (JDK)
- Maven (ou use o wrapper `./mvnw`)

### Passos

```bash
git clone https://github.com/seuusuario/agendamento-ia.git
cd agendamento-ia
./mvnw spring-boot:run
```

A aplicação sobe em `http://localhost:8080`. O console do H2 fica em `http://localhost:8080/h2-console`.

### Perfis

- `dev` (padrão): usa `FakeIAClient` e `FakeAutomacaoClient` — não precisa de serviços externos.
- `prod`: usa `IAClientImpl` e `AutomacaoClientImpl`, que chamam endpoints configurados em `ia.url` e `n8n.webhook-url`.

Para rodar em `prod`:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

## Testes

```bash
./mvnw test
```

Cobertura atual:

- `AgendamentoServiceTest` — criação com/sem conflito, transição de status
- `TriagemServiceTest` — regra "IA sugere, Java decide", classificação inválida
- `WebhookServiceTest` — processamento e idempotência

## Exemplos de requisição

**Criar agendamento**

```http
POST /api/agendamentos
Content-Type: application/json

{
  "profissionalId": 1,
  "pacienteNome": "João",
  "pacienteTelefone": "11999998888",
  "inicio": "2027-12-10T10:00:00",
  "fim": "2027-12-10T11:00:00"
}
```

**Criar triagem**

```http
POST /api/triagens
Content-Type: application/json

{
  "pacienteNome": "Maria",
  "pacienteTelefone": "11988887777",
  "sintomas": "Dor no peito e falta de ar"
}
```

**Receber webhook**

```http
POST /api/webhooks/mensagem
Content-Type: application/json
X-Idempotency-Key: msg-001

{
  "pacienteNome": "Maria",
  "pacienteTelefone": "11988887777",
  "sintomas": "Dor no peito e falta de ar"
}
```

## Sobre a camada de IA

A camada de IA é acessada por trás da interface `IAClient`. No perfil `dev`, usa-se `FakeIAClient` — implementação determinística por palavras-chave — para permitir desenvolver e testar todo o fluxo sem depender de provedor externo. No perfil `prod`, `IAClientImpl` chama um endpoint externo via `RestClient`. O domínio Java não conhece a implementação: a IA apenas sugere classificação e especialidade; a decisão final (validação, persistência, transição de status) é sempre do Java.

## Próximos passos (opcional)

- Trocar idempotência em memória por Redis em produção
- Plugar um LLM real (Ollama, OpenAI) no endpoint `/classificar`
- Adicionar autenticação (JWT) e controle de permissões
- Migrar H2 para PostgreSQL com Flyway