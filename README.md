<div align="center">

# 🎬 ScreenMatch

**API REST em Java com Spring Boot que expõe um catálogo de séries e episódios persistidos em PostgreSQL, alimentado a partir da OMDb API.**

![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Web](https://img.shields.io/badge/Spring_Web-REST_API-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Hibernate](https://img.shields.io/badge/JPA%2FHibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-CC0200?style=for-the-badge&logo=flyway&logoColor=white)
![Status](https://img.shields.io/badge/status-em_evolução-yellow?style=for-the-badge)

</div>

---

## 📑 Sumário

- [Sobre o projeto](#-sobre-o-projeto)
- [Endpoints da API REST](#-endpoints-da-api-rest)
- [Funcionalidades (Modo CLI)](#-funcionalidades-modo-cli)
- [Tecnologias e conceitos](#-tecnologias-e-conceitos)
- [Arquitetura em camadas](#-arquitetura-em-camadas)
- [Fluxo dos dados](#-fluxo-dos-dados)
- [Modelo de dados](#-modelo-de-dados)
- [Estrutura de pastas](#-estrutura-de-pastas)
- [Destaques técnicos](#-destaques-técnicos)
- [Como executar](#-como-executar)
- [Exemplo de uso](#-exemplo-de-uso)
- [Aprendizados](#-aprendizados)
- [Próximos passos](#-próximos-passos)
- [Autor](#-autor)

---

## 📖 Sobre o projeto

O **ScreenMatch** é um projeto prático da formação **Java Back End da [Alura](https://www.alura.com.br/)**. Ele nasceu como um catálogo pessoal de séries operado pelo console e evoluiu para uma **API REST com Spring Web**: os dados das séries e episódios são buscados na **[OMDb API](https://www.omdbapi.com/)** via modo CLI (`ScreenmatchApplicationSemWeb`), convertidos em entidades JPA e persistidos no **PostgreSQL**; a partir daí, a aplicação web (`ScreenmatchApplication`) disponibiliza endpoints HTTP JSON para consulta por um front-end ou clientes REST.

Neste projeto, pratiquei em conjunto:

- criação de **API REST** com **Spring Web** (`@RestController`, `@Service`, `@GetMapping`, `@PathVariable`) e configuração de **CORS**;
- separação entre DTOs de entrada da API externa (`DadosSerie`, `DadosEpisodio`) e DTOs de resposta da API REST (`SerieDTO`, `EpisodioDTO`);
- consumo de API externa e tratamento da resposta JSON;
- mapeamento objeto-relacional com **JPA/Hibernate**, incluindo relacionamento 1:N com persistência em cascata;
- persistência com **Spring Data JPA**, incluindo consultas por **Derived Queries** e **JPQL**;
- organização do código em **camadas** (`config`, `controller`, `service`, `repository`, `model`, `dto`, `principal`);
- injeção de dependência com **Spring Boot** e coexistência dos modos Web e CLI (`SpringApplicationBuilder`);
- versionamento do banco de dados com **Flyway** (migrations SQL) e validação do schema pelo Hibernate;
- gerenciamento de dependências e build com **Maven**.

---

## 🌐 Endpoints da API REST

Com a aplicação Web em execução (`http://localhost:8080`), os seguintes endpoints ficam disponíveis sob o prefixo `/series`:

| Método | Endpoint | Retorno | Descrição |
|:------:|----------|---------|-----------|
| `GET` | `/series` | `List<SerieDTO>` | Lista todas as séries salvas no banco |
| `GET` | `/series/top5` | `List<SerieDTO>` | Retorna as 5 séries mais bem avaliadas |
| `GET` | `/series/lancamentos` | `List<SerieDTO>` | Retorna as 5 séries com episódios mais recentes |
| `GET` | `/series/categoria/{genero}` | `List<SerieDTO>` | Filtra séries pelo gênero em português (ex.: `ação`, `comédia`, `drama`) |
| `GET` | `/series/{id}` | `SerieDTO` | Retorna os detalhes de uma série específica pelo ID |
| `GET` | `/series/{id}/temporadas/todas` | `List<EpisodioDTO>` | Lista todos os episódios de todas as temporadas da série |
| `GET` | `/series/{idSerie}/temporadas/{idTemporada}` | `List<EpisodioDTO>` | Lista os episódios de uma temporada específica |
| `GET` | `/series/{id}/temporadas/top` | `List<EpisodioDTO>` | Retorna os 5 episódios mais bem avaliados da série |

> 🔐 **CORS:** configurado em `CorsConfiguration` liberando requisições da origem `http://127.0.0.1:5501` para integração com o front-end do curso.

---

## ✨ Funcionalidades (Modo CLI)

Para popular o banco de dados com séries e episódios da OMDb API ou realizar consultas interativas pelo terminal, o modo console permanece disponível em `ScreenmatchApplicationSemWeb` com onze operações:

| Opção  | Funcionalidade                             | O que acontece                                                                                                                                                                                                                   |
|:------:|--------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **1**  | **Buscar séries**                          | Pergunta o nome da série, consulta a OMDb API, converte a resposta em uma entidade `Serie` e a salva no banco                                                                                                                    |
| **2**  | **Buscar episódios**                       | Lista as séries salvas, pergunta de qual buscar os episódios (aceita parte do nome, sem diferenciar maiúsculas de minúsculas), busca **todas as temporadas** na API, converte em entidades `Episodio` e salva vinculados à série |
| **3**  | **Listar séries buscadas**                 | Lê todas as séries do banco e exibe título, temporadas, avaliação e gênero de cada uma                                                                                                                                           |
| **4**  | **Buscar série por título**                | Pesquisa no banco por parte do título, sem diferenciar maiúsculas de minúsculas, usando a *derived query* `findByTituloContainingIgnoreCase`                                                                                     |
| **5**  | **Buscar séries por ator**                 | Recebe o nome (ou parte do nome) de um ator ou atriz e retorna, direto do banco, todas as séries salvas em que ele ou ela trabalhou, usando a *derived query* `findByAtoresContainingIgnoreCase`                                 |
| **6**  | **Listar as Top 5 séries**                 | Exibe as 5 séries mais bem avaliadas, da maior para a menor nota, usando a *derived query* `findTop5ByOrderByAvaliacaoDesc`                                                                                                      |
| **7**  | **Buscar séries por categoria**            | Recebe o gênero **em português** (ex.: *Comédia*, *Ficção-Científica*), converte para o enum `Categoria` e lista as séries daquele gênero com a *derived query* `findByGenero`                                                   |
| **8**  | **Buscar séries com poucas temporadas**    | Recebe um máximo de temporadas e uma avaliação mínima e retorna as séries que atendem aos dois critérios, da melhor para a pior avaliação, usando uma consulta **JPQL** (`@Query`)                                               |
| **9**  | **Buscar episódios por trecho**            | Recebe parte do nome de um episódio e retorna os episódios cujo título contém o texto (sem diferenciar maiúsculas de minúsculas), exibindo a série e a temporada. Usa uma consulta **JPQL** com `JOIN`                           |
| **10** | **Listar melhores episódios de uma série** | Busca a série por título (reaproveitando a opção 4) e exibe os **Top 5** episódios mais bem avaliados daquela série. Usa JPQL com `ORDER BY` e `LIMIT 5` |
| **11** | **Buscar episódios a partir de uma data**  | Busca a série por título e lista os episódios lançados a partir de um ano informado. Usa JPQL com a função `YEAR`                                                                                                                |
| **0**  | **Sair**                                   | Encerra a aplicação                                                                                                                                                                                                              |

> 💡 A API só é chamada nas opções 1 e 2. As opções 3 a 11 consultam exclusivamente o banco de dados, por isso só
> encontram séries que já foram buscadas pela opção 1. As opções 9, 10 e 11 dependem também dos episódios salvos pela
> opção 2.
>
> 🛡️ O menu valida a entrada: se o usuário digitar algo que não seja um número, a aplicação avisa e exibe o menu
> novamente.

---

## 🛠 Tecnologias e conceitos

| Categoria                | Tecnologia / Conceito                                                       |
|--------------------------|-----------------------------------------------------------------------------|
| **Linguagem**            | Java 17+ (`record`, text blocks, *switch expressions*, Streams, `Optional`) |
| **Framework**            | Spring Boot 3, Spring Web (`@RestController`, `@Service`, CORS), DevTools   |
| **Persistência**         | Spring Data JPA (`JpaRepository`, Derived Queries e JPQL), Hibernate        |
| **Banco de dados**       | PostgreSQL e SQL                                                            |
| **Migrations**           | Flyway (`flyway-core` e `flyway-database-postgresql`)                       |
| **Build e dependências** | Maven (com Maven Wrapper)                                                   |
| **Integração externa**   | OMDb API consumida com `java.net.http.HttpClient`                           |
| **Serialização JSON**    | Jackson (`ObjectMapper`, `@JsonAlias`, `@JsonIgnoreProperties`)             |
| **Padrões**              | Arquitetura em camadas, DTO, Repository, Injeção de Dependência             |

---

## 🏗 Arquitetura em camadas

O código é dividido em camadas com responsabilidades bem definidas.

```mermaid
flowchart TB
    CLIENT(["🌐 Front-end / Cliente HTTP"])
    U(["👤 Usuário<br/>Modo CLI"])

    subgraph APP["Aplicação Spring Boot"]
        direction TB

        subgraph INIT["Inicialização do banco"]
            direction LR
            MIG["📄 db/migration<br/>V1__screematch_db_flyway.sql"]
            FW["Flyway<br/>aplica migrations pendentes"]
        end

        MAIN["ScreenmatchApplication<br/>API REST (Spring Web)"]
        CLI["ScreenmatchApplicationSemWeb<br/>WebApplicationType.NONE"]
        CFG["config<br/>CorsConfiguration"]
        CTRL["controller<br/>SerieController (/series)"]
        P["principal<br/>Principal: menu CLI"]

        subgraph SVC["service"]
            direction LR
            SS["SerieService<br/>regras e conversão para DTO"]
            CA["ConsumoApi<br/>requisições HTTP"]
            CD["ConverteDados<br/>implements IConverteDados"]
        end

        subgraph DTO["dto (records)"]
            direction LR
            D_IN["Entrada OMDb:<br/>DadosSerie, TemporadaDTO, DadosEpisodio"]
            D_OUT["Saída REST:<br/>SerieDTO, EpisodioDTO"]
        end

        subgraph MDL["model (entidades JPA)"]
            direction LR
            M1["Serie"]
            M2["Episodio"]
            M3["Categoria<br/>enum"]
        end

        subgraph REPO["repository"]
            R1["SerieRepository<br/>extends JpaRepository<br/>derived queries e JPQL"]
        end
    end

    DB[("🐘 PostgreSQL<br/>series, episodios,<br/>flyway_schema_history")]
    API[["🌐 OMDb API"]]

    MIG -->|"lê"| FW
    FW -->|"1 - executa as migrations"| DB
    MDL -.->|"2 - Hibernate valida o schema<br/>(ddl-auto=validate)"| DB

    CLIENT <-->|"HTTP JSON"| CTRL
    CFG -.->|"CORS"| CTRL
    CTRL --> SS
    SS --> R1
    SS --> D_OUT

    CLI --> P
    U <--> P
    P --> CA
    CA <-->|"HTTP GET"| API
    P --> CD
    CD --> D_IN
    D_IN -->|"new Serie(...) / new Episodio(...)"| MDL
    P --> R1
    R1 <-->|"Hibernate"| DB
    MDL -.->|"mapeadas por"| R1
```

> **Ordem na inicialização:** o Flyway cria ou atualiza o schema (1), o Hibernate confere se as entidades batem com ele (2) e só então a aplicação sobe — expondo os endpoints REST (`ScreenmatchApplication`) ou abrindo o menu no console (`ScreenmatchApplicationSemWeb`). Se a etapa 1 ou 2 falhar, a aplicação não chega a iniciar.

### Responsabilidade de cada camada

| Pacote                         | Classes                                                          | Responsabilidade                                                                                                                                               |
|--------------------------------|------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **`config`**                   | `CorsConfiguration`                                              | Configura as regras de CORS (`WebMvcConfigurer`) permitindo o consumo da API pelo front-end                                                                    |
| **`controller`**               | `SerieController`                                                | Expõe os endpoints REST sob `/series`, recebe parâmetros de rota e delega para a camada de serviço                                                             |
| **`service`**                  | `SerieService`, `ConsumoApi`, `ConverteDados`, `IConverteDados`  | `SerieService` concentra as consultas e a conversão de entidades para DTOs de resposta; `ConsumoApi` e `ConverteDados` cuidam da integração com a OMDb API     |
| **`dto`**                      | `DadosSerie`, `TemporadaDTO`, `DadosEpisodio`, `SerieDTO`, `EpisodioDTO` | *Records* imutáveis: `Dados*` + `TemporadaDTO` espelham o JSON da OMDb; `SerieDTO` e `EpisodioDTO` definem o contrato de saída da API REST              |
| **`model`**                    | `Serie`, `Episodio`, `Categoria`                                 | Entidades JPA que representam as tabelas, mais o enum de gêneros do domínio (com nome na OMDb e em português)                                                  |
| **`repository`**               | `SerieRepository`                                                | Acesso ao banco via Spring Data JPA: métodos prontos do `JpaRepository`, *derived queries* e consultas JPQL (`@Query`)                                         |
| **`principal`**                | `Principal`                                                      | Interação com o usuário no modo CLI (`ScreenmatchApplicationSemWeb`) para importar dados da OMDb e realizar consultas pelo terminal                            |
| **`db/migration`** (resources) | `V1__screematch_db_flyway.sql`                                   | Scripts SQL versionados que o Flyway aplica na inicialização, definindo o schema do banco                                                                      |

> **Por que separar DTOs de entrada, Entidades e DTOs de saída?** `DadosSerie`/`DadosEpisodio` isolam o contrato externo da OMDb (campos em inglês, tipos em texto). `Serie`/`Episodio` representam o modelo persistido no banco. `SerieDTO`/`EpisodioDTO` controlam exatamente o que é exposto na API REST, evitando vazar entidades JPA e prevenindo ciclos de serialização.

---

## 🔄 Fluxo dos dados

### Visão geral do menu

```mermaid
flowchart TD
    START(["▶️ Aplicação inicia"]) --> MENU{"Menu<br/>escolha uma opção"}
    MENU -->|"1"| S1["Buscar séries"]
    MENU -->|"2"| S2["Buscar episódios"]
    MENU -->|"3"| S3["Listar séries buscadas"]
    MENU -->|"4"| S4["Buscar série por título"]
    MENU -->|"5"| S5["Buscar séries por ator"]
    MENU -->|"6"| S6["Top 5 séries"]
    MENU -->|"7"| S7["Buscar séries por categoria"]
    MENU -->|"8"| S8["Poucas temporadas<br/>e bem avaliadas"]
    MENU -->|"9"| S9["Buscar episódios por trecho"]
    MENU -->|"10"| S10["Melhores episódios<br/>de uma série"]
    MENU -->|"11"| S11["Episódios a partir<br/>de uma data"]
    MENU -->|"0"| END(["🛑 Sair"])
    MENU -->|"entrada inválida"| INV["Avisa e exibe o menu de novo"]

    S1 --> API1[["OMDb API"]]
    API1 --> SAVE1[("Salva Serie no PostgreSQL")]
    S2 --> DBREAD[("Lê séries salvas")]
    DBREAD --> API2[["OMDb API<br/>uma chamada por temporada"]]
    API2 --> SAVE2[("Salva Episodios no PostgreSQL")]
    S3 --> DB3[("Lê séries do PostgreSQL")]
    DB3 --> OUT["Exibe título, temporadas,<br/>avaliação e gênero"]
    S4 --> DB4[("Consulta por título no PostgreSQL")]
    DB4 --> OUT4["Exibe a série encontrada"]
    S5 --> DB5[("Consulta por ator no PostgreSQL")]
    DB5 --> OUT5["Exibe as séries do ator ou atriz"]
    S6 --> DB6[("Top 5 por avaliação")]
    DB6 --> OUT6["Exibe as 5 melhores"]
    S7 --> CAT["Categoria.fromPortugues<br/>texto para enum"]
    CAT --> DB7[("Consulta por gênero")]
    DB7 --> OUT7["Exibe as séries do gênero"]
    S8 --> DB8[("Consulta JPQL<br/>temporadas e avaliação")]
    DB8 --> OUT8["Exibe da melhor<br/>para a pior avaliação"]
    S9 --> DB9[("JPQL com JOIN<br/>título do episódio contém o trecho")]
    DB9 --> OUT9["Exibe série, temporada<br/>e episódio"]
    S10 --> BT10["Busca a série por título<br/>(mesma consulta da opção 4)"]
    BT10 --> DB10[("JPQL: episódios da série<br/>ORDER BY avaliação, LIMIT")]
    DB10 --> OUT10["Exibe o Top N episódios"]
    S11 --> BT11["Busca a série por título<br/>(mesma consulta da opção 4)"]
    BT11 --> DB11[("JPQL: episódios da série<br/>YEAR da data maior ou igual ao ano")]
    DB11 --> OUT11["Exibe os episódios<br/>do ano em diante"]

    SAVE1 --> MENU
    SAVE2 --> MENU
    OUT --> MENU
    OUT4 --> MENU
    OUT5 --> MENU
    OUT6 --> MENU
    OUT7 --> MENU
    OUT8 --> MENU
    OUT9 --> MENU
    OUT10 --> MENU
    OUT11 --> MENU
    INV --> MENU
```

### Opção 1: buscar uma série

```mermaid
flowchart LR
    A(["👤 Usuário digita<br/>o nome da série"]) --> B["Principal<br/>monta a URL"]
    B --> C["ConsumoApi<br/>HttpClient GET"]
    C --> D[["🌐 OMDb API"]]
    D -->|"JSON"| E["ConverteDados<br/>Jackson ObjectMapper"]
    E --> F["SerieDTO"]
    F --> G["new Serie(dto)<br/>converte tipos e gênero"]
    G --> H["SerieRepository<br/>save()"]
    H --> I[("🐘 PostgreSQL")]
```

### Opção 2: buscar episódios (sequência detalhada)

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant P as Principal
    participant R as SerieRepository
    participant C as ConsumoApi
    participant O as OMDb API
    participant V as ConverteDados
    participant DB as PostgreSQL

    U->>P: Escolhe "Buscar episódios"
    P->>R: findAll()
    R->>DB: SELECT das séries
    DB-->>R: séries salvas
    R-->>P: List de Serie
    P-->>U: Exibe as séries e pergunta qual buscar
    U->>P: Informa o nome ou parte dele
    P->>P: stream, filter por título, findFirst

    alt Série encontrada
        loop Para cada temporada de 1 até totalTemporadas
            P->>C: obterDados(URL com season=N)
            C->>O: GET
            O-->>C: JSON da temporada
            C-->>P: String JSON
            P->>V: obterDados(json, TemporadaDTO.class)
            V-->>P: TemporadaDTO com lista de EpisodioDTO
        end
        P->>P: flatMap para new Episodio(temporada, EpisodioDTO)
        P->>P: serie.setEpisodios(episodios)
        P->>R: save(serie)
        R->>DB: INSERT dos episódios (cascade ALL)
    else Série não encontrada
        P-->>U: Série não encontrada!
    end
```

### Opção 3: listar séries

`SerieRepository.findAll()` → `PostgreSQL` → impressão formatada no console (título, temporadas, avaliação e gênero de
cada série).

### Opções 4 e 5: consultas por título e por ator (Derived Queries)

Nessas opções **não há chamada à API**: a consulta é feita direto no PostgreSQL. O Spring Data JPA gera a query a partir
do nome do método declarado no `SerieRepository`.

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant P as Principal
    participant R as SerieRepository
    participant H as Spring Data e Hibernate
    participant DB as PostgreSQL

    U->>P: Escolhe a opção 4 ou 5 e informa o texto da busca

    alt Opção 4, buscar série por título
        P->>R: findByTituloContainingIgnoreCase(nomeSerie)
        R->>H: Gera a consulta a partir do nome do método
        H->>DB: SELECT na tabela series filtrando por titulo
        DB-->>H: Registro encontrado ou nenhum
        H-->>R: Optional de Serie
        R-->>P: Optional de Serie
        P-->>U: Exibe a série ou informa que não foi encontrada
    else Opção 5, buscar séries por ator ou atriz
        P->>R: findByAtoresContainingIgnoreCase(nomeAtor)
        R->>H: Gera a consulta a partir do nome do método
        H->>DB: SELECT na tabela series filtrando por atores
        DB-->>H: Séries encontradas
        H-->>R: List de Serie
        R-->>P: List de Serie
        P-->>U: Exibe as séries em que o ator ou atriz trabalhou
    end
```

### Opções 6, 7 e 8: Top 5, categoria e consulta JPQL

Também não há chamada à API. A opção 6 e a opção 7 usam *derived queries*; a opção 8 usa uma consulta **JPQL** escrita
com `@Query`.

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant P as Principal
    participant C as Categoria
    participant R as SerieRepository
    participant DB as PostgreSQL

    U->>P: Escolhe a opção 6, 7 ou 8

    alt Opção 6, Top 5 séries
        P->>R: findTop5ByOrderByAvaliacaoDesc()
        R->>DB: SELECT das 5 maiores avaliações
        DB-->>R: 5 séries
        R-->>P: List de Serie
    else Opção 7, séries por categoria
        U->>P: Informa o gênero em português
        P->>C: fromPortugues(texto)
        C-->>P: enum Categoria
        P->>R: findByGenero(categoria)
        R->>DB: SELECT filtrando por genero
        DB-->>R: séries do gênero
        R-->>P: List de Serie
    else Opção 8, poucas temporadas e bem avaliadas
        U->>P: Informa o máximo de temporadas e a avaliação mínima
        P->>R: seriesPorTemporadaEAvaliacao(temporadas, avaliacao)
        R->>DB: Executa a consulta JPQL (@Query)
        DB-->>R: Séries ordenadas por avaliação
        R-->>P: List de Serie
    end

    P-->>U: Exibe as séries formatadas no console
```

### Opções 9, 10 e 11: consultas JPQL sobre os episódios

Essas opções também consultam apenas o banco. As três usam **JPQL** com `JOIN` entre `Serie` e `Episodio`. As opções 10
e 11 primeiro localizam a série pelo título, reaproveitando a consulta da opção 4, e depois passam a entidade `Serie`
como parâmetro.

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant P as Principal
    participant R as SerieRepository
    participant DB as PostgreSQL

    U->>P: Escolhe a opção 9, 10 ou 11

    alt Opção 9, episódios por trecho do nome
        U->>P: Informa parte do nome do episódio
        P->>R: episodiosPorTrecho(trecho)
        R->>DB: SELECT com JOIN entre series e episodios filtrando por titulo
        DB-->>R: Episódios encontrados
        R-->>P: List de Episodio
    else Opção 10, melhores episódios de uma série
        U->>P: Informa o título da série e o tamanho do Top
        P->>R: findByTituloContainingIgnoreCase(nomeSerie)
        R-->>P: Optional de Serie
        P->>R: topEpisodiosPorSerie(serie, top)
        R->>DB: SELECT dos episódios da série ordenados por avaliação com LIMIT
        DB-->>R: Top N episódios
        R-->>P: List de Episodio
    else Opção 11, episódios a partir de uma data
        U->>P: Informa o título da série e o ano
        P->>R: findByTituloContainingIgnoreCase(nomeSerie)
        R-->>P: Optional de Serie
        P->>R: episodiosPorSerieEAno(serie, ano)
        R->>DB: SELECT filtrando YEAR de data_lancamento maior ou igual ao ano
        DB-->>R: Episódios encontrados
        R-->>P: List de Episodio
    end

    P-->>U: Exibe os episódios formatados no console
```

---

## 🗄 Modelo de dados

Relacionamento **1:N** entre `Serie` e `Episodio`: uma série possui vários episódios, e cada episódio pertence a uma série.

```mermaid
erDiagram
    SERIES ||--o{ EPISODIOS : "possui"

    SERIES {
        bigint id PK
        varchar titulo
        smallint total_temporadas
        double avaliacao
        varchar genero "enum Categoria"
        varchar atores
        varchar poster
        varchar sinopse
    }

    EPISODIOS {
        bigint id PK
        smallint temporada
        varchar titulo
        int numero_episodio
        double avaliacao
        date data_lancamento
        bigint serie_id FK
    }
```

### Versionamento do banco com Flyway

O schema **não é mais gerado pelo Hibernate**. Ele é definido por migrations SQL versionadas em
`src/main/resources/db/migration/`, e o Hibernate apenas **valida** se as entidades correspondem ao banco (
`ddl-auto=validate`).

```mermaid
flowchart LR
    A(["▶️ Aplicação inicia"]) --> B["Flyway<br/>consulta flyway_schema_history"]
    B --> C{"Existem migrations<br/>pendentes?"}
    C -->|"Sim"| D["Executa as migrations<br/>em ordem de versão"]
    C -->|"Não"| E["Nada a fazer"]
    D --> F["Hibernate<br/>valida as entidades"]
    E --> F
    F -->|"Entidades batem<br/>com o schema"| G(["📋 Menu do ScreenMatch"])
    F -->|"Divergência"| H(["❌ Falha ao iniciar"])
```

| Regra                                                                 | Motivo                                                       |
|-----------------------------------------------------------------------|--------------------------------------------------------------|
| Nome no padrão `V<versão>__<descrição>.sql` (dois underscores)        | Fora desse padrão o Flyway não reconhece o arquivo           |
| Nunca editar uma migration já aplicada                                | O Flyway guarda o checksum e recusa subir se o arquivo mudar |
| Toda mudança de schema vira uma nova migration (`V2__...`, `V3__...`) | Histórico auditável e reproduzível em qualquer ambiente      |

O histórico de execuções fica na tabela `flyway_schema_history`.

### Categorias (enum `Categoria`)

O gênero retornado pela OMDb vem em inglês e pode conter vários valores (ex.: `"Comedy, Drama"`). O sistema usa o *
*primeiro gênero** e o converte para uma categoria própria. Cada constante guarda **dois nomes**: o da OMDb (usado ao
salvar uma série, via `fromString`) e o **em português** (usado no menu da opção 7, via `fromPortugues`):

<details>
<summary><b>Ver as 28 categorias suportadas</b></summary>

| Enum                | Valor na OMDb | Nome em português (menu) |
|---------------------|---------------|--------------------------|
| `ACAO`              | Action        | Ação                     |
| `ROMANCE`           | Romance       | Romance                  |
| `COMEDIA`           | Comedy        | Comédia                  |
| `DRAMA`             | Drama         | Drama                    |
| `CRIME`             | Crime         | Crime                    |
| `ANIMACAO`          | Animation     | Animação                 |
| `ADULTO`            | Adult         | Adulto                   |
| `AVENTURA`          | Adventure     | Aventura                 |
| `BIOGRAFIA`         | Biography     | Biografia                |
| `DOCUMENTARIO`      | Documentary   | Documentário             |
| `FAMILIA`           | Family        | Família                  |
| `FANTASIA`          | Fantasy       | Fantasia                 |
| `FILME_NOIR`        | Film-Noir     | Filme-Noir               |
| `PROGRAMA_DE_JOGOS` | Game-Show     | Programa-de-jogos        |
| `HISTORIA`          | History       | História                 |
| `TERROR`            | Horror        | Terror                   |
| `MUSICA`            | Music         | Música                   |
| `MUSICAL`           | Musical       | Musical                  |
| `MISTERIO`          | Mystery       | Mistério                 |
| `NOTICIAS`          | News          | Notícias                 |
| `REALITY_TV`        | Reality-TV    | Reality-TV               |
| `FICCAO_CIENTIFICA` | Sci-Fi        | Ficção-Científica        |
| `CURTA`             | Short         | Curta                    |
| `ESPORTE`           | Sport         | Esporte                  |
| `TALK_SHOW`         | Talk-Show     | Talk-Show                |
| `SUSPENSE`          | Thriller      | Suspense                 |
| `GUERRA`            | War           | Guerra                   |
| `FAROESTE`          | Western       | Faroeste                 |

</details>

---

## 📂 Estrutura de pastas

```
ScreenMatch/
├── .mvn/                                      # Maven Wrapper
├── src/
│   ├── main/
│   │   ├── java/br/com/alura/screenmatch/
│   │   │   ├── ScreenmatchApplication.java       # Ponto de entrada Web (API REST)
│   │   │   ├── ScreenmatchApplicationSemWeb.java # Ponto de entrada CLI (sem servidor web)
│   │   │   ├── config/
│   │   │   │   └── CorsConfiguration.java        # Configuração de CORS
│   │   │   ├── controller/
│   │   │   │   └── SerieController.java          # Endpoints REST (/series)
│   │   │   ├── dto/
│   │   │   │   ├── DadosEpisodio.java            # Record de entrada (OMDb)
│   │   │   │   ├── DadosSerie.java               # Record de entrada (OMDb)
│   │   │   │   ├── EpisodioDTO.java              # Record de saída (API REST)
│   │   │   │   ├── SerieDTO.java                 # Record de saída (API REST)
│   │   │   │   └── TemporadaDTO.java             # Record de entrada (OMDb)
│   │   │   ├── model/
│   │   │   │   ├── Categoria.java                # enum
│   │   │   │   ├── Episodio.java                 # @Entity
│   │   │   │   └── Serie.java                    # @Entity
│   │   │   ├── principal/
│   │   │   │   └── Principal.java                # Menu e fluxo de interação CLI
│   │   │   ├── repository/
│   │   │   │   └── SerieRepository.java          # JpaRepository + Derived Queries + JPQL
│   │   │   └── service/
│   │   │       ├── ConsumoApi.java               # Requisições HTTP (OMDb)
│   │   │       ├── ConverteDados.java            # Desserialização JSON
│   │   │       ├── IConverteDados.java           # Contrato (interface)
│   │   │       └── SerieService.java             # Regras de consulta e mapeamento para DTO
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/migration/
│   │           └── V1__screematch_db_flyway.sql  # Schema inicial (Flyway)
│   └── test/
├── .gitignore
├── .env (local)
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

## 🔍 Destaques técnicos

### 1. Consumo da API com `HttpClient`

```java
public String obterDados(String endereco) {
    HttpClient client = HttpClient.newHttpClient();
    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(endereco))
            .build();
    HttpResponse<String> response = null;
    try {
        response = client.send(request, HttpResponse.BodyHandlers.ofString());
    } catch (IOException | InterruptedException e) {
        throw new RuntimeException(e);
    }
    return response.body();
}
```

### 2. Conversão genérica de JSON com Jackson

Uma única interface e um único método convertem **qualquer** DTO, graças aos *generics*:

```java
public interface IConverteDados {
    <T> T obterDados(String json, Class<T> classe);
}
```

```java
DadosSerie dados = conversor.obterDados(json, DadosSerie.class);
TemporadaDTO temporada = conversor.obterDados(json, TemporadaDTO.class);
```

### 3. DTOs imutáveis com `record` (Entrada OMDb vs. Saída REST)

Os *records* de entrada (`DadosSerie`, `DadosEpisodio`, `TemporadaDTO`) traduzem os campos da OMDb via `@JsonAlias`, enquanto `SerieDTO` e `EpisodioDTO` definem o formato limpo devolvido pela API REST:

```java
@JsonIgnoreProperties(ignoreUnknown = true)
public record DadosSerie(@JsonAlias("Title") String titulo,
                         @JsonAlias("totalSeasons") Integer totalTemporadas,
                         @JsonAlias("imdbRating") String avaliacao,
                         @JsonAlias("Genre") String genero,
                         @JsonAlias("Actors") String atores,
                         @JsonAlias("Poster") String poster,
                         @JsonAlias("Plot") String sinopse) {
}

public record SerieDTO(Long id,
                       String titulo,
                       Integer totalTemporadas,
                       Double avaliacao,
                       Categoria genero,
                       String atores,
                       String poster,
                       String sinopse) {
}
```

### 4. Entidades JPA com relacionamento 1:N

```java
@Entity
@Table(name = "series")
public class Serie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(nullable = false)
    private Integer totalTemporadas;

    @Enumerated(EnumType.STRING)
    private Categoria genero;

    @OneToMany(mappedBy = "serie", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Episodio> episodios = new ArrayList<>();

    // ...
}
```

```java
@Entity
@Table(name = "episodios")
public class Episodio {
    // ...
    @ManyToOne
    private Serie serie;
}
```

Com `cascade = CascadeType.ALL`, salvar a série **salva automaticamente todos os seus episódios**. O `setEpisodios` mantém os dois lados do relacionamento consistentes:

```java
public void setEpisodios(List<Episodio> episodios) {
    episodios.forEach(e -> e.setSerie(this));
    this.episodios = episodios;
}
```

### 5. Conversão DTO → Entidade no construtor

O gênero da API é traduzido para o enum, usando apenas o primeiro valor:

```java
public Serie(DadosSerie dadosSerie) {
    this.titulo = dadosSerie.titulo();
    this.totalTemporadas = dadosSerie.totalTemporadas();
    this.avaliacao = OptionalDouble.of(Double.valueOf(dadosSerie.avaliacao())).orElse(0);
    this.genero = Categoria.fromString(dadosSerie.genero().split(",")[0].trim());
    // ...
}
```

### 6. Tratamento de dados inconsistentes nos episódios

A OMDb pode retornar `"N/A"` para nota ou data de lançamento. O construtor de `Episodio` trata esses casos sem interromper a importação:

```java
try {
    this.avaliacao = Double.valueOf(dadosEpisodio.avaliacao());
} catch (NumberFormatException ex) {
    this.avaliacao = 0.0;
}

try {
    this.dataLancamento = LocalDate.parse(dadosEpisodio.dataLancamento());
} catch (DateTimeParseException ex) {
    this.dataLancamento = null;
}
```

### 7. Enum com dois valores associados (OMDb e português)

Cada categoria guarda o nome vindo da OMDb e o nome em português. Dois métodos estáticos fazem a conversão:
`fromString` (ao salvar uma série) e `fromPortugues` (ao buscar pelo menu):

```java
public enum Categoria {
    ACAO("Action", "Ação"),
    ROMANCE("Romance", "Romance"),
    COMEDIA("Comedy", "Comédia"),
    // ... demais gêneros (28 no total)
    FAROESTE("Western", "Faroeste");

    private String categoriaOmdb;
    private String categoriaPortugues;

    Categoria(String categoriaOmdb, String categoriaPortugues) {
        this.categoriaOmdb = categoriaOmdb;
        this.categoriaPortugues = categoriaPortugues;
    }

    public static Categoria fromString(String text) {
        for (Categoria categoria : Categoria.values()) {
            if (categoria.categoriaOmdb.equalsIgnoreCase(text)) {
                return categoria;
            }
        }
        throw new IllegalArgumentException("Nenhuma categoria encontrada para a string fornecida: " + text);
    }

    public static Categoria fromPortugues(String text) {
        for (Categoria categoria : Categoria.values()) {
            if (categoria.categoriaPortugues.equalsIgnoreCase(text)) {
                return categoria;
            }
        }
        throw new IllegalArgumentException("Nenhuma categoria encontrada para a string fornecida: " + text);
    }
}
```

### 8. Streams para transformar as temporadas em episódios

```java
List<Episodio> episodios = temporadas.stream()
        .flatMap(d -> d.episodios().stream()
                .map(e -> new Episodio(d.numero(), e)))
        .collect(Collectors.toList());

serieEncontrada.setEpisodios(episodios);
repositorio.save(serieEncontrada);
```

### 9. Dois pontos de entrada: API REST (Web) e Modo CLI

A aplicação principal sobe o servidor web com Spring Boot, enquanto `ScreenmatchApplicationSemWeb` usa `SpringApplicationBuilder` com `WebApplicationType.NONE` para executar o menu CLI quando for necessário importar novas séries da OMDb:

```java
@SpringBootApplication
public class ScreenmatchApplication {
    public static void main(String[] args) {
        SpringApplication.run(ScreenmatchApplication.class, args);
    }
}
```

```java
public class ScreenmatchApplicationSemWeb {
    public static void main(String[] args) {
        try (var context = new SpringApplicationBuilder(ScreenmatchApplication.class)
                .web(WebApplicationType.NONE)
                .run(args)) {

            var repositorio = context.getBean(SerieRepository.class);
            var apiKey = context.getEnvironment().getProperty("api.key");

            Principal principal = new Principal(repositorio, apiKey);
            principal.exibeMenu();
        }
    }
}
```

### 10. Repository com Spring Data JPA: Derived Queries e JPQL

```java
public interface SerieRepository extends JpaRepository<Serie, Long> {

    Optional<Serie> findByTituloContainingIgnoreCase(String nomeSerie);

    List<Serie> findByAtoresContainingIgnoreCase(String nomeAtor);

    List<Serie> findTop5ByOrderByAvaliacaoDesc();

    List<Serie> findByGenero(Categoria categoria);

    @Query("SELECT s FROM Serie s WHERE s.totalTemporadas <= :totalTemporadas AND s.avaliacao >= :avaliacao ORDER BY avaliacao DESC")
    List<Serie> seriesPorTemporadaEAvaliacao(int totalTemporadas, double avaliacao);

    @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE e.titulo ILIKE %:trechoEpisodio%")
    List<Episodio> episodiosPorTrecho(String trechoEpisodio);

    @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE s.id = :idSerie ORDER BY e.avaliacao DESC LIMIT 5")
    List<Episodio> topEpisodiosPorSerie(Long idSerie);

    @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE s = :serie AND YEAR(e.dataLancamento) >= :anoLancamento ")
    List<Episodio> episodiosPorSerieEAno(Serie serie, int anoLancamento);

    @Query("SELECT s FROM Serie s JOIN s.episodios e GROUP BY s ORDER BY MAX(e.dataLancamento) DESC LIMIT 5")
    List<Serie> encontrarEpisodiosMaisRecentes();

    @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE s.id = :idSerie AND e.temporada = :idTemporada")
    List<Episodio> obterEpisodiosPorTemporada(Long idSerie, Long idTemporada);
}
```

Apenas estendendo `JpaRepository`, o Spring fornece `save`, `findAll`, `findById`, `delete` e outros métodos sem nenhuma
implementação manual.

**Derived queries:** não há SQL nem JPQL escrito à mão. O Spring Data lê o nome do método e monta a consulta sozinho:

| Trecho do nome                 | Significado                                                              |
|--------------------------------|--------------------------------------------------------------------------|
| `findBy`                       | Inicia uma consulta de busca                                             |
| `Titulo` / `Atores` / `Genero` | Campo da entidade `Serie` usado no filtro                                |
| `Containing`                   | O campo **contém** o texto informado (equivalente a um `LIKE '%texto%'`) |
| `IgnoreCase`                   | Ignora diferença entre maiúsculas e minúsculas                           |
| `Top5`                         | Limita o resultado aos 5 primeiros registros                             |
| `OrderByAvaliacaoDesc`         | Ordena pela avaliação, da maior para a menor                             |

Como o campo `atores` guarda o elenco retornado pela OMDb em um único texto (ex.:
`"Emilia Clarke, Peter Dinklage, ..."`), buscar por `"clarke"` ou por `"Emilia Clarke"` encontra a mesma série.

**JPQL com `@Query`:** as consultas das opções 8 a 11 combinam filtros, ordenação, `JOIN` e funções. Em *derived query*,
o nome do método ficaria enorme (por exemplo,
`findByTotalTemporadasLessThanEqualAndAvaliacaoGreaterThanEqualOrderByAvaliacaoDesc`), e consultas que navegam pelo
relacionamento série → episódios dificilmente caberiam em um nome legível. Em JPQL elas ficam explícitas. Elas trabalham
com **entidades e atributos Java** (`Serie s`, `s.episodios`, `e.dataLancamento`), e não com tabelas e colunas, e usam *
*parâmetros nomeados** (`:totalTemporadas`, `:serie`, `:top`...) ligados aos parâmetros do método.

| Método                         | Opção | Recurso em destaque                                                                        |
|--------------------------------|:-----:|--------------------------------------------------------------------------------------------|
| `seriesPorTemporadaEAvaliacao` |   8   | Dois filtros (`<=` e `>=`) combinados com `AND` e `ORDER BY`                               |
| `episodiosPorTrecho`           |   9   | `JOIN s.episodios e` e `ILIKE` para busca parcial sem diferenciar maiúsculas de minúsculas |
| `topEpisodiosPorSerie`         |  10   | Entidade como parâmetro (`s = :serie`), `ORDER BY ... DESC` e `LIMIT :top`                 |
| `episodiosPorSerieEAno`        |  11   | Função `YEAR(e.dataLancamento)` aplicada a um `LocalDate`                                  |

O `FROM Serie s JOIN s.episodios e` percorre o relacionamento `@OneToMany` pelo nome do atributo, sem escrever a
condição `ON`: o Hibernate usa a chave estrangeira `serie_id`. `ILIKE` e `LIMIT` são recursos do **HQL**, a linguagem de
consultas do Hibernate, que estende o JPQL.

| Use                 | Quando                                                                                           |
|---------------------|--------------------------------------------------------------------------------------------------|
| **Derived Query**   | Filtros simples, com nome curto e legível                                                        |
| **JPQL (`@Query`)** | Vários filtros, `JOIN`, funções, ordenação ou regras que deixariam o nome do método longo demais |

O tipo de retorno também faz parte do contrato: `Optional<Serie>` para a busca por título (que pode não encontrar nada),
`List<Serie>` para as buscas de séries e `List<Episodio>` para as de episódios.

### 11. Migrations versionadas com Flyway

```sql
-- V1__screenmatch_db_migration.sql
CREATE TABLE series (
    id               BIGINT GENERATED BY DEFAULT AS IDENTITY,
    titulo           VARCHAR(255) NOT NULL,
    total_temporadas SMALLINT NOT NULL,
    avaliacao        DOUBLE PRECISION,
    genero           VARCHAR(255),
    atores           VARCHAR(255),
    poster           VARCHAR(255),
    sinopse          VARCHAR(255),
    CONSTRAINT pk_series PRIMARY KEY (id)
);
```

Como o schema agora é do Flyway, o Hibernate é configurado só para validar. Quando a entidade usa um tipo diferente do
padrão (aqui, `SMALLINT` no banco para um `Integer` no Java), o mapeamento é explicitado:

```java
@JdbcTypeCode(SqlTypes.SMALLINT)
private Integer totalTemporadas;
```

```properties
spring.jpa.hibernate.ddl-auto=validate
```

Com `validate`, qualquer divergência entre entidade e migration derruba a aplicação na inicialização, o que funciona
como um teste automático de consistência do schema.

### 12. Menu com validação de entrada e saída formatada

O menu lê a opção como texto e converte, tratando entradas inválidas sem encerrar a aplicação. O `switch` usa a sintaxe
moderna com setas:

```java
try {
    opcao = Integer.parseInt(leitura.nextLine());
} catch (NumberFormatException e) {
    System.out.println("Opção inválida! Digite apenas o número correspondente ao menu.\n");
    continue;
}

switch (opcao) {
    case 1 -> buscarSerieWeb();
    case 2 -> buscarEpisodioPorSerie();
    case 3 -> listarSeriesBuscadas();
    // ...
    case 0 -> System.out.println("Saindo...");
    default -> System.out.println("Opção inválida! Escolha um número disponível no menu.\n");
}
```

A saída das séries usa `printf` com *text blocks*, o que deixa o formato legível no código e no console:

```java
series.forEach(s -> System.out.printf(
        """
                Série: %s
                Temporadas: %d
                Avaliação: %.1f ⭐
                Gênero: %s
                -------------------------------%n""",
        s.getTitulo(),
        s.getTotalTemporadas(),
        s.getAvaliacao(),
        s.getGenero()
));
```

### 13. Reaproveitamento da busca por título

As opções 10 e 11 reutilizam `buscarSeriePorTitulo()`. Ela exibe a série e guarda o resultado no campo
`Optional<Serie> serieBusca`, que depois é passado como parâmetro às consultas de episódios:

```java
private void buscarEpisodiosAPartirDe() {

    buscarSeriePorTitulo();

    if (serieBusca.isPresent()) {
        System.out.println("Listar episódios a partir de: ");
        var anoLancamento = leitura.nextInt();
        leitura.nextLine();

        List<Episodio> episodiosAno =
                repositorio.episodiosPorSerieEAno(serieBusca.get(), anoLancamento);
        // ...
    }
}
```

Assim, a regra de "localizar a série" fica em um só lugar, e cada nova opção só precisa tratar da consulta que lhe
interessa.

---

## 🚀 Como executar

### Pré-requisitos

- [JDK 17+](https://adoptium.net/)
- [PostgreSQL](https://www.postgresql.org/download/) instalado e em execução
- Uma chave gratuita da [OMDb API](https://www.omdbapi.com/apikey.aspx)
- Maven (opcional, o projeto inclui o `mvnw`)

### Passo a passo

**1. Clone o repositório**

```bash
git clone https://github.com/IgorPedrol/Screenmatch.git
cd Screenmatch
```

**2. Crie o banco de dados (vazio)**

```sql
CREATE DATABASE screenmatch;
```

> Não é preciso criar as tabelas: o Flyway as cria automaticamente na primeira execução.

**3. Configure o acesso ao banco** em `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/screenmatch
spring.datasource.username=SEU_USUARIO_DO_BANCO
spring.datasource.password=SUA_SENHA_DO_BANCO
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=validate
```

> O Hibernate **não cria mais as tabelas**. Na primeira execução, o Flyway aplica a migration
`V1__screenmatch_db_migration.sql` e cria `series`, `episodios` e a tabela de controle `flyway_schema_history`. O
> Hibernate então valida se as entidades correspondem ao schema.

**4. Informe sua chave da OMDb** pela variável de ambiente `OMDB_API_KEY` (a chave não fica no código):

```bash
# Linux / macOS
export OMDB_API_KEY=sua_chave

# Windows (PowerShell)
$env:OMDB_API_KEY="sua_chave"
```

> No IntelliJ, também é possível definir em **Run → Edit Configurations → Environment variables**.

**5. Execute a aplicação**

- **Modo API REST (padrão):**

```bash
./mvnw spring-boot:run
```

No Windows: `mvnw.cmd spring-boot:run` (ou execute `ScreenmatchApplication` pela IDE). A API ficará disponível em `http://localhost:8080/series`.

- **Modo CLI (para importar séries e episódios da OMDb):** execute a classe `ScreenmatchApplicationSemWeb` diretamente pela IDE.

---

## 💻 Exemplo de uso

```text
 1 - Buscar séries
 2 - Buscar episódios
 3 - Listar séries buscadas
 4 - Buscar série por título
 5 - Buscar séries por ator
 6 - Listar as Top 5 Séries
 7 - Buscar Séries por categoria
 8 - Buscar Séries com poucas temporadas
 9 - Buscar Episódios por trecho
10 - Listar Melhores Episódios de uma Série
11 - Buscar Episódios a partir de uma Data

0 - Sair

1
Digite o nome da série para busca:
Game of Thrones
SerieDTO[titulo=Game of Thrones, totalTemporadas=8, avaliacao=..., genero=Action, Adventure, Drama, ...]

3
-------------------------------
Série: Game of Thrones
Temporadas: 8
Avaliação: 9,2 ⭐
Gênero: ACAO
-------------------------------

2
(lista as séries salvas)
De qual série deseja buscar os episódios?
game
(busca as 8 temporadas na API e salva os episódios)

4
Escolha uma série pelo nome:
game
-------------------------------
Série: Game of Thrones
Temporadas: 8
Avaliação: 9,2 ⭐
Gênero: ACAO
Atores principais: Emilia Clarke, Peter Dinklage, ...
Sinopse: ...
-------------------------------

5
Insira um Ator para buscar suas séries:
Emilia Clarke

Séries em que Emilia Clarke trabalhou:

Série: Game of Thrones
Temporadas: 8
Avaliação: 9,2 ⭐
-------------------------------

6

Top 5 Séries mais bem avaliadas:

(exibe as 5 séries com maior avaliação)

7
Deseja buscar séries de qual categoria/gênero?
Ação

Séries do Gênero: Ação

(exibe as séries do gênero informado)

8

Quer buscar Séries com até quantas temporadas?
5

Deseja ver Séries com avaliação maior que:
8

As Melhores Séries com até 5 temporadas:

(exibe as séries da melhor para a pior avaliação)

9
Qual o nome do episódio para busca?
winter
-------------------------------
Série: Game of Thrones
Temporada: 1
Episódio: 1 - Winter Is Coming
-------------------------------

10
Escolha uma série pelo nome:
game
(exibe os dados da série, como na opção 4)
Qual o tamanho do Top? (Top 5, 10)
5

=== Top 5 episódios de Game of Thrones ===
#1
Temporada: 6
Episódio: 9 - Battle of the Bastards
Avaliação: 9,9 ⭐
-------------------------------
(demais episódios do Top)

11
Escolha uma série pelo nome:
game
(exibe os dados da série, como na opção 4)
Listar episódios a partir de:
2017

=== Episódios de Game of Thrones a partir de: 2017  ===
Temporada: 7
Episódio: 1 - Dragonstone
Lançado em: 2017-07-16
Avaliação: ... ⭐
-------------------------------
(demais episódios lançados a partir do ano informado)
```

*(Saída ilustrativa: os valores variam conforme os dados retornados pela API, e o separador decimal segue a configuração
regional do sistema. As opções 9, 10 e 11 só retornam resultados para séries cujos episódios foram salvos pela opção
2.)*

### Formato das requisições feitas à OMDb API

```http
GET https://www.omdbapi.com/?t=gilmore+girls&apikey=SUA_CHAVE
GET https://www.omdbapi.com/?t=gilmore+girls&season=1&apikey=SUA_CHAVE
```

---

## 🎓 Aprendizados

- **Spring Boot & Spring Web**: criação de API REST (`@RestController`, `@RequestMapping`, `@GetMapping`, `@PathVariable`), camada de serviço (`@Service`), configuração de CORS (`WebMvcConfigurer`), `SpringApplicationBuilder` (`WebApplicationType.NONE`), injeção de dependências com `@Autowired` e configuração via `application.properties`.
- **Maven**: estrutura do `pom.xml`, *starters* do Spring e uso do Maven Wrapper.
- **Requisições HTTP em Java**: `HttpClient`, `HttpRequest`, `HttpResponse` e tratamento de exceções.
- **Jackson**: desserialização de JSON, `@JsonAlias`, `@JsonIgnoreProperties` e métodos genéricos.
- **JPA/Hibernate**: `@Entity`, `@Id`, `@GeneratedValue`, `@Enumerated`, `@OneToMany`/`@ManyToOne`, `mappedBy`, `cascade` e `fetch`.
- **Spring Data JPA**: `JpaRepository`, `save`, `findAll`, **derived queries** (`findBy`, `Containing`, `IgnoreCase`,
  `Top5`, `OrderBy...Desc`) e consultas **JPQL** com `@Query`, parâmetros nomeados, `JOIN` entre entidades, entidade
  como parâmetro, funções (`YEAR`), `ILIKE` e `LIMIT`, com retorno `Optional` e `List`.
- **Flyway**: migrations versionadas (`V1__...sql`), tabela `flyway_schema_history`, regras de imutabilidade e
  integração com o Spring Boot (`flyway-core` e `flyway-database-postgresql`).
- **Hibernate `ddl-auto=validate`**: validar o schema criado por migrations e mapear tipos específicos com
  `@JdbcTypeCode(SqlTypes.SMALLINT)`.
- **PostgreSQL e SQL**: modelagem relacional, chave primária e estrangeira, tipos (`SMALLINT`, `DOUBLE PRECISION`),
  índices e `JOIN` entre tabelas.
- **Java moderno**: `record`, text blocks, *switch expressions*, Streams (`flatMap`, `filter`), `Optional`, `printf` e
  `enum` com múltiplos atributos.
- **Interação com o usuário**: leitura segura com `Scanner.nextLine()` e tratamento de `NumberFormatException` no menu.
- **Arquitetura**: separação em camadas, uso de DTO e organização por responsabilidade.

---

## 🧭 Próximos passos

- [x] Consultas com **Derived Queries**: busca por título, ator, gênero e Top 5
- [x] Consulta com **JPQL** (`@Query`): séries por máximo de temporadas e avaliação mínima
- [x] Versionar o schema do banco com **Flyway**
- [x] Externalizar a chave da API da OMDb (variável de ambiente)
- [ ] Criar a migration `V2` com restrições de unicidade adequadas (série por título e episódio por série, temporada e
  número)
- [x] Consultas **JPQL** com `JOIN` para episódios: por trecho do título, Top N por série e a partir de um ano
- [ ] Tratar entradas inválidas nas opções 7, 8, 10 e 11 (categoria inexistente, valores não numéricos e Top maior que o
  número de episódios salvos)
- [ ] Adicionar e tratar **Exceptions** para consultas mal sucedidas no omdbAPI
- [ ] Usar `findByTituloContainingIgnoreCase` também na opção 2, que hoje filtra a lista de séries em memória
- [ ] Externalizar as credenciais do banco em **variáveis de ambiente**
- [x] Expor os dados via **API REST** com `@RestController`
- [ ] Adicionar **testes unitários** (JUnit 5 e Mockito) *(próximo passo)*
- [ ] Documentar endpoints com **Swagger / OpenAPI**
- [ ] Criar tratamento global de exceções
- [ ] Subir banco e aplicação com **Docker Compose**
- [ ] Configurar **CI** com GitHub Actions

---

## 👨‍💻 Autor

**SEU NOME**

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/igorpedrol)
[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/IgorPedrol)
[![Email](https://img.shields.io/badge/Email-D14836?style=for-the-badge&logo=gmail&logoColor=white)](mailto:igorefpedrol@email.com)

---

<div align="center">

Projeto desenvolvido durante a formação **Java Back End** da **[Alura](https://www.alura.com.br/)** 💙

⭐ Se este projeto te ajudou ou chamou sua atenção, deixe uma estrela no repositório!

</div>
