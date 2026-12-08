# Sistema de Controle de Estoque - Atacamix.

# API REST em Java com Spring Boot, persistência em SQLite através do Hibernate (Unidade 2).

## 1. Identificação
* **Nome do projeto:** Sistema de Controle de Estoque - Atacamix.
* **Participantes:** Artur Barreto, Guilherme Luiz, Jose Lucas, Isadora Maria, Bruno Serpa, Jesiane Vitoria, Vitoria Gabriele.
* **Instituição:** Universidade Tiradentes (UNIT)
* **Turma:** GP0159MAT03B / TURMA ADS 3° PERIODO
* **Disciplina:** DESENVOLVIMENTO BACK-END / UI/UX DESIGN 
* **Avaliação:** Projeto de Avaliação da Unidade 2 (API REST, SQLite e Hibernate)

---
 
## 2. Descrição
 
* **O problema:** empresas têm dificuldade de acompanhar a entrada, a saída e o saldo atual dos seus produtos, o que gera inconsistências, perdas ou falta de mercadoria.
* **Quem utiliza:** administradores, gerentes de estoque e funcionários responsáveis pelo controle de inventário.
* **Objetivo:** oferecer uma API REST para cadastrar categorias e produtos e registrar todas as movimentações (entradas e saídas), garantindo por regras de negócio que o estoque nunca fique inconsistente. Os dados ficam gravados em um banco SQLite e continuam existindo depois que a aplicação é reiniciada.

---
 
## 3. Funcionalidades

* **Categorias:** cadastrar, listar, buscar por id e **remover** (remoção lógica, ver abaixo).
* **Produtos:** cadastrar (vinculado a uma categoria), listar, buscar por id, editar, **remover** (remoção lógica) e listar produtos com estoque baixo.
* **Movimentações (operação de fluxo):** registrar entrada, registrar saída e listar.
* **Remoção lógica (soft delete):** remover um produto ou categoria **não apaga a linha do banco**: o item recebe a data de remoção (`removido_em`), some das listas e continua no Histórico marcado como **REMOVIDO**. Por isso um produto que já teve movimentações pode ser removido sem quebrar o histórico. Categoria que ainda tem produtos ativos não pode ser removida (ver regras).
* **Criação das tabelas (`schema.sql`):** o dialeto SQLite do Hibernate 7 gera a coluna `id` sem tipo em `produtos` e `movimentacoes`; no SQLite o id só é gerado sozinho com `integer primary key`, então em um banco novo o produto salvo ficava com id `NULL` e não era encontrado depois. Por isso `src/main/resources/schema.sql` cria as tabelas (`create table if not exists`) antes do Hibernate, e o `ddl-auto=update` só completa colunas novas. Um `estoque.db` já existente não é alterado.
* **Histórico do sistema:** a aba *Histórico* mostra cadastro de categoria, cadastro de produto, entradas, saídas e remoções de produto/categoria, do mais recente para o mais antigo, com filtro por evento, busca por item e exportação em CSV.
* **Respostas coerentes:** `201` ao criar, `204` ao remover, `404` para id inexistente, `400` para dado inválido e `409` quando uma regra de negócio impede a operação. O corpo do erro é um JSON no formato `{"erro": "mensagem"}`.
* **Interface web de demonstração:** página `index.html` servida pela própria aplicação, com botões de remover (não faz parte dos requisitos, apenas facilita testar).

### Rotas da API

