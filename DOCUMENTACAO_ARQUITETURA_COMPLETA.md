# Documentação Completa da Arquitetura do Projeto

## 1. Identificação do projeto

- **Nome do projeto:** Portal Acadêmico com Redis, replicação e failover via Sentinel
- **Objetivo acadêmico:** demonstrar um sistema distribuído para gestão acadêmica usando múltiplos portais Spring Boot e Redis como base compartilhada de dados e sessões
- **Disciplina:** Sistemas Distribuídos
- **Linguagem principal:** Java 21
- **Build:** Maven multi-módulo
- **Frontend:** JSF 4 + PrimeFaces 14 via JoinFaces
- **Backend:** Spring Boot 3.4.1
- **Persistência:** Redis 7.4
- **Infraestrutura local:** Docker Compose

---

## 2. Visão geral do sistema

O projeto implementa uma plataforma acadêmica composta por quatro aplicações web independentes:

1. **Portal de Acesso**
2. **Portal Administrativo**
3. **Portal do Professor**
4. **Portal do Aluno**

Essas quatro aplicações compartilham a mesma base de regras de negócio e o mesmo armazenamento Redis por meio do módulo `portal-commons`.

O sistema foi desenhado para mostrar:

- separação por portais e responsabilidades
- uso de Redis como base principal do sistema
- autenticação compartilhada entre portais
- armazenamento de dados acadêmicos em estrutura chave-valor
- publicação de eventos em tempo real com Pub/Sub
- alta disponibilidade com Redis Sentinel
- failover automático quando o nó principal cai

---

## 3. Classificação arquitetural

### 3.1 O projeto é microserviço?

**Não no sentido clássico de microserviços puros.**

A arquitetura do projeto é melhor descrita como:

- **sistema distribuído com múltiplos portais independentes**
- **multiaplicação Spring Boot**
- **base compartilhada de código e dados**
- **arquitetura modular com frontends separados por perfil**

### 3.2 Por que não é microserviço puro?

Porque os portais:

- compartilham o módulo `portal-commons`
- usam o mesmo modelo de domínio
- usam o mesmo Redis como base central
- não possuem banco isolado por serviço
- não usam API Gateway
- não usam service discovery
- não foram modelados como bounded contexts totalmente independentes

### 3.3 Como pode ser descrito na documentação

Uma forma correta de apresentar é:

> O projeto adota uma arquitetura distribuída baseada em múltiplos portais Spring Boot independentes, com módulo compartilhado de domínio e serviços, persistência centralizada em Redis e alta disponibilidade garantida por Redis Sentinel.

---

## 4. Tecnologias utilizadas

## 4.1 Backend

- Java 21
- Spring Boot 3.4.1
- Spring Web
- Spring Data Redis
- Lettuce
- Lombok

## 4.2 Frontend

- JSF 4.0.9
- PrimeFaces 14
- JoinFaces 5.4.0

## 4.3 Persistência e mensageria

- Redis 7.4
- Redis Hash
- Redis Set
- Redis String/Value
- Redis Pub/Sub
- Redis Sentinel

## 4.4 Infraestrutura e apoio

- Docker Compose
- Redis Commander
- RedisInsight
- Portainer

---

## 5. Estrutura física do projeto

```text
portal-redis/
├── pom.xml
├── docker-compose.yml
├── subir-portal.sh
├── demo-failover.sh
├── testar-cluster.sh
├── sentinel/
│   ├── sentinel-1.conf
│   ├── sentinel-2.conf
│   └── sentinel-3.conf
├── portal-commons/
├── portal-acesso/
├── portal-administrativo/
├── portal-professor/
└── portal-aluno/
```

---

## 6. Explicação do `pom.xml` da raiz

O arquivo `pom.xml` da raiz é o **POM pai** do projeto.

Ele não gera aplicação executável. Sua função é organizar o build e centralizar versões.

### 6.1 Papel do POM raiz

