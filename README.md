# Desafio: Cancelamento de Evento com Arquitetura Hexagonal & Clean Architecture

Implementação completa da plataforma de ingressos em **Arquitetura Hexagonal e Clean Architecture**, estendida com a feature de **cancelamento de evento** e **cascata assíncrona de cancelamento de ingressos** via eventos de domínio (Outbox + Fila).

## Pré-requisitos

- Java 17+
- Gradle 8+ (ou `./gradlew`)

## Como subir o projeto

```bash
./gradlew :infrastructure:bootRun
```

## Como rodar a suíte de testes

```bash
./gradlew test
```

## Onde acontece a cascata de cancelamento

Quando um parceiro solicita o cancelamento de um evento (`POST /events/{id}/cancel` ou mutation GraphQL `cancelEvent`), o `CancelEventUseCase` carrega o agregado `Event` e invoca `event.cancel()`. O agregado valida a invariante de não cancelar duas vezes, altera o status para `CANCELLED` e registra o evento de domínio **`EventCancelled`** (`event.cancelled`). O agregado `Event` não manipula `Ticket` diretamente. Ao persistir via `EventDatabaseRepository`, o evento `EventCancelled` é gravado na tabela **outbox**; o `OutboxRelay` publica o JSON na fila através do `QueueGateway` e o **`ConsumerQueueGateway`** roteia mensagens do tipo `event.cancelled` para o caso de uso **`CancelEventTicketsUseCase`**, que busca os ingressos do evento e executa `ticket.cancel()` de forma idempotente.