| Operação | Método | Rota | Corpo (JSON) | Sucesso |
|---|---|---|---|---|
| Cadastrar categoria | POST | `/api/categorias` | `{"nome": "Eletrônicos"}` | 201 |
| Listar categorias | GET | `/api/categorias` | – | 200 |
| Buscar categoria | GET | `/api/categorias/{id}` | – | 200 |
| Editar categoria | PUT | `/api/categorias/{id}` | `{"nome": "Novo nome"}` | 200 |
| Remover categoria (lógica) | DELETE | `/api/categorias/{id}` | – | 204 |
| Cadastrar produto | POST | `/api/produtos` | `{"nome": "Teclado", "preco": 100.0, "estoqueMinimo": 5, "categoriaId": 1}` | 201 |
| Listar produtos | GET | `/api/produtos` | – | 200 |
| **Estoque baixo (filtro)** | GET | `/api/produtos/estoque-baixo` | – | 200 |
| Buscar produto | GET | `/api/produtos/{id}` | – | 200 |
| Remover produto (lógica) | DELETE | `/api/produtos/{id}` | – | 204 |
| **Registrar entrada** | POST | `/api/movimentacoes/entrada` | `{"produtoId": 1, "quantidade": 10}` | 201 |
| **Registrar saída** | POST | `/api/movimentacoes/saida` | `{"produtoId": 1, "quantidade": 4}` | 201 |
| Listar movimentações | GET | `/api/movimentacoes` | – | 200 |
| **Histórico do sistema** | GET | `/api/historico` | – | 200 |
| Limpar histórico | DELETE | `/api/historico` | – | 204 |

---

## 4. Regras de Negócio

Todas estão implementadas no código (Services e entidades) e verificadas por testes.

| # | Regra | Onde está | Resultado quando violada |
|---|---|---|---|
| 1 | Uma **saída** não pode ser maior que o saldo do produto em estoque. | `Produto.removerEstoque` / `MovimentacaoService` | 409 |
| 2 | A **quantidade** de uma movimentação deve ser maior que zero. | `MovimentacaoService` | 400 |
| 3 | Só é possível movimentar um **produto que existe**. | `MovimentacaoService` → `ProdutoService.buscarPorId` | 404 |
| 4 | Toda movimentação registra **data/hora** e o **novo saldo é gravado no banco**. | `Movimentacao` / `MovimentacaoService` | – |
| 5 | Todo produto deve estar vinculado a uma **categoria já cadastrada**. | `ProdutoService.cadastrar` | 404 |
| 6 | Produto exige nome, **preço maior que zero** e estoque mínimo não negativo; começa com estoque zero. | `ProdutoService.cadastrar` | 400 |
| 7 | Categoria exige nome. | `CategoriaService.cadastrar` | 400 |
| 8 | **Categoria que ainda tem produtos ativos não pode ser removida** (produtos já removidos não contam). | `CategoriaService.remover` | 409 |
| 9 | **Remoção é lógica (soft delete):** produto/categoria removido fica marcado com `removido_em`, some das listas e buscas (404) e continua no histórico como REMOVIDO. Produto com movimentações pode ser removido. | `ProdutoService.remover` / `CategoriaService.remover` | – |
| 10 | **Produto removido não recebe novas movimentações.** | `MovimentacaoService` → `ProdutoService.buscarPorId` | 404 |

As regras 1 a 4 estão ligadas à operação de fluxo (a movimentação).

---

## 5. Arquitetura

```text
Controller
    ↓
Service
    ↓
Repository  (interface JpaRepository, sem SQL)  →  Spring Data JPA  →  Hibernate  →  SQLite (estoque.db)
```