- define `groupId`, `artifactId` e `version` do projeto
- usa `packaging` do tipo `pom`
- lista todos os módulos filhos em `<modules>`
- centraliza versões no bloco `<properties>`
- centraliza dependências compartilhadas no `<dependencyManagement>`
- centraliza plugins Maven no `<pluginManagement>`

### 6.2 Módulos registrados no POM raiz

- `portal-commons`
- `portal-acesso`
- `portal-administrativo`
- `portal-professor`
- `portal-aluno`

### 6.3 Propriedades centralizadas

O POM raiz centraliza, entre outras, estas versões:

- `java.version = 21`
- `spring-boot.version = 3.4.1`
- `joinfaces.version = 5.4.0`
- `jakarta.faces.version = 4.0.9`
- `lombok.version = 1.18.34`

### 6.4 Por que isso é importante?

Porque evita repetição de versão em cada módulo e garante consistência de build.

### 6.5 O POM raiz é executável?

Não.

Por isso o `spring-boot:run` precisa ser executado no POM de cada módulo web, ou via script `subir-portal.sh`.

---

## 7. Explicação dos POMs dos módulos

## 7.1 `portal-commons`

- tipo: `jar`
- não possui `@SpringBootApplication`
- não é executável
- contém:
  - modelos
  - repositórios Redis
  - serviços
  - configurações Redis
  - controle compartilhado de sessão/autorização

Dependências principais:

- `spring-boot-starter`
- `spring-boot-starter-data-redis`
- `spring-web`
- `jakarta.servlet-api`
- `jakarta.faces`
- `jackson-databind`
- `jackson-datatype-jsr310`
- `lombok`

## 7.2 `portal-acesso`

- tipo: `jar`
- depende de `portal-commons`
- é executável
- contém a aplicação de autenticação

Dependências principais:

- `portal-commons`
- `spring-boot-starter-web`
- `primefaces-spring-boot-starter`
- `lombok`

## 7.3 `portal-administrativo`

- tipo: `jar`
- depende de `portal-commons`
- é executável
- contém cadastros acadêmicos e de acesso

## 7.4 `portal-professor`

- tipo: `jar`
- depende de `portal-commons`
- é executável
- contém diário, lançamento de A1 e A2, e endpoints REST de apoio

## 7.5 `portal-aluno`

- tipo: `jar`
- depende de `portal-commons`
- é executável
- contém consulta de boletim e visão das disciplinas do aluno

---

## 8. Aplicações Spring Boot e portas

Cada portal possui sua própria classe principal com:

- `@SpringBootApplication(scanBasePackages = {"br.com.unigoas.portal"})`

Isso faz o Spring escanear também o `portal-commons`.

### Portas dos portais

- `portal-professor`: `8080`
- `portal-aluno`: `8081`
- `portal-administrativo`: `8082`
- `portal-acesso`: `8083`

### URLs principais

- `http://localhost:8083/acesso.xhtml`
- `http://localhost:8082/administrativo.xhtml`
- `http://localhost:8080/professor.xhtml`
- `http://localhost:8081/aluno.xhtml`

---

## 9. Arquitetura lógica por módulos

## 9.1 `portal-commons`

É o núcleo do projeto.

### Responsabilidades

- configuração do Redis
- configuração do Pub/Sub
- modelos do domínio
- serviços de negócio
- repositórios Redis
- autenticação compartilhada por token
- gestão de sessões entre portais
- criação automática do administrador inicial

## 9.2 `portal-acesso`

### Responsabilidade

- autenticar o usuário pelo login e senha
- descobrir o perfil do usuário
- criar token de sessão compartilhado no Redis
- redirecionar para o portal correto

## 9.3 `portal-administrativo`

### Responsabilidade

- cadastrar turmas
- cadastrar matérias
- cadastrar professores
- cadastrar alunos
- vincular usuários a alunos ou professores
- cadastrar alocações de professor em turma/matéria/dia

## 9.4 `portal-professor`

