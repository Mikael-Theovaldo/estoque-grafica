<div align="center">

# 📦 Estoque Gráfica

**Sistema desktop de controle de estoque de materiais gráficos, por pacote.**
Entradas e saídas rastreáveis, saldo exato de pacotes fechados e unidades restantes, relatórios exportáveis e backup pela tela.

<p>
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">
  <img alt="JavaFX 21" src="https://img.shields.io/badge/JavaFX-21-1E88E5?style=for-the-badge&logo=openjdk&logoColor=white">
  <img alt="Hibernate 6" src="https://img.shields.io/badge/Hibernate-6.5-59666C?style=for-the-badge&logo=hibernate&logoColor=white">
  <img alt="PostgreSQL" src="https://img.shields.io/badge/PostgreSQL-14+-4169E1?style=for-the-badge&logo=postgresql&logoColor=white">
  <img alt="Maven" src="https://img.shields.io/badge/Maven-3.9+-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white">
  <img alt="JUnit 5" src="https://img.shields.io/badge/JUnit-5-25A162?style=for-the-badge&logo=junit5&logoColor=white">
</p>

<p>
  <img alt="Plataforma" src="https://img.shields.io/badge/plataforma-Windows-0078D6?style=flat-square&logo=windows&logoColor=white">
  <img alt="Versão" src="https://img.shields.io/badge/vers%C3%A3o-1.1-success?style=flat-square">
  <img alt="Arquitetura" src="https://img.shields.io/badge/arquitetura-MVC-blueviolet?style=flat-square">
  <img alt="Projeto acadêmico" src="https://img.shields.io/badge/projeto-extens%C3%A3o%20UNIFAN-orange?style=flat-square">
</p>

<img src="https://skillicons.dev/icons?i=java,maven,postgres,hibernate,git,github,css,windows" alt="Tecnologias utilizadas">