* **Controller** (`CategoriaController`, `ProdutoController`, `MovimentacaoController`): recebe a requisição HTTP, lê parâmetros de caminho e o corpo JSON (DTO), chama o Service e devolve JSON. Não tem regra de negócio e não conhece o banco. O `ApiExceptionHandler` converte os erros em status HTTP.
* **DTO** (`NovaCategoriaRequest`, `NovoProdutoRequest`, `NovaMovimentacaoRequest`): objetos de entrada do corpo JSON. O Controller extrai os dados do DTO e repassa ao Service; a entidade nunca recebe o corpo HTTP diretamente.
* **Service** (`CategoriaService`, `ProdutoService`, `MovimentacaoService`, `HistoricoService`): onde ficam as regras de negócio e a coordenação das operações. O `HistoricoService` monta a lista de eventos do sistema (cadastros, movimentações e remoções) a partir das entidades; os eventos não têm tabela própria.
* **Repository** (interfaces `CategoriaRepository`, `ProdutoRepository`, `MovimentacaoRepository`): estendem `JpaRepository`. Não há implementação escrita à mão nem SQL/HQL: o Spring Data gera a classe em tempo de execução e o **Hibernate** executa as operações (`save`, `findById`, `findAll`, `deleteById`). Não há nenhum método de consulta: as regras de remoção usam as relações mapeadas (`@OneToMany(mappedBy = ...)`), então o próprio Hibernate carrega os produtos de uma categoria e as movimentações de um produto. Os Repositories não concentram regra de negócio.
* **Model** (`Categoria`, `Produto`, `Movimentacao`): entidades de domínio mapeadas para as tabelas com `@Entity`, `@Id`, `@GeneratedValue` e `@Column`.
* **Main:** inicia o Spring Boot, habilita os Repositories (`@EnableJpaRepositories`) e, ao subir, confirma no log a conexão com o SQLite.

**Injeção de dependências:** nenhum Service ou Repository é criado com `new` na aplicação. Cada classe recebe o que precisa pelo construtor e o Spring entrega a implementação (por exemplo, `ProdutoService` recebe um `ProdutoRepository` e o Spring injeta a implementação gerada pelo Spring Data).

---

## 6. Persistência

* **Entidades persistidas com Hibernate:** `Categoria`, `Produto` (cadastro) **e** `Movimentacao` (fluxo). Nada fica apenas em memória.
* **Arquivo do banco:** `estoque.db`, na pasta de onde a aplicação é iniciada (a raiz do projeto ao usar `mvn spring-boot:run`). O arquivo é ignorado pelo Git.
* **Criação das tabelas:** automática na inicialização. O Hibernate está configurado com `spring.jpa.hibernate.ddl-auto=update` e o dialeto do SQLite, e cria `categorias`, `produtos` e `movimentacoes` se ainda não existirem, sem apagar dados já gravados (mesmo efeito do `CREATE TABLE IF NOT EXISTS`). Ninguém precisa montar o banco manualmente.
* **IDs:** gerados pelo banco (`@GeneratedValue(strategy = IDENTITY)`). Não há contador manual de ID em nenhuma camada.
* **Entidade de fluxo e reinicialização:** como `Movimentacao` também é persistida, **todo o histórico e o saldo dos produtos permanecem** depois de reiniciar a aplicação. O saldo é gravado no banco a cada movimentação (`ProdutoRepository.save`, dentro de uma transação junto com a movimentação), por isso o estoque antigo não volta.
* **Referências entre tabelas:** `produtos.categoria_id` e `movimentacoes.produto_id`.
* **Remoção lógica (soft delete):** `categorias` e `produtos` têm as colunas `criado_em` e `removido_em` (ambas anuláveis). `removido_em` vazio = item ativo. As listas usam `findByRemovidoEmIsNull`; o Histórico usa `findAll` e por isso enxerga também os removidos. Remover um produto ou categoria não executa `DELETE`, então as chaves estrangeiras das movimentações nunca ficam sem destino. A única exceção é **Limpar histórico** (`DELETE /api/historico`), que apaga as movimentações e os itens já removidos, na ordem certa, e deixa produtos, categorias ativas e saldos como estavam. As colunas novas são adicionadas sozinhas pelo `ddl-auto=update` em um `estoque.db` antigo; itens anteriores a esta versão não têm `criado_em`, por isso não geram evento de cadastro no Histórico.

---

## 7. JDBC e Hibernate

> Comparação com nossas palavras. Texto-base: **revisem e ajustem** para o que cada um consegue explicar.

Com **JDBC**, quem programa faz tudo "no braço": abre a conexão com o `DriverManager`, escreve o SQL em texto, prepara o comando com `PreparedStatement`, executa com `executeQuery()` ou `executeUpdate()`, percorre o `ResultSet` linha por linha e transforma cada linha em objeto, coluna por coluna. Para recuperar o id gerado pelo banco é preciso pedir as chaves geradas, e tudo precisa de `try-with-resources` para fechar os recursos. É um controle total, mas é muito código repetido e uma troca de nome de coluna quebra vários lugares.