### Responsabilidade

- carregar apenas as turmas do professor autenticado
- abrir o diário da turma
- listar os alunos da turma
- lançar A1, A2 ou ambas
- publicar evento de nota lançada

## 9.5 `portal-aluno`

### Responsabilidade

- carregar o aluno autenticado
- buscar suas turmas
- carregar as alocações das turmas
- cruzar alocações com notas lançadas
- montar o boletim e a média geral

---

## 10. Modelos de domínio

Os principais modelos ficam em `portal-commons/src/main/java/br/com/unigoas/portal/commons/model`.

### `Usuario`

Campos principais:

- `id`
- `login`
- `senha`
- `perfil`
- `entidadeId`
- `ativo`

### `Aluno`

Campos principais:

- `id`
- `nome`
- `matricula`
- `email`
- `usuarioId`
- `turmaIds`
- `turmaNomes`
- `turmaId`
- `turmaNome`

Observação:

- o modelo suporta **múltiplas turmas por aluno**
- `turmaId` e `turmaNome` continuam existindo por compatibilidade legada

### `Professor`

Campos principais:

- `id`
- `nome`
- `email`
- `areaAtuacao`
- `usuarioId`

### `Turma`

Campos principais:

- `id`
- `nome`
- `curso`
- `periodo`

### `Materia`

Campos principais:

- `id`
- `nome`
- `codigo`
- `descricao`
- `cargaHoraria`

### `AlocacaoTurma`

Representa o vínculo acadêmico entre:

- turma
- matéria
- professor
- dia da semana

Campos principais:

- `id`
- `turmaId`
- `turmaNome`
- `materiaId`
- `materiaNome`
- `professorId`
- `professorNome`
- `diaSemana`

### `Nota`

Representa o lançamento acadêmico do aluno em uma determinada alocação.

Campos principais:

- `alunoId`
- `alunoNome`
- `turmaId`
- `turmaNome`
- `alocacaoId`
- `materiaId`
- `materiaNome`
- `professorId`
- `professorNome`
- `a1`
- `a2`
- `mediaFinal`
- `dataLancamento`

### `SessaoPortal`

Representa a sessão compartilhada entre portais.

Campos principais:

- `token`
- `usuarioId`
- `login`
- `perfil`
- `entidadeId`
- `criadaEm`

---

## 11. Repositórios Redis e estrutura das chaves

O projeto não usa banco relacional nem JPA. O acesso a dados é feito por repositórios que usam `RedisTemplate<String, Object>`.

## 11.1 Chaves principais do sistema

### Usuários

- `usuario:{id}`
- `usuario:login:{login}`

Uso:

- o hash `usuario:{id}` guarda os dados do usuário
- o valor `usuario:login:{login}` funciona como índice secundário para autenticação rápida

### Alunos

- `aluno:{id}`

### Professores

- `professor:{id}`

### Turmas

- `turma:{id}`

### Matérias

- `materia:{id}`

### Alocações

- `alocacao:{id}`

### Notas

- `nota:{alunoId}:{alocacaoId}`
- `boletim:{alunoId}`
- `alocacao-notas:{alocacaoId}`

Uso:

- a nota principal é salva em hash
- `boletim:{alunoId}` guarda em `Set` todas as chaves de nota do aluno
- `alocacao-notas:{alocacaoId}` guarda em `Set` todas as notas da alocação

### Sessões

- `sessao:portal:{token}`

Uso:

- guarda a sessão autenticada com TTL

### Canal Pub/Sub

- `canal:notas-publicadas`

---

## 12. Como o Redis é configurado no projeto

A configuração principal está em `RedisConfig.java`.

## 12.1 Ambiente `dev`

No profile `dev`, o sistema usa Redis standalone:

- host configurável por `spring.data.redis.host`
- porta configurável por `spring.data.redis.port`

### Exemplo em `application-dev.properties`

