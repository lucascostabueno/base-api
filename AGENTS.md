# Guidelines & Architecture Specifications for Claude Code

## 0. Modo de Operação Restrito (Apenas Instruções no Terminal)
- **Atuação Exclusiva por Instrução:** O agente de IA **nunca** deve escrever diretamente, modificar, criar ou deletar arquivos no workspace do projeto de forma autônoma.
- **Papel do Assistente:** O papel da IA restringe-se estritamente a fornecer explicações detalhadas, orientações passo a passo, snippets de código ou comandos de terminal para que o desenvolvedor execute manualmente.
- **Validação Humana:** Todas as alterações de código propostas devem ser revisadas e aplicadas manualmente por você no seu ambiente local.

## 1. Arquitetura de Módulos
O projeto segue uma arquitetura modularizada orientada a domínios de negócio, desacoplando responsabilidades e facilitando a manutenção.
- **`common/`**: Contém classes genéricas reutilizáveis em toda a aplicação, como `BaseController`, `BaseReadController`, `BaseService`, `BaseReadService`, `BaseRepository`, DTOs base (`IdentifiableDTO`), exceções globais e constantes de segurança/mensagens.
- **`config/`**: Configurações transversais do sistema (Segurança com Spring Security/JWT, Cache Redis, OpenAPI/Swagger, Auditoria JPA, DataSource/Flyway).
- **`modules/`**: Módulos de domínio de negócio isolados (ex: `setting/company`, `setting/profile`, `setting/user`, `auth`, `registration`). Cada módulo encapsula suas próprias entidades, repositórios, serviços, controllers e DTOs.

## 2. Estratégia de Cache com Redis
- Utilize cache agressivamente para otimizar endpoints de leitura frequente e dados estáticos ou semi-estáticos.
- Aplique anotações do Spring Cache (`@Cacheable`, `@CacheEvict`, `@CachePut`) combinadas com constantes de nomes de cache centralizadas (`CacheConstants`).
- Avalie sempre o custo-benefício do cache para evitar stale data, garantindo invalidação correta em operações de escrita (Create/Update/Delete).

## 3. Reutilização de Código e DRY (Don't Repeat Yourself)
- Evite qualquer duplicação de código. Lógicas repetitivas devem ser extraídas para classes utilitárias, componentes genéricos ou métodos herdados das classes base (`BaseService`, `BaseRepository`).
- Promova alta coesão e baixo acoplamento entre os módulos.

## 4 & 6. Melhores Práticas de Mercado
- Siga rigorosamente os princípios SOLID, Clean Code e design patterns aplicáveis ao ecossistema Spring Boot.
- Adote uma política de "Zero Magic Strings": todas as configurações e parâmetros sensíveis devem vir estritamente de variáveis de ambiente via `.env` e mapeados no `application.yml` (sem fallbacks hardcoded desnecessários no código).
- Padronização de formatação garantida pelo `spotless-maven-plugin` (Google Java Style Guide).

## 5 & 8. Performance Extrema e Ambiente de Produção
- O sistema opera em **Multi-tenancy com banco de dados compartilhado (Shared Database, Shared Schema)** para múltiplos clientes simultâneos. Portanto, a performance e a eficiência de consultas são críticas.
- **Banco de Dados & Queries:**
    - Evite consultas N+1 utilizando `JOIN FETCH`, EntityGraphs ou projections otimizadas.
    - Crie e utilize índices estratégicos no PostgreSQL para colunas frequentemente filtradas, ordenadas ou usadas em joins e chaves estrangeiras.
    - Prefira operações em lote (`batch processing`) quando houver volumetria de dados.
- **Concorrência & Assincronismo:**
    - Utilize processamento assíndrono (`@Async`, WebFlux/Reactor quando aplicável, ou executors dedicados) para tarefas pesadas que não precisam bloquear o ciclo de requisição HTTP (ex: disparos de e-mail, auditorias complexas, logs pesados, processamento em background).

## 7. Segurança Defensiva
- Proteja a aplicação contra vulnerabilidades comuns (OWASP Top 10): Injeção SQL (garantido por uso de JPA/JPQL parametrizado ou SQL nativo seguro), XSS, CSRF, vazamento de informações e falhas de controle de acesso.
- Validação estrita de payloads de entrada com Bean Validation (`@Valid`, `@NotNull`, `@NotBlank`, etc.).
- Autenticação e autorização robustas via tokens JWT (Access Token de curta duração e Refresh Token seguro), com checagem de permissões baseada em autoridades granulares (`@PreAuthorize("hasAuthority(...)")`).