Com **Hibernate**, a gente descreve a classe com anotações (`@Entity`, `@Id`, `@GeneratedValue`, `@Column`) e o framework faz a ponte entre objeto e tabela. Com o Spring Data JPA em cima dele, para gravar basta `repository.save(produto)`: o Hibernate gera o `INSERT`, executa e já devolve o id preenchido no objeto. Para buscar, `findById(id)` devolve o objeto pronto, sem `ResultSet`, e `deleteById(id)` remove. Nenhuma linha de SQL é escrita no projeto. Até as tabelas são criadas a partir das classes.

**O que muda para quem programa:** deixamos de pensar em linhas, colunas, `ResultSet` e SQL repetido e passamos a pensar em objetos do domínio. O Repository vira só uma interface, sem código de acesso a dados. Em troca, é preciso aprender o mapeamento e entender o que o framework faz por baixo.

---

## 8. Tecnologias

```text
Java 21
Maven
Spring Boot
SQLite
Hibernate
JUnit 5
Git
GitHub
```

### Dependências do `pom.xml` e finalidade

| Dependência | Finalidade |
|---|---|
| `spring-boot-starter-webmvc` | API REST: Controllers, JSON e servidor web embutido |
| `spring-boot-starter-data-jpa` | Traz o **Hibernate**, o Spring Data JPA (`JpaRepository`) e o controle de transações |
| `org.xerial:sqlite-jdbc` | Driver JDBC do SQLite (acesso ao arquivo `estoque.db`) |
| `hibernate-community-dialects` | `SQLiteDialect`: ensina o Hibernate a falar com o SQLite |
| `spring-boot-starter-test` | JUnit 5 e utilitários de teste (escopo `test`) |

---

## 9. Como executar

Pré-requisitos: **Java 21** e **Maven** (ou o `mvnw` incluído no projeto).

```bash
git clone [URL_DO_SEU_REPOSITORIO]
cd Atacamix
mvn spring-boot:run
```

* Na **primeira execução** o arquivo `estoque.db` e as tabelas são criados automaticamente.
* A API fica em `http://localhost:8080/api/...` e a interface de demonstração em `http://localhost:8080`.
* Para provar a persistência: cadastre dados, pare a aplicação (`Ctrl+C`), execute `mvn spring-boot:run` de novo e consulte `GET /api/produtos`: os dados continuam lá.


```bash
curl -X POST localhost:8080/api/categorias -H "Content-Type: application/json" -d '{"nome":"Eletrônicos"}'
```

---

## 10. Como executar os testes

```bash
mvn test
```

Há dois tipos de teste (JUnit 5):

* **Unitários** (`service/CategoriaServiceTest`, `service/ProdutoServiceTest`, `service/MovimentacaoServiceTest`, `service/HistoricoServiceTest`): testam só as regras dos Services, com os Repositories simulados por Mockito. Não sobem o Spring nem o banco, por isso são rápidos.
* **Integração** (`EstoqueServiceTest`): sobem o Spring com o Hibernate e um SQLite **separado** (`target/estoque-teste.db`), verificando que o que o Service grava realmente chega ao banco. **Não mexem no `estoque.db`** da aplicação.