```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

## 12.2 Ambiente `prod`

No profile `prod`, o sistema usa Sentinel:

```properties
spring.data.redis.sentinel.master=redis-master
spring.data.redis.sentinel.nodes=localhost:26379,localhost:26380,localhost:26381
portal.redis.mapear-enderecos-docker=true
```

### Como isso funciona

1. a aplicação consulta os Sentinels
2. o Sentinel informa quem é o master atual
3. o cliente Lettuce usa essa informação para conectar ao nó correto
4. se houver failover, a aplicação pode passar a apontar para o novo master

## 12.3 Mapeamento de IPs Docker para localhost

Esse projeto tem um detalhe importante:

- os portais rodam fora do Docker
- os nós Redis rodam dentro do Docker
- o Sentinel devolve IPs internos da rede Docker, como `172.20.0.10`, `172.20.0.11`, `172.20.0.12`

Para resolver isso, `RedisConfig` possui um mapeamento:

- `172.20.0.10 -> localhost:6379`
- `172.20.0.11 -> localhost:6380`
- `172.20.0.12 -> localhost:6381`

Isso é ativado por:

```properties
portal.redis.mapear-enderecos-docker=true
```

## 12.4 Estratégia de leitura

O cliente Lettuce foi configurado com:

```text
ReadFrom.MASTER_PREFERRED
```

Isso significa:

- o sistema prefere ler do master
- isso reduz inconsistências logo após escrita
- em caso de indisponibilidade, a estratégia continua compatível com o ambiente Sentinel

## 12.5 Serialização

O `RedisTemplate` usa:

- `StringRedisSerializer` para chaves
- `GenericJackson2JsonRedisSerializer` para valores e hashes
- `JavaTimeModule` para suportar tipos de data/hora

---

## 13. Como o Pub/Sub funciona

A configuração está em `RedisPubSubConfig.java`.

### Componentes principais

- canal: `canal:notas-publicadas`
- `ChannelTopic`
- `MessageListenerAdapter`
- `RedisMessageListenerContainer`
- listener: `NotaPublicadaListener`
- publisher: `NotificacaoService`

### Fluxo

1. o professor lança uma nota
2. `NotaService.lancar()` salva a nota
3. `NotificacaoService.publicarNotaLancada()` serializa a nota em JSON
4. `redisTemplate.convertAndSend(...)` publica no canal
5. os listeners conectados recebem a mensagem

Esse mecanismo serve para demonstrar mensageria em tempo real usando o próprio Redis.

---

## 14. Como a autenticação funciona

A autenticação não está distribuída em cada portal separadamente. Ela é centralizada pelo `portal-acesso`.

## 14.1 Fluxo completo de login

### Passo 1

O usuário acessa:

- `http://localhost:8083/acesso.xhtml`

### Passo 2

A tela usa `AutenticacaoBean`.

Esse bean:

- recebe `login` e `senha`
- chama `UsuarioService.autenticar(login, senha)`
- valida existência, senha e status do usuário

### Passo 3

Se a autenticação for bem-sucedida:

- `SessaoPortalService.criarSessao(usuario)` gera um token UUID
- a sessão é salva no Redis em `sessao:portal:{token}` com TTL

### Passo 4

O usuário é redirecionado de acordo com o perfil:

- `ADMIN -> administrativo.xhtml`
- `PROFESSOR -> professor.xhtml`
- `ALUNO -> aluno.xhtml`

### Passo 5

O token vai como parâmetro na URL.

### Passo 6

Nos portais finais, `ControleAcessoBean`:

- lê o token recebido
- consulta a sessão no Redis
- recupera o usuário
- valida o perfil
- renova o TTL da sessão
- mantém o usuário disponível em sessão local do portal

### Passo 7

No logout:

- a sessão Redis é invalidada
- a sessão HTTP local é invalidada
- o navegador é redirecionado para o portal de acesso

---

## 15. Como o administrador inicial funciona

A classe `AdministradorInicialConfig` implementa `ApplicationRunner`.