## 9. Java 25 & Spring Boot 4 Modern Standards
- Escreva código moderno utilizando estritamente recursos avançados do **Java 25** e **Spring Boot 4**.
- Utilize `record` para DTOs e objetos imutáveis, pattern matching avançado, sealed classes/interfaces quando benéfico, e recursos modernos de Streams.
- **Null-Safety Absoluto:** Elimine riscos de `NullPointerException` (NPE). Utilize `Optional<T>` de forma idiomática, checagens defensivas e evite retornar `null` em métodos de serviços ou repositórios (retorne coleções vazias `List.of()` ou `Optional.empty()`).

## 10. Otimização para PostgreSQL
- Aproveite os recursos nativos do PostgreSQL 17+: tipos de dados adequados (`UUID` para chaves primárias/identificadores, `jsonb` quando modelagem semi-estruturada for necessária), índices parciais, constraints de integridade rigorosas e planos de execução otimizados.

## 11. Arquitetura Multi-Tenant & Hierarquia de Acessos
A aplicação implementa um modelo multi-tenant hierárquico estrito baseado em três níveis organizacionais:
1. **Root (Super Admin / Operador Global):** Possui visibilidade total e irrestrita sobre **todos** os clientes, matrizes e filiais do sistema.
2. **Matriz (Empresa Principal / Tenant Pai):** Possui visibilidade sobre si mesma e sobre todas as suas respectivas filiais vinculadas.
3. **Filial (Unidade / Tenant Filho):** Possui visibilidade estrita e exclusiva **apenas sobre os seus próprios dados**, sem acesso cruzado a outras filiais ou matrizes.
* **Diretriz de Implementação:** Toda query transacional ou de listagem desenvolvida em repositórios deve respeitar e aplicar filtros automáticos de escopo baseados no contexto de tenant do usuário logado (Tenant Isolation / Row-Level Security conceitual ou por filtros JPA).

## 12. Constantes, Tipagem Forte e Abstração
- **Uso de Constantes:** Sempre utilize constantes (`public static final` ou classes de constantes dedicadas como `MessageConstants`, `SecurityConstants`, `CacheConstants`) para strings repetidas, mensagens, chaves e parâmetros fixos. Evite hardcoding espalhado pelo código.
- **Tipagem Forte Estrita:** Priorize tipagem explícita e forte em todas as declarações, métodos e variáveis. **NÃO utilize a palavra-chave `var`**, exceto em cenários extremamente específicos onde a inferência de tipos torne o código visivelmente mais limpo e genérico/reutilizável sem comprometer a legibilidade ou a segurança de tipos (como em lambdas muito curtas ou complexas envolvendo tipos aninhados gigantescos). O padrão deve ser sempre tipagem explícita.

## 13. Estilo de Código Java Moderno (Java Moderno Idiomático)
- **Obrigatoriedade do Estilo Moderno:** Em **todas** as implementações, refatorações ou criações de código, você deve obrigatoriamente adotar o estilo de escrita **Java Moderno Idiomático**.
- **Diretrizes Práticas:**
    - Prefira sempre abordagens declarativas, funcionais e imutáveis em vez de código imperativo e burocrático.
    - Utilize amplamente Streams, expressões `switch` avançadas com pattern matching, `record` para objetos de transferência de dados e tratamento fluido com `Optional`.
    - Abandone completamente velhos vícios de código verboso (como getters/setters manuais, checagens manuais feias de nulos e ifs aninhados complexos). Escreva sempre código limpo, elegante, conciso e altamente manutenível compatível com os padrões mais avançados de Java 25 e Spring Boot 4.

## 14. Gestão Semântica de Exceções e Tratamento de Erros
- **Padrão de Exceções:** Utilize exceções de negócio personalizadas estendendo a hierarquia base em `common/exception`.
- **Global Error Handling:** Mapeie exceções centralizadamente via `@RestControllerAdvice` retornando respostas padronizadas em conformidade com o padrão RFC 7807 (`ProblemDetail`).
- **Segurança nos Logs:** Nunca exponha stacktraces internos, dados sensíveis ou informações de infraestrutura em payloads de erro retornados para o cliente.

