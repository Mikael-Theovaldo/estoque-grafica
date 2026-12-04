# Estoque Gráfica

Sistema desktop de controle de estoque de materiais gráficos: Java 17+, JavaFX 21, um único FXML,
JPA/Hibernate 6, PostgreSQL local e Maven.

## Estado da verificação (leia primeiro)

O ambiente em que o código foi escrito **não tinha acesso ao Maven Central**. Por isso:

| Item | Situação |
|---|---|
| Build com Maven e dependências reais | **Não executado** |
| Persistência com Hibernate, consultas JPQL, transações e bloqueios | **Não executado** |
| `EstoqueIntegracaoTest` (6 testes) | **Escrito, não executado** |
| Backup com `pg_dump` pela tela | **Não executado** |
| Compilação dos tipos (JavaFX 11 real e substitutos mínimos da API JPA) | OK |
| `PacoteEstoqueTest` (4 testes das regras do pacote) | OK |
| `sql/02_esquema.sql` e restrições, no PostgreSQL 16 | OK |
| Telas e janelas de detalhe abertas com serviços falsos, no Linux e JavaFX 11 | OK |

Rode os passos abaixo antes de apresentar ao parceiro.

## 1. Pré-requisitos
- JDK 17 ou superior
- Maven 3.9+
- PostgreSQL 14+ em execução (porta 5432)

## 2. Criar o banco
```
psql -U postgres -f sql/01_criar_banco.sql
psql -U postgres -d estoque_grafica -f sql/02_esquema.sql
```
Pelo pgAdmin: crie o banco `estoque_grafica` e execute `02_esquema.sql` na Query Tool.

### Atualizar bancos já criados

Em todo banco já criado, inclusive o banco de teste, execute `sql/03_remover_ferramenta_maquina.sql` uma vez:

```sql
psql -U postgres -d estoque_grafica -f sql/03_remover_ferramenta_maquina.sql
```

Para o banco de teste, repita a execução substituindo `estoque_grafica` pelo nome do banco de teste. Não recrie tabelas nem execute em banco com dados sem autorização; o Hibernate com `hbm2ddl=update` não remove colunas existentes.

## 3. Configurar a conexão
Copie `database.properties.example` para `database.properties` e ajuste usuário e senha.
Alternativa: variáveis `ESTOQUE_DB_URL`, `ESTOQUE_DB_USER`, `ESTOQUE_DB_PASSWORD`.
O arquivo é lido da pasta de onde o programa é executado.

## 4. Testar
```
mvn test
```
Para incluir os testes com banco, use um banco **separado** (eles gravam dados de teste):
```
psql -U postgres -c "CREATE DATABASE estoque_teste"
# Windows (PowerShell):  $env:ESTOQUE_TESTE_DB_URL="jdbc:postgresql://localhost:5432/estoque_teste"
# Linux/macOS:           export ESTOQUE_TESTE_DB_URL=jdbc:postgresql://localhost:5432/estoque_teste
mvn test
```
O resultado esperado é 10 testes executados, nenhum ignorado.

## 5. Executar
```
mvn javafx:run          # durante o desenvolvimento
mvn package             # gera target/estoque-grafica-1.0.0.jar
```
No Windows, `executar.bat` compila (na primeira vez) e abre o sistema. O `.jar` serve para o mesmo
sistema operacional em que foi gerado e exige Java e PostgreSQL no computador do parceiro.

## 6. Cópia de segurança
Painel → **Cópia de segurança**. Usa o `pg_dump` (procurado na instalação padrão do Windows, no PATH
ou na variável `PG_DUMP`). Para restaurar, crie um banco **vazio** e execute:
`psql -U postgres -d banco_vazio -f estoque-AAAA-MM-DD.sql`

## Estrutura
```
src/main/java/br/com/estoquegrafica/
  application/  Main, Launcher
  controller/   MainController, Modais, Tabelas, Tarefas
  model/        Material, EntradaEstoque, SaidaEstoque, PacoteEstoque, ItemSaida,
                EntidadeBase, Movimentacao, enums, RegraNegocioException
  repository/   Repositorio (interface), repositórios, consultas JPQL
  service/      regras, transações, backup
  config/       DatabaseConfig, JPAUtil
  util/         AlertUtil, DateTimeUtil
src/main/resources/  main.fxml (único), css/style.css, META-INF/persistence.xml
src/test/java/       testes
sql/  docs/
```

## Funcionalidades
Painel com indicadores; entrada com um registro por pacote; históricos com pesquisa, filtros,
paginação e detalhes; estoque com abrir/fechar pacote individual; saída de pacotes fechados e/ou
unidades de pacotes abertos; cadastro, edição e exclusão/inativação de materiais; relatório de
consumo por período; cópia de segurança; log em `estoque.log`.

## Telas da interface

### Painel de controle
Indicadores de materiais em estoque, pacotes fechados e abertos, atalhos rápidos, relatório de consumo por período, exportação e cópia de segurança.

![Painel de controle](docs/images/Painel.png)

### Materiais em estoque
Consulta de saldo por material e tipo, com visualização de pacotes fechados, pacotes abertos, unidades restantes e cadastro de novo material.

![Materiais em estoque](docs/images/Estoque.png)

### Nova entrada no estoque
Registro de entradas com material, tipo, pacotes recebidos, unidades por pacote, data/hora, recebedor, emissor e observações.

![Nova entrada no estoque](docs/images/Nova_Entrada.png)

### Histórico de entradas
Listagem paginada das entradas registradas com filtros por nome do material, tipo, recebedor e intervalo de datas.

![Histórico de entradas](docs/images/Historico_Entradas.png)

### Nova saída do estoque
Saída de pacotes fechados e/ou unidades de pacotes abertos, seleção de pacote aberto, retirante, emissor, finalidade e observações.

![Nova saída do estoque](docs/images/Nova_Saida.png)

### Histórico de saídas
Listagem paginada das saídas registradas com filtros por material, tipo, retirante e período.

![Histórico de saídas](docs/images/Historico_Saidas.png)

## Requisitos da disciplina (POO II)
| Requisito | Onde |
|---|---|
| Encapsulamento, herança, polimorfismo | `EntidadeBase` → `Movimentacao` → entrada/saída (`getResumo`); interface `Repositorio` |
| Camadas MVC | pacotes `model`, `repository`, `service`, `controller` + FXML |
| 4+ entidades, 1:N e N:N | 5 entidades; `Material` 1:N pacotes; saída N:N pacote via `ItemSaida` |
| CRUD completo | cadastro de materiais (movimentações são permanentes por regra) |
| 2+ consultas JPQL de relatório | `MaterialRepository.posicaoEstoque`, `SaidaRepository.consumoPorMaterial` |
| Banco local, executável, backup | PostgreSQL, `executar.bat`, `BackupService` |
| LGPD | só nomes de recebedor, emissor e retirante; senha fora do Git |

Obs.: a proposta cita H2/SQLite **ou banco local**; foi usado PostgreSQL local, conforme a especificação.

## Decisões e limitações
- Quantidades são inteiras. Bobinas: escolha uma unidade (ex.: cm de comprimento). Medidas como
  `60x40` (protótipo) vão em Observações.
- "Observações" é obrigatória na saída (a especificação a lista entre os campos obrigatórios).
- Um pacote aberto só volta a fechado se nada foi retirado dele.
- Pacotes fechados saem do mais antigo para o mais novo.
- Movimentações não podem ser editadas nem estornadas. Um erro de digitação na entrada ainda não
  tem tela de correção.
- Marcar um pacote como aberto/fechado altera o estado, mas não gera registro no histórico.
- Não há login de usuários.