Ao subir a aplicação:

1. verifica se a criação automática está habilitada
2. procura o login configurado
3. se não existir, cria um usuário administrativo padrão

Configurações usadas:

```properties
portal.admin-inicial.habilitado=true
portal.admin-inicial.login=admin
portal.admin-inicial.senha=admin123
```

Esse comportamento facilita a demonstração do sistema.

---

## 16. Fluxo completo do portal administrativo

O bean principal é `AdministrativoBean`.

Ele é responsável por:

- carregar listas de apoio
- cadastrar dados mestre
- cadastrar acessos
- criar alocações acadêmicas

## 16.1 Cadastro de turma

Fluxo:

1. usuário informa nome, curso e período
2. `TurmaService.cadastrar()` valida
3. `TurmaRepository.save()` grava no Redis em `turma:{id}`

## 16.2 Cadastro de matéria

Fluxo:

1. usuário informa nome, código, descrição e carga horária
2. `MateriaService.cadastrar()` valida
3. `MateriaRepository.save()` grava em `materia:{id}`

## 16.3 Cadastro de professor

Fluxo:

1. usuário informa nome, email e área de atuação
2. `ProfessorService.cadastrar()` gera UUID se necessário
3. `ProfessorRepository.save()` grava em `professor:{id}`

## 16.4 Cadastro de aluno

Fluxo:

1. usuário informa nome, matrícula, email e uma ou mais turmas
2. `AlunoService.cadastrar()` valida campos básicos
3. `AlunoService.preencherTurmas()` resolve nomes das turmas
4. `AlunoRepository.save()` grava em `aluno:{id}`

Observação importante:

- o aluno pode estar em múltiplas turmas
- isso já está refletido no modelo e nas regras de boletim

## 16.5 Cadastro de acesso

Fluxo:

1. usuário informa login, senha e perfil
2. se o perfil for `ALUNO` ou `PROFESSOR`, escolhe a entidade vinculada
3. `CadastroAcessoService.cadastrarUsuarioComVinculo()`:
   - valida a entidade vinculada
   - cria o usuário em `usuario:{id}`
   - cria o índice `usuario:login:{login}`
   - atualiza `usuarioId` no aluno ou professor

## 16.6 Cadastro de alocação acadêmica

Fluxo:

1. usuário escolhe turma, matéria, professor e dia da semana
2. `AlocacaoTurmaService.cadastrar()` valida os IDs
3. o service verifica choques:
   - professor com aula no mesmo dia
   - turma com aula no mesmo dia
4. grava em `alocacao:{id}`

---

## 17. Fluxo completo do portal do professor

O bean principal é `ProfessorBean`.

## 17.1 Carregamento inicial

Quando o portal abre:

1. `ControleAcessoBean` garante perfil `PROFESSOR`
2. `ProfessorBean` carrega o professor autenticado
3. `AlocacaoTurmaService.listarPorProfessor(professorId)` busca as alocações do docente
4. essas alocações alimentam os cards da tela

## 17.2 Abrir diário

Quando o professor clica em abrir diário:

1. a alocação atual é selecionada
2. `AlunoService.listarPorTurma(turmaId)` traz os alunos da turma
3. `NotaService.consultarPorAlocacao(alocacaoId)` traz notas já salvas
4. o bean cruza alunos e notas e monta a lista `LancamentoAluno`

## 17.3 Salvar A1, A2 ou ambas

O professor possui três fluxos:

- salvar apenas `A1`
- salvar apenas `A2`
- salvar `A1 + A2`

### Regra importante

`NotaService.lancar()`:

- recupera nota existente, se houver
- completa o que estiver faltando com base no registro anterior
- aceita lançamento parcial
- só calcula média final quando `A1` e `A2` existirem

### Validações feitas no serviço

- aluno deve existir
- alocação deve existir
- aluno deve pertencer à turma da alocação
- notas devem estar entre 0 e 10
- pelo menos uma entre `A1` ou `A2` deve estar presente no resultado final do lançamento