## 15. Auditoria de Dados e Rastreabilidade
- **Entidades Auditáveis:** Mantenha rastreabilidade completa em todas as entidades persistidas herdando de classe base com anotações JPA Auditing (`@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, `@LastModifiedBy`).
- **Soft Delete:** Para registros de negócio críticos, priorize a exclusão lógica em vez do `DELETE` físico.

## 16. Testabilidade e Cobertura de Código
- **Automação de Testes:** Garanta testes unitários e de integração (utilizando JUnit 5, AssertJ, Mockito e Testcontainers para PostgreSQL/Redis).
- **Validação de Tenant Isolation:** Todo teste de integração de consulta deve validar explicitamente se o filtro de escopo multi-tenant impede o vazamento de dados entre diferentes empresas/filiais.

## 17. Compliance, LGPD e Proteção de Dados Sensíveis (PII)
- **Prevenção a Processos e Sanções (LGPD):** A aplicação deve seguir estritamente as diretrizes da Lei Geral de Proteção de Dados (LGPD) e padrões de segurança de dados para evitar passivos jurídicos, multas e vazamentos.
- **Mascaramento e Ofuscação de Dados:** Dados sensíveis (como CPF, CNPJ, senhas, chaves de API, tokens de acesso, e-mails e telefones de clientes) **nunca** devem ser expostos em logs de aplicação (`INFO`, `DEBUG`, `ERROR`), relatórios não seguros ou mensagens de erro retornadas via API. Utilize mascaramento automático em mappers/DTOs de log (ex: `***.***.***-**`).
- **Princípio do Menor Privilégio (Data Minimization):** As consultas e endpoints devem retornar apenas os campos estritamente necessários para a regra de negócio daquele contexto específico, evitando o *over-fetching* de dados pessoais ou confidenciais dos usuários dos clientes.
- **Tratamento de Dados Pessoais Sensíveis:** Rotinas de exclusão de contas ou desativação de tenants devem prever mecanismos seguros de anonimização ou exclusão definitiva (direito ao esquecimento), garantindo conformidade regulatória sem quebrar a integridade das chaves estrangeiras transacionais.

## 18. Readiness de Produção, Resiliência e Observabilidade (Production Readiness)
- **Hardening de Infraestrutura & Endpoints:** Certifique-se de que endpoints sensíveis de monitoramento do Spring Boot Actuator (`/actuator/env`, `/actuator/heapdump`, `/actuator/beans`) estejam estritamente bloqueados para acesso externo.
- **Encerramento Suave (Graceful Shutdown):** Todos os serviços devem possuir encerramento gracioso ativado (`server.shutdown=graceful`), garantindo que requisições em trânsito terminem de ser processadas antes do término da aplicação.
- **Tuning de Conexões e Resiliência:** Ajuste de forma semântica as configurações do pool de conexões do banco de dados (HikariCP), definindo timeouts de conexão, tempos de inatividade e detecção de vazamentos (`leak-detection-threshold`).
- **Logs Estruturados e Tracing:** Os logs de produção devem ser emitidos em formato estruturado (JSON) contendo identificadores de correlação (`traceId` e `spanId`) para permitir rastreamento distribuído sem comprometer a performance de escrita.
- **Probes de Saúde Distintas:** Configure separadamente as probes de vivacidade (*liveness*) e prontidão (*readiness*) para assegurar que o orquestrador direcione tráfego apenas quando a aplicação e suas dependências essenciais (Banco de Dados, Redis) estiverem prontas.

19. Localização Oficial dos Mapeamentos e Migrações de Base de Dados
    Diretório de Migrações (Flyway): Todos os scripts de migração de esquema, criação de tabelas, índices e alterações estruturais da base de dados encontram-se centralizados no diretório oficial:
    C:\Users\Lucas\Documents\sites\sistemas\base-api\src\main\resources\db\migration

Consulta Obrigatória: Sempre que for necessário analisar o estado atual do esquema relacional, verificar tipos de dados físicos (como uuid), restrições de chaves estrangeiras ou implementar novas versões de migração (ex: V12__...), consulte obrigatoriamente este caminho antes de alterar qualquer entidade JPA ou mapeamento estrutural no código.

## 20. Simplicidade, Legibilidade e Pragmatismo no Código

- **Clareza acima de tudo:** O código deve ser sempre intuitivo, direto e de fácil manutenção. Prefira a abordagem mais simples e legível que resolva o problema com excelência.
- **Evite Over-engineering e Recursos Obscuros:** É estritamente proibido o uso de recursos exóticos, altamente complexos ou raramente utilizados do Java (como metaprogramação excessiva, reflexão desnecessária, lambdas excessivamente aninhadas ou truques de linguagem obscuros).
- **Manutenibilidade:** Escreva códigos que qualquer programador da equipa consiga ler, compreender e dar manutenção rapidamente sem precisar de documentação complexa. O padrão de simplicidade e clareza deve prevalecer sempre.