| Teste | Tipo | O que verifica |
|---|---|---|
| `MovimentacaoServiceTest` (5 testes) | unitário | entrada soma, saída subtrai, saída maior que o saldo é bloqueada sem gravar nada, quantidade <= 0 e produto inexistente geram exceção |
| `ProdutoServiceTest` (10 testes) | unitário | cadastro válido (com data de cadastro), dados inválidos, categoria inexistente, produto removido conta como inexistente, remoção lógica de produto **com** e **sem** movimentações (sem `DELETE`), listagem só de ativos, filtro de estoque baixo |
| `CategoriaServiceTest` (8 testes) | unitário | cadastro, nome obrigatório, bloqueio quando há produtos ativos, remoção lógica, produtos já removidos não impedem a remoção, categoria removida conta como inexistente, listagem só de ativas |
| `HistoricoServiceTest` (4 testes) | unitário | eventos de cadastro, movimentação e remoção na ordem do mais recente ao mais antigo, itens removidos marcados, itens ativos sem evento de remoção, linhas antigas sem data ignoradas |
| `deveGravarOSaldoNoBancoAposEntradaESaida` | integração | entrada 10 + saída 4 deixa o saldo gravado em 6 |
| `saidaMaiorQueOEstoqueNaoDeveAlterarOBanco` | integração | saída maior que o saldo é bloqueada e o saldo no banco não muda |
| `deveListarMovimentacoesDaMaisRecenteParaAMaisAntiga` | integração | ordenação das movimentações |
| `naoDeveRemoverCategoriaQueAindaTemProdutosAtivos` | integração | bloqueio de remoção da categoria e ela continua ativa no banco |
| `produtoComMovimentacoesPodeSerRemovidoSemPerderOHistorico` | integração | soft delete real: some das listas, 404 na busca e nas novas movimentações, movimentações antigas continuam no banco apontando para o produto removido |
| `categoriaPodeSerRemovidaDepoisQueSeusProdutosForamRemovidos` | integração | categoria cujo produto teve movimentação pode ser removida depois de remover o produto |
| `deveCadastrarBuscarERemoverProduto` | integração | id gerado pelo banco, busca de volta e remoção lógica |
| `deveRemoverCategoriaSemProdutos` | integração | categoria sem produtos é removida (lógica) |
| `deveListarProdutosComEstoqueBaixo` | integração | filtro de estoque baixo com dados reais |
| `produtoRemovidoNaoEntraNaListaDeEstoqueBaixo` | integração | produto removido não aparece no filtro |
| `historicoDeveRegistrarCadastrosMovimentacoesERemocoes` | integração | histórico com cadastros, entrada, saída e remoções; itens removidos continuam nele marcados como REMOVIDO |

## 10.1. Execução dos testes
*O projeto possui cinco classes de teste e a suíte completa contém 28 testes. Para executar todos os testes pelo Maven, abra um terminal na pasta do projeto e execute:
```bash
./mvnw test
```

```bash
No Windows, use:
bat
mvnw.cmd test
```

* No IntelliJ IDEA, não execute somente a classe **AtacamixApplicationTests**, pois ela contém apenas o teste **contextLoads()**. Para executar a suíte completa, clique com o botão direito na pasta *src/test/java* e escolha Run **'Tests in java'**.
* O resultado esperado é: 28 testes executados, 0 falhas e 0 erros.

---

## 11. Estrutura do projeto

```text
Estoque-java
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/estoque/atacamix/
    │   │   ├── AtacamixApplication
    │   │   ├── controller/
    │   │   │   ├── CategoriaController.java
    │   │   │   ├── ProdutoController.java
    │   │   │   ├── MovimentacaoController.java
    │   │   │   ├── HistoricoController.java
    │   │   │   └── ApiExceptionHandler.java
    │   │   ├── dto/
    │   │   │   ├── NovaCategoriaRequest.java
    │   │   │   ├── EventoHistorico.java
    │   │   │   ├── NovoProdutoRequest.java
    │   │   │   └── NovaMovimentacaoRequest.java
    │   │   ├── exception/
    │   │   │   └── RecursoNaoEncontradoException.java
    │   │   ├── model/
    │   │   │   ├── Categoria.java
    │   │   │   ├── Produto.java
    │   │   │   └── Movimentacao.java
    │   │   ├── repository/
    │   │   │   ├── CategoriaRepositoryHibernate.java
    │   │   │   ├── CategoriaRepository.java
    │   │   │   ├── ProdutoRepositoryHibernate.java
    │   │   │   ├── ProdutoRepository.java
    │   │   │   └── MovimentacaoRepositoryHibernate.java
    │   │   │   └── MovimentacaoRepository.java
    │   │   └── service/
    │   │       ├── CategoriaService.java
    │   │       ├── ProdutoService.java
    │   │       ├── MovimentacaoService.java
    │   │       └── HistoricoService.java
    │   ├── java/config
    │   │   └── HibernateConfig
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html         (HTML + CSS + script em um único arquivo)
    │           └── assets/            (AtacaMix.jpeg, logo.png)
    └── test/java/com/estoque/atacamix/
        ├── EstoqueServiceTests.java        (integração)
        └── service/                       (unitários com Mockito)
            ├── CategoriaServiceTest.java
            ├── ProdutoServiceTest.java
            ├── MovimentacaoServiceTest.java
            └── HistoricoServiceTest.java
```