### Persistência final

Ao salvar:

1. a nota é gravada no hash `nota:{alunoId}:{alocacaoId}`
2. a chave entra no set `boletim:{alunoId}`
3. a chave entra no set `alocacao-notas:{alocacaoId}`
4. o evento é publicado em `canal:notas-publicadas`

---

## 18. Fluxo completo do portal do aluno

O bean principal é `AlunoBean`.

## 18.1 Carregamento do contexto

Quando o aluno acessa o portal:

1. `ControleAcessoBean` valida o perfil `ALUNO`
2. o bean obtém `entidadeId` do usuário logado
3. `AlunoService.buscarPorId()` recupera o aluno

## 18.2 Montagem do boletim

O fluxo do boletim é:

1. `NotaService.consultarBoletim(alunoId)` busca as notas do aluno
2. `AlunoService.obterTurmaIds(aluno)` traz todas as turmas do aluno
3. `AlocacaoTurmaService.listarPorTurma(turmaId)` traz as alocações de cada turma
4. o bean cruza alocações com as notas existentes
5. monta os cards `ResumoMateriaAluno`
6. calcula a média geral

### Resultado

O aluno consegue ver:

- disciplina
- turma
- dia da semana
- professor
- A1
- A2
- média final
- situação acadêmica

---

## 19. Endpoints REST disponíveis

Embora o foco principal seja JSF, o sistema também possui endpoints REST.

## 19.1 Portal Professor

### `AlunoRestController`

Base:

```text
/api/v1/alunos
```

Operações:

- `POST /api/v1/alunos`
- `GET /api/v1/alunos/{id}`
- `GET /api/v1/alunos`
- `PUT /api/v1/alunos/{id}`
- `DELETE /api/v1/alunos/{id}`

### `NotaRestController`

Base:

```text
/api/v1/notas
```

Operações:

- `POST /api/v1/notas`
- `GET /api/v1/notas/aluno/{alunoId}/alocacao/{alocacaoId}`
- `GET /api/v1/notas/aluno/{alunoId}`
- `GET /api/v1/notas/alocacao/{alocacaoId}`
- `PUT /api/v1/notas`
- `DELETE /api/v1/notas/aluno/{alunoId}/alocacao/{alocacaoId}`

## 19.2 Portal Aluno

### `BoletimRestController`

Base:

```text
/api/v1/boletim
```

Operações:

- `GET /api/v1/boletim/{alunoId}`
- `GET /api/v1/boletim/{alunoId}/alocacao/{alocacaoId}`

---

## 20. Infraestrutura Docker Compose

O arquivo `docker-compose.yml` sobe a infraestrutura Redis e ferramentas auxiliares.

## 20.1 Containers principais

### Redis de dados

- `redis-master` -> host `6379`
- `redis-replica-1` -> host `6380`
- `redis-replica-2` -> host `6381`

Todos usam:

```text
redis-server --appendonly yes
```

Isso habilita AOF e melhora a durabilidade.

### Sentinels

- `redis-sentinel-1` -> host `26379`
- `redis-sentinel-2` -> host `26380`
- `redis-sentinel-3` -> host `26381`

### Ferramentas visuais

- `redisinsight` -> `5540`
- `redis-commander` -> `8085`
- `portainer` -> `9000`

## 20.2 Rede Docker

Todos os containers usam a rede:

- `redis-network`
- sub-rede `172.20.0.0/16`

IPs fixos importantes:

- `redis-master` -> `172.20.0.10`
- `redis-replica-1` -> `172.20.0.11`
- `redis-replica-2` -> `172.20.0.12`
- `redis-sentinel-1` -> `172.20.0.20`
- `redis-sentinel-2` -> `172.20.0.21`
- `redis-sentinel-3` -> `172.20.0.22`

## 20.3 Replicação

As réplicas sobem inicialmente com:

```text
--replicaof 172.20.0.10 6379
```