[Visão geral](#-visão-geral) •
[Funcionalidades](#-funcionalidades) •
[Telas](#-telas-da-interface) •
[Instalação](#-instalação-e-execução) •
[Arquitetura](#-arquitetura) •
[Modelo de domínio](#-modelo-de-domínio) •
[Testes](#-testes) •
[Problemas comuns](#-problemas-comuns)

</div>

---

## 🎯 Visão geral

Em uma gráfica, o material chega em **pacotes fechados** e sai aos poucos, em **unidades avulsas de pacotes abertos**. Controlar só a quantidade total não responde à pergunta do setor: *quantos pacotes lacrados ainda existem e quanto sobra dentro dos abertos?*

O **Estoque Gráfica** modela cada pacote como um objeto com estado e regras próprias, e registra de qual pacote cada unidade saiu. O sistema foi desenvolvido para a **TNG Gráfica Rápida e Copiadora**, como Projeto de Extensão de Programação Orientada a Objetos II (UNIFAN, Engenharia de Software).

| | |
|---|---|
| **Parceiro** | TNG Gráfica Rápida e Copiadora |
| **Curso / disciplina** | Engenharia de Software, 4º período, POO II |
| **Professor** | Daniel Corrêa da Silva |
| **Período** | 23/11/2026 a 04/12/2026 |

---

## ✨ Funcionalidades

| Módulo | O que faz |
|---|---|
| 📊 **Painel** | Indicadores (materiais em estoque, pacotes fechados e abertos), atalhos, relatório de consumo, exportação e backup |
| ➕ **Nova entrada** | Registra o recebimento e gera um registro de pacote para cada pacote recebido, em uma única transação |
| 📤 **Nova saída** | Retira pacotes fechados e/ou unidades de pacotes abertos; recusa a operação, sem alterar nada, se o saldo for insuficiente |
| 📦 **Em estoque** | Saldo por material, detalhe por pacote (#1, #2...), abrir e fechar pacote, ver esgotados |
| 🕘 **Históricos** | Entradas e saídas com pesquisa, filtros, paginação e janela de detalhe |
| 🗂️ **Materiais** | Cadastro, edição, exclusão (sem histórico) ou inativação (com histórico) |
| 📑 **Relatórios** | Consumo por material e período; exportação em **CSV, TXT, PDF e Word (RTF)** |
| 💾 **Backup** | Cópia de segurança pela tela, com `pg_dump` |
| 🪵 **Log** | Erros registrados em `estoque.log` |

---

## 🖼️ Telas da interface

<table>
  <tr>
    <td align="center" width="50%">
      <b>Painel de controle</b><br>
      <sub>Indicadores, atalhos, relatório de consumo, exportação e backup.</sub><br><br>
      <img src="docs/images/Painel.png" alt="Painel de controle" width="440">
    </td>
    <td align="center" width="50%">
      <b>Materiais em estoque</b><br>
      <sub>Saldo por material e tipo, pacotes fechados e abertos, unidades restantes.</sub><br><br>
      <img src="docs/images/Estoque.png" alt="Materiais em estoque" width="440">
    </td>
  </tr>
  <tr>
    <td align="center">
      <b>Nova entrada</b><br>
      <sub>Material, tipo, pacotes, unidades por pacote, data e hora, recebedor, emissor e observações.</sub><br><br>
      <img src="docs/images/Nova_Entrada.png" alt="Nova entrada no estoque" width="440">
    </td>
    <td align="center">
      <b>Histórico de entradas</b><br>
      <sub>Listagem paginada com filtros por material, tipo, recebedor e período.</sub><br><br>
      <img src="docs/images/Historico_Entradas.png" alt="Histórico de entradas" width="440">
    </td>
  </tr>
  <tr>
    <td align="center">
      <b>Nova saída</b><br>
      <sub>Pacotes fechados e/ou unidades de pacote aberto, retirante, emissor e finalidade.</sub><br><br>
      <img src="docs/images/Nova_Saida.png" alt="Nova saída do estoque" width="440">
    </td>
    <td align="center">
      <b>Histórico de saídas</b><br>
      <sub>Listagem paginada com filtros por material, tipo, retirante e período.</sub><br><br>
      <img src="docs/images/Historico_Saidas.png" alt="Histórico de saídas" width="440">
    </td>
  </tr>
</table>

---

## 🚀 Instalação e execução

### Pré-requisitos

| Ferramenta | Versão | Observação |
|---|---|---|
| JDK | 17 ou superior | O `.jar` roda no sistema operacional em que foi gerado |
| Maven | 3.9+ | Necessário para compilar |
| PostgreSQL | 14+ | Em execução na porta 5432 |

### Passo a passo

**1. Criar o banco**

```bash
psql -U postgres -f sql/01_criar_banco.sql
psql -U postgres -d estoque_grafica -f sql/02_esquema.sql
```

> Pelo pgAdmin: crie o banco `estoque_grafica` e execute `02_esquema.sql` na Query Tool.

**2. Atualizar bancos criados por versões anteriores** *(apenas se o banco já existia)*

```bash
psql -U postgres -d estoque_grafica -f sql/03_remover_ferramenta_maquina.sql
```

Execute uma vez em cada banco antigo, inclusive no de teste. O Hibernate com `hbm2ddl=update` não remove colunas existentes, e sem esse script o cadastro de material falha. Não execute em banco com dados sem autorização.

**3. Configurar a conexão**

Copie `database.properties.example` para `database.properties` e ajuste usuário e senha. O arquivo é lido da pasta de onde o programa é executado e **está no `.gitignore`**: nunca envie a senha real ao repositório.

| Variável de ambiente | Chave em `database.properties` | Padrão |
|---|---|---|
| `ESTOQUE_DB_URL` | `db.url` | `jdbc:postgresql://localhost:5432/estoque_grafica` |
| `ESTOQUE_DB_USER` | `db.usuario` | `postgres` |
| `ESTOQUE_DB_PASSWORD` | `db.senha` | *(vazio, defina a sua)* |

**4. Executar**

```bash
mvn javafx:run      # durante o desenvolvimento
mvn package         # gera target/estoque-grafica-1.0.0.jar
```

No Windows, o `executar.bat` compila o `.jar` na primeira vez e abre o sistema.

### Cópia de segurança e restauração

Painel → **Cópia de segurança**. O sistema usa o `pg_dump`, procurado na variável `PG_DUMP`, na instalação padrão do Windows ou no PATH. Para restaurar, crie um banco **vazio** e execute:

```bash
psql -U postgres -d banco_vazio -f estoque-AAAA-MM-DD.sql
```

---

## 🏗️ Arquitetura

O sistema segue **MVC em camadas**. O fluxo é sempre da tela até o banco, e o controller nunca acessa o banco diretamente.

```text
┌──────────────────────┐
│ VISÃO                │   main.fxml + css/style.css
│ (telas JavaFX)       │
└──────────┬───────────┘
           │ eventos
           ▼
┌──────────────────────┐
│ CONTROLLER           │   MainController, Modais, Tabelas, Tarefas
└──────────┬───────────┘
           │ chama
           ▼
┌──────────────────────┐
│ SERVICE              │   validações, transações, backup, exportação
└──────────┬───────────┘
           │ usa
           ▼
┌──────────────────────┐        ┌──────────────────────┐
│ REPOSITORY (JPQL)    │ ─────► │ MODEL                │
│                      │ mapeia │ entidades e regras   │
└──────────┬───────────┘        └──────────────────────┘
           │ JDBC / Hibernate
           ▼
┌──────────────────────┐
│ PostgreSQL           │
└──────────────────────┘
```

### Camadas e pacotes

| Camada | Pacote / recurso | Responsabilidade |
|---|---|---|
| Visão | `main.fxml`, `css/style.css` | Telas e aparência |
| Controle | `controller` | Eventos, leitura dos campos, chamada dos serviços |
| Regras de negócio | `service` | Validações, transações, backup e exportação |
| Persistência | `repository`, `config` | Consultas JPQL e conexão com o banco |
| Modelo | `model` | Entidades e regras de cada objeto |
| Utilitários | `util` | Alertas e formatação de data e hora |
| Inicialização | `application` | `Main` e `Launcher` (necessário para o `.jar` com JavaFX) |

### Estrutura de diretórios

```
estoque-grafica/
├── src/
│   ├── main/
│   │   ├── java/br/com/estoquegrafica/
│   │   │   ├── application/   Main, Launcher
│   │   │   ├── controller/    MainController, Modais, Tabelas, Tarefas
│   │   │   ├── model/         Material, EntradaEstoque, SaidaEstoque, PacoteEstoque,
│   │   │   │                  ItemSaida, EntidadeBase, Movimentacao, enums,
│   │   │   │                  RegraNegocioException
│   │   │   ├── repository/    Repositorio (interface) e repositórios com JPQL
│   │   │   ├── service/       Regras, transações, backup, exportação
│   │   │   ├── config/        DatabaseConfig, JPAUtil
│   │   │   └── util/          AlertUtil, DateTimeUtil
│   │   └── resources/         main.fxml, css/style.css, META-INF/persistence.xml
│   └── test/java/             PacoteEstoqueTest, EstoqueIntegracaoTest
├── sql/                       01_criar_banco, 02_esquema, 03_remover_ferramenta_maquina
├── docs/                      manual do usuário, diagrama de classes, images/
├── database.properties.example
├── executar.bat
└── pom.xml
```

---

## 🧬 Modelo de domínio

![Diagrama de classes do domínio](docs/diagrama_de_classe.png)

Hierarquia de herança:

```text
EntidadeBase (abstrata)              id, versao
├── Material                         nome, nomeChave, tipo, ativo
├── PacoteEstoque                    quantidadeOriginal, quantidadeAtual, status
├── ItemSaida                        unidades, pacotes
└── Movimentacao (abstrata)          material, emissor, dataHora, observacoes,
    │                                chaveOperacao, getResumo()
    ├── EntradaEstoque               quantidadePacotes, unidadesPorPacote, recebedor
    └── SaidaEstoque                 pacotesFechados, unidades, retirante, finalidade
```

Relacionamentos:

| Origem | Cardinalidade | Destino | Significado |
|---|---|---|---|
| `Material` | 1 : N | `PacoteEstoque` | Um material possui vários pacotes |
| `Material` | 1 : N | `Movimentacao` | Um material tem várias entradas e saídas |
| `EntradaEstoque` | 1 : N | `PacoteEstoque` | Uma entrada gera um pacote por pacote recebido |
| `SaidaEstoque` | 1 : N | `ItemSaida` | Uma saída tem vários itens |
| `ItemSaida` | N : 1 | `PacoteEstoque` | Cada item indica de qual pacote saíram as unidades |
| `SaidaEstoque` | N : N | `PacoteEstoque` | Resolvida pela entidade associativa `ItemSaida` |

### Entidades

| Entidade | Papel | Principais atributos |
|---|---|---|
| `Material` | Item controlado | nome, nome-chave único, tipo, ativo |
| `EntradaEstoque` | Chegada de material | pacotes, unidades por pacote, recebedor, emissor, data e hora |
| `PacoteEstoque` | Pacote físico | quantidade original e atual, status (`FECHADO`, `ABERTO`, `ESGOTADO`) |
| `SaidaEstoque` | Retirada | pacotes fechados, unidades, retirante, finalidade, situação |
| `ItemSaida` | Associativa saída ↔ pacote (N:N) | pacote, unidades e pacotes retirados |

### Ciclo de vida do pacote

```text
 entrada ──► FECHADO ──── abrir() ───► ABERTO ──── saldo = 0 ───► ESGOTADO
                ▲                         │  ▲                        ▲
                └─ fechar() ──────────────┘  └─ retirarUnidades(n)    │
                  (só se nada foi retirado)    (continua aberto)      │
 FECHADO ─ baixarFechado() ───────────────────────────────────────────┘
```

| Operação | De | Para | Condição |
|---|---|---|---|
| `abrir()` | `FECHADO` | `ABERTO` | Somente pacote fechado |
| `fechar()` | `ABERTO` | `FECHADO` | Nenhuma unidade foi retirada |
| `retirarUnidades(n)` | `ABERTO` | `ABERTO` ou `ESGOTADO` | n maior que 0 e menor ou igual ao saldo; vira `ESGOTADO` quando o saldo chega a zero |
| `baixarFechado()` | `FECHADO` | `ESGOTADO` | Retira o pacote lacrado inteiro |

### Consultas JPQL de relatório

| Consulta | Repositório | Uso |
|---|---|---|
| `posicaoEstoque` | `MaterialRepository` | Posição de estoque por material |
| `consumoPorMaterial` | `SaidaRepository` | Consumo por material em um período |
| `entradasPorMaterial` | `EntradaRepository` | Recebimentos por material em um período |

---

## 🛡️ Regras de negócio e integridade

| Tema | Como o sistema garante |
|---|---|
| **Saldo insuficiente** | A saída verifica o saldo e é recusada sem alterar nada |
| **Ordem de consumo** | Pacotes fechados saem do mais antigo para o mais novo |
| **Concorrência** | Bloqueio pessimista (`PESSIMISTIC_WRITE`) no material e depois nos pacotes, sempre nessa ordem, para evitar deadlock |
| **Duplicidade** | Cada formulário gera uma chave única (UUID), validada no serviço e com `UNIQUE` no banco |
| **Transações** | `JPAUtil.emTransacao` confirma ou desfaz tudo; qualquer erro faz rollback |
| **Banco como 2ª camada** | `CHECK` de saldo e status, `UNIQUE` e chaves estrangeiras em `sql/02_esquema.sql` |
| **Histórico permanente** | Movimentações não são excluídas; material com histórico é apenas inativado |
| **Edição concorrente** | Bloqueio otimista por versão (`@Version`) |
| **Mensagens ao usuário** | `RegraNegocioException` leva mensagem clara direto à tela |
| **Tela fluida** | Acesso ao banco em thread separada (`Tarefas`) |

---

## 🧰 Tecnologias

| Tecnologia | Versão | Uso |
|---|---|---|
| ☕ Java | 17+ | Linguagem |
| 🎨 JavaFX | 21 | Interface (FXML e CSS) |
| 🧩 JPA / Hibernate | 6.5 | Mapeamento objeto-relacional e JPQL |
| 🐘 PostgreSQL | 14+ | Banco de dados local |
| 📦 Maven | 3.9+ | Build e `.jar` único (plugin Shade) |
| ✅ JUnit | 5 | Testes unitários e de integração |
| 🪵 SLF4J (`slf4j-jdk14`) | — | Log em `estoque.log` |
| 🌿 Git / GitHub | — | Versionamento |

---

## 🧪 Testes

```bash
mvn test
```

Para incluir os testes com banco, use um banco **separado** (eles gravam dados de teste):

```bash
psql -U postgres -c "CREATE DATABASE estoque_teste"
# Windows (PowerShell):  $env:ESTOQUE_TESTE_DB_URL="jdbc:postgresql://localhost:5432/estoque_teste"
# Linux/macOS:           export ESTOQUE_TESTE_DB_URL=jdbc:postgresql://localhost:5432/estoque_teste
mvn test
```

| Suíte | Testes | Banco | Cobertura |
|---|---|---|---|
| `PacoteEstoqueTest` | 4 | Não | Estado inicial, retirada de pacote fechado, retirada parcial e esgotamento, desfazer abertura |
| `EstoqueIntegracaoTest` | 6 | PostgreSQL separado | Exemplo da especificação (10 pacotes de 100, 2 abertos, retirada de 30), recusa de excesso, saída mista e históricos, operação duplicada, concorrência, CRUD de material |

Resultado esperado: **10 testes executados, nenhum ignorado.**

### Estado da verificação

| Item | Situação |
|---|---|
| Execução do sistema contra PostgreSQL local | ✅ Executado (evidência em `estoque.log` e nas capturas de tela) |
| `PacoteEstoqueTest` (4 testes) | ✅ Regras do pacote verificadas sem banco |
| `sql/02_esquema.sql` e restrições no PostgreSQL 16 | ✅ Verificado |
| `EstoqueIntegracaoTest` (6 testes) | ⏳ Executar e registrar o resultado |
| Backup com `pg_dump` pela tela | ⏳ Confirmar no computador do parceiro |

---

## 🔒 Segurança e LGPD

- Só são coletados **nomes** de recebedor, emissor e retirante.
- Nenhum dado real do parceiro fica no repositório.
- A senha do banco **não** tem valor padrão no código: use `database.properties` (no `.gitignore`) ou variáveis de ambiente.
- Se uma senha já foi enviada ao Git em algum momento, **troque-a**: ela permanece no histórico dos commits.

---

## ✅ Requisitos da disciplina (POO II)

| Requisito | Onde |
|---|---|
| Encapsulamento, herança, polimorfismo | `EntidadeBase` → `Movimentacao` → entrada/saída (`getResumo`); interface `Repositorio` |
| Camadas MVC | `model`, `repository`, `service`, `controller` + FXML |
| 4+ entidades, 1:N e N:N | 5 entidades; `Material` 1:N pacotes; saída N:N pacote via `ItemSaida` |
| CRUD completo | Cadastro de materiais (movimentações são permanentes por regra) |
| 2+ consultas JPQL de relatório | `posicaoEstoque`, `consumoPorMaterial` e `entradasPorMaterial` |
| Banco local, executável e backup | PostgreSQL, `executar.bat`, `BackupService` |
| LGPD | Dados mínimos; senha fora do Git |

> A proposta cita H2/SQLite **ou banco local**; foi usado PostgreSQL local.

---

## 🩺 Problemas comuns

| Sintoma | Causa provável | Solução |
|---|---|---|
| Falha de autenticação ao abrir | `database.properties` ausente ou com senha errada | Copie `database.properties.example`, ajuste usuário e senha |
| Cadastro de material falha com *valor nulo na coluna `ferramenta_maquina`* | Banco criado por versão anterior | Execute `sql/03_remover_ferramenta_maquina.sql` |
| Cópia de segurança não encontra o `pg_dump` | PostgreSQL fora do local padrão | Defina a variável `PG_DUMP` ou inclua o `bin` do PostgreSQL no PATH |
| `executar.bat` não abre o sistema | Java abaixo da versão 17 ou Maven ausente | Instale JDK 17+ e Maven 3.9+ |
| Testes com banco são ignorados | `ESTOQUE_TESTE_DB_URL` não definida | Defina a variável apontando para um banco **separado** |

---

## ⚠️ Decisões e limitações

- Quantidades são inteiras. Para bobinas, escolha uma unidade (por exemplo, cm de comprimento). Medidas como `60x40` vão em Observações.
- Um pacote aberto só volta a fechado se nada foi retirado dele.
- Movimentações não podem ser editadas nem estornadas; um erro de digitação na entrada ainda não tem tela de correção.
- Marcar um pacote como aberto ou fechado altera o estado, mas não gera registro no histórico.
- A listagem **Em estoque** mostra o saldo por material; o recebedor e a data de recebimento ficam no detalhe de cada entrada e pacote.
- O formato «Word» da exportação é gerado como **RTF**, que o Microsoft Word abre normalmente.
- Não há login de usuários.

## 🗺️ Roadmap

- [ ] Estorno e correção de movimentações, com justificativa
- [ ] Trilha de auditoria para abertura e fechamento de pacotes
- [ ] Perfis de usuário e login
- [ ] Backup agendado
- [ ] Exportação `.docx` nativa
- [ ] Instalador que dispense configurar Java e PostgreSQL manualmente
- [ ] Implantação e oficina de capacitação na TNG Gráfica Rápida e Copiadora

---

## 📚 Documentação

| Documento | Descrição |
|---|---|
| [`docs/manual_do_usuario.md`](docs/manual_do_usuario.md) | Manual do usuário |
| [`docs/diagrama_de_classe.png`](docs/diagrama_de_classe.png) | Diagrama de classes |
| [`docs/diagrama_de_classes.mmd`](docs/diagrama_de_classes.mmd) | Diagrama de classes (fonte Mermaid) |
| [`sql/`](sql/) | Scripts de criação e atualização do banco |

## 👥 Equipe

| Integrante | Curso |
|---|---|
| João Paulo Borges Lima | Engenharia de Software |
| Victor Hugo Alves Vaz | Engenharia de Software |
| Thiago da Silva Monteiro | Engenharia de Software |
| Mikael Theovaldo Silva Carvalho | Engenharia de Software |

**Orientação:** Prof. Daniel Corrêa da Silva · **Instituição:** Centro Universitário Alfredo Nasser (UNIFAN)

---

<div align="center">
<sub>Projeto de Extensão — Software para a Comunidade · UNIFAN · 2026</sub>
</div>
