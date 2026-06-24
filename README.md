# Digital Bank

## Como rodar o projeto
**Pré-requisitos:** Java 17

```bash
./mvnw spring-boot:run
```

Após iniciar, acesse:
- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console`
    - JDBC URL: `jdbc:h2:mem:digitalbank`
    - Usuário: `sa`
    - Senha: *(vazio)*

## Decisões de arquitetura
### Estrutura de pastas
Eu escolhi usar uma estrutura de pacotes por funcionalidade (feature-based) em vez de por camada técnica (layer-based). Embora o projeto hoje seja pequeno, essa abordagem permite melhor o crescimento do sistema, cada funcionalidade é um contexto isolado que pode evoluir independentemente ou até ser extraído para um microsserviço no futuro.

### Banco de Dados
Para o banco de dados, foi utilizado H2 em memória para simplificar a execução do projeto, sem necessidade de Docker ou configuração adicional. Em produção, o sistema pode ser apontado para um banco PostgreSQL alterando apenas as configurações de datasource no `application.yml`.

### Concorrência e Deadlock
Eu escolhi usar bloqueio otimista, porque o bloqueio pessimista cria gargalos em alta concorrência pois segura o registro bloqueado durante toda a transação. Otimista detecta conflitos apenas no commit, permitindo que mais transações corram em paralelo.

Para evitar deadlocks em transferências concorrentes, as contas são sempre carregadas em ordem crescente de ID. Se duas transferências tentarem modificar as mesmas contas simultaneamente em ordens opostas, elas ficariam esperando uma pela outra indefinidamente. Ao garantir que a conta com menor ID é sempre carregada primeiro, ambas as transferências seguem a mesma ordem de acesso, tornando o deadlock impossível.

### Notificação
As notificações são enviadas de forma assíncrona com `@Async`, para que o cliente receba a resposta da transferência imediatamente sem aguardar o envio da notificação. Inicialmente eu tinha utilizado uma chamada direta ao NotificationService, porém isso não garantia que o commit havia sido realizado no momento da chamada. Então eu mudei para a utilização de `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`, que garante que a notificação só é enviada após o commit ser confirmado pelo banco. Em caso de falha na notificação, a transferência não é afetada.

### DTOs
Eu optei pelo uso de DTOs porque entidades expostas diretamente na API vazam detalhes internos como version, e qualquer mudança na entidade quebra o contrato da API. Os DTOs foram implementados como Java records, que geram automaticamente construtor, getters, equals, hashCode e toString sem necessidade de boilerplate.

### SAGA
Em uma arquitetura de microsserviços onde cada serviço possui seu próprio banco de dados, o padrão SAGA seria necessário para garantir consistência distribuída entre os serviços. Para este projeto, por se tratar de um único serviço com um único banco de dados, o @Transactional do Spring já garante atomicidade entre todas as operações.