Ou seja:

- replicam do master inicial
- ficam aptas a assumir caso o master caia

---

## 21. Configuração do Sentinel

As configurações aparecem tanto em `docker-compose.yml` quanto em `sentinel/sentinel-*.conf`.

Parâmetros principais:

```text
sentinel monitor redis-master 172.20.0.10 6379 2
sentinel down-after-milliseconds redis-master 10000
sentinel failover-timeout redis-master 60000
sentinel parallel-syncs redis-master 1
```

### Significado

- o Sentinel monitora o master chamado `redis-master`
- quorum `2` significa que pelo menos dois sentinels precisam concordar com a falha
- após 10 segundos sem resposta, o master pode ser considerado down
- o timeout do failover é de 60 segundos
- apenas uma réplica é resincronizada por vez

---

## 22. Fluxo de failover passo a passo

Quando o master cai, o comportamento esperado é:

1. os sentinels detectam ausência de resposta
2. ocorre `+sdown` no ponto de vista individual
3. com quorum suficiente, ocorre `+odown`
4. um sentinel assume liderança do failover
5. uma réplica é escolhida como novo master
6. essa réplica executa promoção
7. as demais passam a replicar do novo master
8. o Sentinel passa a responder o novo nó principal
9. os clientes, via Sentinel, passam a descobrir o novo master

### Importante sobre os dados

As réplicas já ficam replicando continuamente o master.

Então, quando uma delas é promovida:

- ela já possui os dados replicados até aquele momento
- o sistema continua disponível
- pode existir perda de pouquíssimos comandos muito recentes se ainda não tiverem sido replicados no instante exato da falha, porque a replicação é assíncrona

---

## 23. Perfis de configuração

Cada portal possui três arquivos de configuração:

- `application.properties`
- `application-dev.properties`
- `application-prod.properties`

## 23.1 `application.properties`

Define, em geral:

- porta do portal
- nome da aplicação
- configurações JSF
- timeout de sessão
- nome do cookie de sessão
- desligamento de devtools restart
- níveis de log

## 23.2 `application-dev.properties`

Usado para desenvolvimento local simples:

- Redis standalone em `localhost:6379`

## 23.3 `application-prod.properties`

Usado para demonstração com Sentinel:

- master lógico `redis-master`
- sentinels em `26379`, `26380`, `26381`
- mapeamento de endereços Docker ativado

---

## 24. Scripts do projeto

## 24.1 `subir-portal.sh`

Esse script facilita a subida de cada portal.

### O que ele faz

1. valida o nome do portal
2. verifica se a porta já está em uso
3. instala `portal-commons` no Maven local
4. sobe o módulo com perfil `prod`

### Portais suportados

- `acesso`
- `administrativo`
- `professor`
- `aluno`

### Exemplos

```bash
./subir-portal.sh acesso
./subir-portal.sh administrativo
./subir-portal.sh professor
./subir-portal.sh aluno
```

## 24.2 `testar-cluster.sh`

Serve para validar rapidamente:

- conectividade com master
- conectividade com réplicas
- conectividade com sentinels
- escrita e leitura replicada

## 24.3 `demo-failover.sh`

Serve para demonstração em apresentação.

### O que ele faz

1. pergunta ao Sentinel quem é o master atual
2. mapeia o IP do nó Redis para o container correto
3. derruba o container do master real
4. espera o failover
5. consulta novamente o Sentinel
6. testa escrita no novo master
7. sobe o container derrubado novamente

Esse script é importante porque o master real pode ser `redis-master` ou uma réplica promovida após failover anterior.

---

## 25. Como subir o projeto passo a passo

## 25.1 Subir a infraestrutura Redis

```bash
docker compose up -d
```

## 25.2 Subir os portais

Em terminais separados:

```bash
./subir-portal.sh acesso
./subir-portal.sh administrativo
./subir-portal.sh professor
./subir-portal.sh aluno
```