---

## 12. Histórico do desenvolvimento

* **Unidade 1:** sistema em Java com Spring Boot, camadas Model/Repository/Service/Controller, dados em `ArrayList` (memória) e testes com JUnit.
* **Unidade 2 (esta entrega):**
  * **Modelagem e mapeamento:** as classes viraram entidades (`@Entity`, `@Id`, `@GeneratedValue`, `@Column`, `@ManyToOne`) e o `Movimentacao` também passou a ser persistido.
  * **Repositories com persistência:** cada Repository virou uma interface `JpaRepository` (Spring Data JPA/Hibernate, sem SQL escrito à mão), e os contadores manuais de ID foram removidos.
  * **Banco:** configuração do SQLite, do dialeto do Hibernate e da criação automática das tabelas.
  * **API REST:** rotas sob `/api`, DTOs de entrada, status HTTP coerentes e tratamento central de erros; a interface web foi adaptada às novas rotas.
  * **Regras de negócio:** revisadas (ver seção 4); a alteração de saldo agora é gravada no banco.
  * **Remoção lógica e Histórico:** produtos e categorias deixaram de ser apagados do banco (soft delete com `removido_em`), o que permite removê-los mesmo com movimentações sem perder o histórico; a aba Histórico passou a mostrar cadastros, movimentações e remoções (`GET /api/historico`).
  * **Testes:** reescritos para a nova estrutura, passando pelo banco de verdade.
  * **Interface:** realizamos uma melhoria da interface e realizamos testes com usuarios, o que nos condicionou a uma segunda bateria de ajustes na interface do sistema.
  * **Documentação:** este README, a definição do tema e o guia de apresentação.

---
 
## 13. Uso de Inteligência Artificial
 
* **Ferramenta:** Claude (Anthropic).
* **Finalidade:** apoiar a evolução do projeto da Unidade 1 para os requisitos da Unidade 2 (mapeamento Hibernate, repositórios persistentes, API REST com DTOs, regras de negócio, testes e documentação). Na etapa final, também foi usada para adaptar a interface web a um modelo enviado pelo grupo, diagnosticar erros de execução e de testes .
* **Prompt utilizado na Unidade 2:**
 
  > "Quero que você nos ajude com um guia para o melhor caminho para o ajuste desse projeto, de acordo com o proposto pelo professor na U2. Fizemos a base num primeiro momento, mas está um pouco diferente, vamos respeitar todas as normas pedidas" (com o enunciado da avaliação e o projeto base anexados).
 
* **Prompts da Unidade 1 (histórico):**
  * *Criação do projeto:* pedido para desenvolver o Sistema de Controle de Estoque em Java com Spring Boot e Maven, com categorias, produtos, entradas e saídas, regras de negócio, dados em memória e camadas Model/Repository/Service/Controller, com código simples e didático.
  * *Interface interativa:* pedido de uma interface simples para demonstrar o sistema sem Postman, mantendo a mesma lógica de negócio.
  * *Simplificação:* pedido para simplificar ou remover classes difíceis de explicar.
  * *README:* pedido de um README profissional que um aluno consiga explicar.