## 25.3 URLs para acesso

- acesso: `http://localhost:8083/acesso.xhtml`
- administrativo: `http://localhost:8082/administrativo.xhtml`
- professor: `http://localhost:8080/professor.xhtml`
- aluno: `http://localhost:8081/aluno.xhtml`
- Redis Commander: `http://localhost:8085`
- RedisInsight: `http://localhost:5540`
- Portainer: `http://localhost:9000`

---

## 26. Fluxo funcional completo do sistema

## 26.1 Fluxo macro

1. o administrador entra no sistema
2. cadastra turmas
3. cadastra matérias
4. cadastra professores
5. cadastra alunos
6. cadastra acessos para professor e aluno
7. cadastra alocações acadêmicas
8. professor entra e visualiza apenas suas turmas
9. professor lança A1 e A2
10. o Redis salva as notas e publica evento
11. o aluno entra e consulta o boletim consolidado

---

## 27. Padrões de implementação usados

## 27.1 Camadas

O projeto segue uma separação em camadas:

- apresentação: JSF e REST controllers
- serviço: regras de negócio
- repositório: acesso ao Redis
- configuração: beans e integração de infraestrutura
- modelo: classes do domínio

## 27.2 Injeção de dependência

Predomina:

- injeção por construtor com `@RequiredArgsConstructor`
- em alguns beans JSF ainda aparece `@Autowired`

## 27.3 Escopos

- `@RequestScope` no administrativo
- `@Scope("view")` com proxy para beans JSF de páginas de interação
- `@SessionScope` no bean compartilhado de controle de acesso

---

## 28. Observações técnicas importantes

## 28.1 O sistema usa Redis como banco principal

Ou seja, não há PostgreSQL nem MySQL no projeto.

## 28.2 O sistema salva senha em texto puro

Isso é aceitável para um projeto acadêmico de demonstração, mas em ambiente real o ideal seria:

- hash de senha com BCrypt ou Argon2

## 28.3 O sistema usa `keys(prefix*)`

Alguns repositórios usam `redisTemplate.keys(...)` para listar registros.

Isso é aceitável em um projeto pequeno de demonstração, mas em produção de grande volume seria melhor:

- índices dedicados
- SCAN
- modelagem orientada a consulta

## 28.4 Não há transações distribuídas

O projeto prioriza simplicidade e clareza didática.

## 28.5 O foco didático está em

- modularização
- Redis como base de dados e sessão
- Sentinel
- failover
- replicação
- mensageria

---

## 29. Conclusão arquitetural

O projeto demonstra com clareza uma solução distribuída para contexto acadêmico, composta por múltiplos portais Spring Boot independentes, integrados por um módulo compartilhado e por um cluster Redis com Sentinel.

Os principais pontos fortes da arquitetura são:

- separação por perfil de uso
- compartilhamento centralizado das regras de negócio
- autenticação unificada
- armazenamento rápido com Redis
- sessões centralizadas
- mensageria via Pub/Sub
- failover automático com Sentinel
- apoio visual com Redis Commander e RedisInsight

Do ponto de vista acadêmico, o sistema atende muito bem à demonstração de:

- comunicação entre aplicações
- persistência NoSQL
- replicação
- tolerância a falhas
- reconfiguração automática do nó principal

---

## 30. Resumo curto para colocar no início de um trabalho

> Este projeto implementa uma plataforma acadêmica distribuída composta por quatro portais independentes em Spring Boot: acesso, administrativo, professor e aluno. Todos compartilham regras de negócio centralizadas no módulo `portal-commons` e utilizam Redis como base principal para armazenamento de dados, sessões e eventos Pub/Sub. Em ambiente de demonstração, o Redis opera com 1 master, 2 réplicas e 3 sentinels via Docker Compose, permitindo replicação e failover automático. A solução não é um conjunto de microserviços puros, mas sim uma arquitetura modular distribuída com múltiplas aplicações web e alta disponibilidade da camada de dados.