* **Prompts da etapa final (06/12/2026: interface, execução e organização do grupo):** textos originais, com os erros de digitação mantidos.

  1. *Interface igual ao modelo* (foi montado uma interface de base, ela foi utilizada durante o oprocesso de testes de usabilidade, com o projeto `index.html` em mãos, usamos ele como base para a criação da nossa interface final):
 
     > "quero que me dê um norte para que a interface html do meu projeto fique próxima a que te enviei como base. Planejamos manter as funções do exemplo e também a parte visual."
 
     Resultado: a interface passou a ser a do exemplo (abas Início, Estoque, Cadastros e Histórico, menu do usuário, perfil, configurações e ajuda), em um único `index.html` com CSS e script embutidos. Foram acrescentados no Java apenas `PUT /api/categorias/{id}` (editar categoria) e `DELETE /api/historico` (limpar histórico). Login e perfil ficam no navegador (`localStorage`).
   
   2. *Documentação da própria IA:*
 
     > "no tema 13, quero que complete com os pedidos que te fiz nesse chat"
 
     Resultado: esta seção.
* **Prints e logs enviados para diagnóstico** (sem texto, só a imagem ou o log colado), e o que cada um revelou:
  * Tela de Cadastros com "Não foi possível confirmar o cadastro da categoria": a página estava aberta pelo explorador de arquivos (`D:/...`) e não alcançava a API; a solução foi abrir por `http://localhost:8080` com o servidor rodando.
  * Mesma tela com "Operação não concluída": a resposta não vinha da API do projeto (que sempre devolve `{"erro": ...}`), o que indica, provavelmente, uma página servida por outro programa (por exemplo, uma extensão do VS Code); a orientação foi testar `http://localhost:8080/api/categorias`.
  * Erro `ClassNotFoundException` ao rodar `EstoqueServiceTest` no IntelliJ: o SDK do projeto estava no JDK 27, e o `pom.xml` usa Java 21; trocado para o JDK 21.
  * Falha de 10 testes com "Produto não encontrado": o log do Hibernate mostrou o `create table` com a coluna `id` sem tipo em `produtos` e `movimentacoes`, o que deixa o id `NULL` no SQLite; corrigido com `schema.sql` (`id integer primary key`) e ajuste do teste de integração.
  * Erro no PowerShell (`mvnw.cmd` não reconhecido): o comando correto é `.\mvnw.cmd`.
  * Logs de inicialização do servidor: confirmaram a conexão com o SQLite e a API no ar; mostraram também que o `estoque.db` estava sendo criado na pasta de fora do projeto.
* **Como o código gerado foi revisado/adaptado:** o grupo executou a aplicação, abriu a interface em `http://localhost:8080`, testou as rotas no Postman e rodou os testes com `mvnw.cmd test`. Nesse processo foram encontrados e corrigidos três problemas reais (página aberta fora do servidor, JDK incompatível no IntelliJ e coluna `id` sem tipo no SQLite), e o resultado final foi conferido pelo grupo ("tudo rodando perfeitamente"). *[O grupo pode acrescentar aqui a revisão por leitura de cada classe, feita por cada responsável na sua parte.]*
 
---

## 14. Participação dos Integrantes

| Integrante             |                          Contribuições |
| ---------------------- | -------------------------------------- |
| **Guilherme Luiz**     |   Organização, GitHub e base do projeto / Repositories e Services de cadastro|
| **Jose Lucas**         |           Services de fluxo e histórico / Repositories e Services de cadastro|
| **Bruno Serpa**        |                                API REST|
| **Vitoria Gabriele**   |                           Interface web|
| **Jesiane Vitoria**    |                  Model e banco de dados|
| **Artur Barreto**      |        Testes e validação final / Repositories e Services de cadastro / DTOs de Entrada|
| **Isadora Maria**      |                       Apoio transversal, README e  checklist final, prova de persistência|
