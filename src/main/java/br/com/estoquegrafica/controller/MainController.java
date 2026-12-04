package br.com.estoquegrafica.controller;

import br.com.estoquegrafica.model.*;
import br.com.estoquegrafica.repository.*;
import br.com.estoquegrafica.service.*;
import br.com.estoquegrafica.util.AlertUtil;
import br.com.estoquegrafica.util.DateTimeUtil;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class MainController {
    private static final int TAMANHO_PAGINA = 25;
    private static final String TODOS = "Todos os tipos";

    private final MaterialService materialService = new MaterialService();
    private final EntradaService entradaService = new EntradaService();
    private final SaidaService saidaService = new SaidaService();
    private final EstoqueService estoqueService = new EstoqueService();
    private final BackupService backupService = new BackupService();

    // navegação
    @FXML private Label tituloTela;
    @FXML private Node telaPainel, telaEntrada, telaHistEntrada, telaEstoque, telaSaida, telaHistSaida;
    @FXML private Button menuPainel, menuEntrada, menuHistEntrada, menuEstoque, menuSaida, menuHistSaida;

    // painel
    @FXML private Label indMateriais, indFechados, indAbertos;
    @FXML private TextField relDe, relAte;
    @FXML private ComboBox<String> relTipo, relFormato;
    @FXML private TableView<RelatorioGeral> tabelaConsumo;

    // entrada
    @FXML private Node formEntrada, formSaida;
    @FXML private ComboBox<String> entMaterial, entTipo;
    @FXML private TextField entPacotes, entUnidades, entData, entHora, entRecebedor, entEmissor;
    @FXML private TextArea entObs;

    // saída
    @FXML private ComboBox<Material> saiMaterial;
    @FXML private ComboBox<PacoteEstoque> saiPacoteAberto;
    @FXML private TextField saiTipo, saiPacotes, saiUnidades, saiData, saiHora, saiRetirante, saiEmissor;
    @FXML private CheckBox saiFechado, saiAberto;
    @FXML private Label saiDisponivel;
    @FXML private TextArea saiFinalidade, saiObs;

    // histórico de entradas
    @FXML private TextField heNome;
    @FXML private ComboBox<String> heTipo;
    @FXML private DatePicker heDe, heAte;
    @FXML private TableView<EntradaEstoque> tabelaEntradas;
    @FXML private Label hePagina;
    @FXML private Button heAnterior, heProxima;

    // estoque
    @FXML private TextField esNome;
    @FXML private ComboBox<String> esTipo;
    @FXML private CheckBox esZerados;
    @FXML private TableView<LinhaEstoque> tabelaEstoque;
    @FXML private Label esPagina;
    @FXML private Button esAnterior, esProxima;

    // histórico de saídas
    @FXML private TextField hsNome, hsRetirante;
    @FXML private ComboBox<String> hsTipo;
    @FXML private DatePicker hsDe, hsAte;
    @FXML private TableView<SaidaEstoque> tabelaSaidas;
    @FXML private Label hsPagina;
    @FXML private Button hsAnterior, hsProxima;

    private int paginaEntradas, paginaEstoque, paginaSaidas;
    private String chaveEntrada = UUID.randomUUID().toString();
    private List<String> cabecalhoRelatorio = List.of();
    private List<List<String>> linhasRelatorio = List.of();
    private String chaveSaida = UUID.randomUUID().toString();

    @FXML
    private void initialize() {
        configurarTabelas();
        configurarFormularios();
        relTipo.getItems().setAll("Todos", "Saídas", "Entradas");
        relTipo.setValue("Saídas");
        relFormato.getItems().setAll("CSV", "TXT", "PDF", "Word");
        relFormato.setValue("CSV");
        relDe.setText(DateTimeUtil.DATA.format(LocalDate.now().withDayOfMonth(1)));
        relAte.setText(DateTimeUtil.DATA.format(LocalDate.now()));
        limparEntrada();
        limparSaida();
        abrirPainel();
    }

    // ------------------------------------------------------------------ navegação

    private void mostrar(Node tela, Button menu, String titulo) {
        for (Node n : List.of(telaPainel, telaEntrada, telaHistEntrada, telaEstoque, telaSaida, telaHistSaida)) {
            n.setVisible(n == tela);
            n.setManaged(n == tela);
        }
        for (Button b : List.of(menuPainel, menuEntrada, menuHistEntrada, menuEstoque, menuSaida, menuHistSaida)) {
            b.getStyleClass().remove("ativo");
        }
        menu.getStyleClass().add("ativo");
        tituloTela.setText(titulo);
    }

    @FXML private void abrirPainel() {
        mostrar(telaPainel, menuPainel, "Painel de controle");
        Tarefas.executar(null, estoqueService::indicadores, i -> {
            indMateriais.setText(String.valueOf(i.materiais()));
            indFechados.setText(String.valueOf(i.pacotesFechados()));
            indAbertos.setText(String.valueOf(i.pacotesAbertos()));
        });
    }

    @FXML private void abrirEntrada() {
        mostrar(telaEntrada, menuEntrada, "Nova entrada no estoque");
        Tarefas.executar(formEntrada, () -> List.of(
                materialService.ativos().stream().map(Material::getNome).toList(),
                materialService.tipos()), listas -> {
            String nome = entMaterial.getEditor().getText();
            String tipo = entTipo.getEditor().getText();
            entMaterial.getItems().setAll(listas.get(0));
            entTipo.getItems().setAll(listas.get(1));
            entMaterial.getEditor().setText(nome);
            entTipo.getEditor().setText(tipo);
        });
    }

    @FXML private void abrirHistEntrada() {
        mostrar(telaHistEntrada, menuHistEntrada, "Histórico de entradas");
        carregarTipos(heTipo);
        carregarEntradas();
    }

    @FXML private void abrirEstoque() {
        mostrar(telaEstoque, menuEstoque, "Materiais em estoque");
        carregarTipos(esTipo);
        carregarEstoque();
    }

    @FXML private void abrirSaida() {
        mostrar(telaSaida, menuSaida, "Nova saída do estoque");
        Tarefas.executar(formSaida, materialService::comEstoque, lista -> {
            Material atual = saiMaterial.getValue();
            saiMaterial.getItems().setAll(lista);
            saiMaterial.setValue(atual == null ? null : lista.stream()
                    .filter(m -> m.getId().equals(atual.getId())).findFirst().orElse(null));
            carregarDisponibilidade();
        });
    }

    @FXML private void abrirHistSaida() {
        mostrar(telaHistSaida, menuHistSaida, "Histórico de saídas");
        carregarTipos(hsTipo);
        carregarSaidas();
    }

    private void carregarTipos(ComboBox<String> combo) {
        Tarefas.executar(null, materialService::tipos, tipos -> {
            String atual = combo.getValue();
            combo.getItems().setAll(TODOS);
            combo.getItems().addAll(tipos);
            combo.setValue(atual != null && combo.getItems().contains(atual) ? atual : TODOS);
        });
    }

    private static String tipoDe(ComboBox<String> combo) {
        return TODOS.equals(combo.getValue()) ? null : combo.getValue();
    }

    // ------------------------------------------------------------------ configuração

    private void configurarTabelas() {
        Tabelas.preparar(tabelaEntradas, "Nenhuma entrada encontrada.");
        tabelaEntradas.getColumns().setAll(List.of(
                Tabelas.coluna("Material", 240, e -> e.getMaterial().getNome()),
                Tabelas.coluna("Tipo", 140, e -> e.getMaterial().getTipo()),
                Tabelas.coluna("Qtd. pacotes", 100, EntradaEstoque::getQuantidadePacotes),
                Tabelas.coluna("Recebedor", 160, EntradaEstoque::getRecebedor),
                Tabelas.coluna("Data e hora", 140, e -> DateTimeUtil.formatar(e.getDataHora()))));
        Tabelas.aoAbrir(tabelaEntradas, this::detalharEntrada);

        Tabelas.preparar(tabelaEstoque, "Nenhum material em estoque.");
        tabelaEstoque.getColumns().setAll(List.of(
                Tabelas.coluna("Material", 240, LinhaEstoque::material),
                Tabelas.coluna("Tipo", 140, LinhaEstoque::tipo),
                Tabelas.coluna("Pacotes fechados", 120, LinhaEstoque::fechados),
                Tabelas.coluna("Pacotes abertos", 120, l -> l.abertos() == null ? 0 : l.abertos()),
                Tabelas.coluna("Unidades restantes", 130, LinhaEstoque::unidadesTotais)));
        Tabelas.aoAbrir(tabelaEstoque, l -> detalharMaterial(l.materialId()));

        Tabelas.preparar(tabelaSaidas, "Nenhuma saída encontrada.");
        tabelaSaidas.getColumns().setAll(List.of(
                Tabelas.coluna("Material", 220, s -> s.getMaterial().getNome()),
                Tabelas.coluna("Tipo", 120, s -> s.getMaterial().getTipo()),
                Tabelas.coluna("Qtd. pacotes", 100, SaidaEstoque::getQuantidadePacotesFechadosRetirados),
                Tabelas.coluna("Unidades", 90, SaidaEstoque::getQuantidadeUnidadesRetiradas),
                Tabelas.coluna("Retirante", 140, SaidaEstoque::getRetirante),
                Tabelas.coluna("Situação", 120, SaidaEstoque::getSituacaoPacote),
                Tabelas.coluna("Data e hora", 140, s -> DateTimeUtil.formatar(s.getDataHora()))));
        Tabelas.aoAbrir(tabelaSaidas, this::detalharSaida);

        Tabelas.preparar(tabelaConsumo, "Clique em \"Gerar relatório\".");
        tabelaConsumo.getColumns().setAll(List.of(
                Tabelas.coluna("Material", 240, RelatorioGeral::material),
                Tabelas.coluna("Tipo", 140, RelatorioGeral::tipo),
                Tabelas.coluna("Entradas", 90, RelatorioGeral::entradas),
                Tabelas.coluna("Saídas", 90, RelatorioGeral::saidas),
                Tabelas.coluna("Pac. recebidos", 130, RelatorioGeral::pacotesRecebidos),
                Tabelas.coluna("Un. recebidas", 130, RelatorioGeral::unidadesRecebidas),
                Tabelas.coluna("Pac. retirados", 130, RelatorioGeral::pacotesRetirados),
                Tabelas.coluna("Un. retiradas", 130, RelatorioGeral::unidadesRetiradas)));
    }

    private void configurarFormularios() {
        for (TextField campo : List.of(entPacotes, entUnidades, saiPacotes, saiUnidades)) {
            campo.setTextFormatter(new TextFormatter<>(c ->
                    c.getControlNewText().matches("\\d{0,8}") ? c : null));
        }
        // material já cadastrado: preenche e trava o tipo
        entMaterial.getEditor().textProperty().addListener((o, antes, nome) -> {
            boolean existente = nome != null && entMaterial.getItems().stream()
                    .anyMatch(n -> Material.chaveDe(n).equals(Material.chaveDe(nome)));
            entTipo.setDisable(existente);
            if (existente) {
                Tarefas.executar(null, () -> materialService.porNome(nome), achado -> achado.ifPresent(m -> {
                    entTipo.getEditor().setText(m.getTipo());
                }));
            }
        });
        saiMaterial.valueProperty().addListener((o, antes, m) -> {
            saiTipo.setText(m == null ? "" : m.getTipo());
            carregarDisponibilidade();
        });
        saiPacotes.disableProperty().bind(saiFechado.selectedProperty().not());
        saiUnidades.disableProperty().bind(saiAberto.selectedProperty().not());
        saiPacoteAberto.disableProperty().bind(saiAberto.selectedProperty().not());
        saiPacoteAberto.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(PacoteEstoque p) {
                return p == null ? "Automático (mais antigo primeiro)"
                        : "Pacote #" + p.getId() + " — restam " + p.getQuantidadeAtual();
            }
            @Override public PacoteEstoque fromString(String s) { return null; }
        });
    }

    // ------------------------------------------------------------------ entrada

    @FXML private void confirmarEntrada() {
        try {
            NovaEntrada dados = new NovaEntrada(entMaterial.getEditor().getText(), entTipo.getEditor().getText(),
                    numero(entPacotes, "Pacotes"), numero(entUnidades, "Unidades por pacote"),
                    DateTimeUtil.combinar(entData.getText(), entHora.getText()), entRecebedor.getText(),
                    entEmissor.getText(), entObs.getText(), chaveEntrada);
            Tarefas.executar(formEntrada, () -> entradaService.registrar(dados), entrada -> {
                limparEntrada();
                abrirEntrada();
                AlertUtil.sucesso("Entrada registrada: " + entrada.getResumo() + ".");
            });
        } catch (RegraNegocioException e) {
            AlertUtil.erro(e);
        }
    }

    @FXML private void limparEntrada() {
        entMaterial.setValue(null);
        entMaterial.getEditor().clear();
        entTipo.setValue(null);
        entTipo.getEditor().clear();
        for (TextInputControl c : List.of(entPacotes, entUnidades, entRecebedor, entEmissor, entObs)) {
            c.clear();
        }
        agora(entData, entHora);
        chaveEntrada = UUID.randomUUID().toString();
    }

    // ------------------------------------------------------------------ saída

    private void carregarDisponibilidade() {
        Material m = saiMaterial.getValue();
        saiPacoteAberto.getItems().clear();
        saiPacoteAberto.setValue(null);
        if (m == null) {
            saiDisponivel.setText("Selecione um material para ver o saldo.");
            return;
        }
        Tarefas.executar(null, () -> {
            Disponibilidade d = estoqueService.disponibilidade(m.getId());
            return java.util.Map.entry(d, estoqueService.pacotesAbertos(m.getId()));
        }, r -> {
            if (saiMaterial.getValue() != m) {
                return; // o usuário já escolheu outro material
            }
            Disponibilidade d = r.getKey();
            saiDisponivel.setText("Disponível: " + d.pacotesFechados() + " pacote(s) fechado(s), "
                    + d.pacotesAbertos() + " aberto(s) com " + d.unidadesEmAbertos() + " unidade(s).");
            saiPacoteAberto.getItems().add(null);
            saiPacoteAberto.getItems().addAll(r.getValue());
        });
    }

    @FXML private void confirmarSaida() {
        try {
            if (saiMaterial.getValue() == null) {
                throw new RegraNegocioException("Selecione um material.");
            }
            if (!saiFechado.isSelected() && !saiAberto.isSelected()) {
                throw new RegraNegocioException("Marque se a retirada é de pacote fechado, aberto ou ambos.");
            }
            int pacotes = saiFechado.isSelected() ? numero(saiPacotes, "Pacotes") : 0;
            int unidades = saiAberto.isSelected() ? numero(saiUnidades, "Unidades") : 0;
            PacoteEstoque escolhido = saiAberto.isSelected() ? saiPacoteAberto.getValue() : null;
            String textoData = saiData.getText() == null ? "" : saiData.getText().trim();
            String textoHora = saiHora.getText() == null ? "" : saiHora.getText().trim();
            if (textoData.isBlank() != textoHora.isBlank()) {
                throw new RegraNegocioException("Informe data e hora juntos, ou deixe ambos em branco.");
            }
            LocalDateTime dataHora = textoData.isBlank() ? null
                    : DateTimeUtil.combinar(textoData, textoHora);
            NovaSaida dados = new NovaSaida(saiMaterial.getValue().getId(), pacotes, unidades,
                    escolhido == null ? null : escolhido.getId(), dataHora, saiRetirante.getText(),
                    saiEmissor.getText(), saiFinalidade.getText(), saiObs.getText(), chaveSaida);
            if (!AlertUtil.confirmar("Confirmar a saída de " + pacotes + " pacote(s) fechado(s) e " + unidades
                    + " unidade(s) de \"" + saiMaterial.getValue().getNome() + "\"?")) {
                return;
            }
            Tarefas.executar(formSaida, () -> saidaService.registrar(dados), saida -> {
                limparSaida();
                abrirSaida();
                AlertUtil.sucesso("Saída registrada: " + saida.getResumo() + ".");
            });
        } catch (RegraNegocioException e) {
            AlertUtil.erro(e);
        }
    }

    @FXML private void limparSaida() {
        saiMaterial.setValue(null);
        for (TextInputControl c : List.of(saiPacotes, saiUnidades, saiRetirante, saiEmissor, saiFinalidade, saiObs)) {
            c.clear();
        }
        saiFechado.setSelected(false);
        saiAberto.setSelected(false);
        agora(saiData, saiHora);
        carregarDisponibilidade();
        chaveSaida = UUID.randomUUID().toString();
    }

    private static void agora(TextField data, TextField hora) {
        LocalDateTime agora = LocalDateTime.now();
        data.setText(DateTimeUtil.DATA.format(agora));
        hora.setText(DateTimeUtil.HORA.format(agora));
    }

    private static int numero(TextField campo, String nome) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty() || Integer.parseInt(texto) <= 0) {
            throw new RegraNegocioException("Informe um número maior que zero em \"" + nome + "\".");
        }
        return Integer.parseInt(texto);
    }

    // ------------------------------------------------------------------ listagens

    @FXML private void filtrarEntradas() { paginaEntradas = 0; carregarEntradas(); }
    @FXML private void entradasAnterior() { paginaEntradas--; carregarEntradas(); }
    @FXML private void entradasProxima() { paginaEntradas++; carregarEntradas(); }
    @FXML private void limparFiltroEntradas() {
        heNome.clear();
        heTipo.setValue(TODOS);
        heDe.setValue(null);
        heAte.setValue(null);
        filtrarEntradas();
    }

    private void carregarEntradas() {
        if (periodoInvalido(heDe, heAte)) {
            return;
        }
        Filtro f = new Filtro(heNome.getText(), tipoDe(heTipo), null, heDe.getValue(), heAte.getValue());
        int pagina = paginaEntradas;
        Tarefas.executar(tabelaEntradas, () -> entradaService.historico(f, pagina, TAMANHO_PAGINA), p -> {
            paginaEntradas = p.numero();
            paginar(tabelaEntradas, p, hePagina, heAnterior, heProxima);
        });
    }

    @FXML private void filtrarSaidas() { paginaSaidas = 0; carregarSaidas(); }
    @FXML private void saidasAnterior() { paginaSaidas--; carregarSaidas(); }
    @FXML private void saidasProxima() { paginaSaidas++; carregarSaidas(); }
    @FXML private void limparFiltroSaidas() {
        hsNome.clear();
        hsRetirante.clear();
        hsTipo.setValue(TODOS);
        hsDe.setValue(null);
        hsAte.setValue(null);
        filtrarSaidas();
    }

    private void carregarSaidas() {
        if (periodoInvalido(hsDe, hsAte)) {
            return;
        }
        Filtro f = new Filtro(hsNome.getText(), tipoDe(hsTipo), hsRetirante.getText(), hsDe.getValue(),
                hsAte.getValue());
        int pagina = paginaSaidas;
        Tarefas.executar(tabelaSaidas, () -> saidaService.historico(f, pagina, TAMANHO_PAGINA), p -> {
            paginaSaidas = p.numero();
            paginar(tabelaSaidas, p, hsPagina, hsAnterior, hsProxima);
        });
    }

    @FXML private void filtrarEstoque() { paginaEstoque = 0; carregarEstoque(); }
    @FXML private void estoqueAnterior() { paginaEstoque--; carregarEstoque(); }
    @FXML private void estoqueProxima() { paginaEstoque++; carregarEstoque(); }

    private void carregarEstoque() {
        String nome = esNome.getText();
        String tipo = tipoDe(esTipo);
        boolean zerados = esZerados.isSelected();
        int pagina = paginaEstoque;
        Tarefas.executar(tabelaEstoque,
                () -> estoqueService.posicao(nome, tipo, zerados, pagina, TAMANHO_PAGINA), p -> {
                    paginaEstoque = p.numero();
                    paginar(tabelaEstoque, p, esPagina, esAnterior, esProxima);
                });
    }

    private static boolean periodoInvalido(DatePicker de, DatePicker ate) {
        if (de.getValue() != null && ate.getValue() != null && de.getValue().isAfter(ate.getValue())) {
            AlertUtil.erro(new RegraNegocioException("A data inicial não pode ser posterior à final."));
            return true;
        }
        return false;
    }

    private static <T> void paginar(TableView<T> tabela, Pagina<T> p, Label rotulo, Button anterior, Button proxima) {
        tabela.getItems().setAll(p.itens());
        rotulo.setText("Página " + (p.numero() + 1) + " de " + p.totalPaginas() + " — " + p.total() + " registro(s)");
        anterior.setDisable(p.numero() == 0);
        proxima.setDisable(p.numero() + 1 >= p.totalPaginas());
    }

    // ------------------------------------------------------------------ relatório e backup

    @FXML private void gerarRelatorio() {
        try {
            LocalDate de = DateTimeUtil.data(relDe.getText());
            LocalDate ate = DateTimeUtil.data(relAte.getText());
            if (de.isAfter(ate)) {
                throw new RegraNegocioException("A data inicial não pode ser posterior à final.");
            }
            String tipoRelatorio = relTipo.getValue();
            boolean entradas = "Entradas".equals(tipoRelatorio);
            boolean todos = "Todos".equals(tipoRelatorio);
            tabelaConsumo.setPlaceholder(new Label(todos ? "Nenhum movimento no período." : entradas ? "Nenhuma entrada no período." : "Nenhuma saída no período."));
            if (todos) {
                cabecalhoRelatorio = List.of("Material", "Tipo", "Entradas", "Saídas", "Pac. recebidos", "Un. recebidas", "Pac. retirados", "Un. retiradas");
                Tarefas.executar(tabelaConsumo, () -> saidaService.geral(de, ate), linhas -> {
                    tabelaConsumo.getColumns().setAll(List.of(
                            Tabelas.coluna("Material", 220, RelatorioGeral::material),
                            Tabelas.coluna("Tipo", 120, RelatorioGeral::tipo),
                            Tabelas.coluna("Entradas", 90, RelatorioGeral::entradas),
                            Tabelas.coluna("Saídas", 90, RelatorioGeral::saidas),
                            Tabelas.coluna("Pac. recebidos", 130, RelatorioGeral::pacotesRecebidos),
                            Tabelas.coluna("Un. recebidas", 130, RelatorioGeral::unidadesRecebidas),
                            Tabelas.coluna("Pac. retirados", 130, RelatorioGeral::pacotesRetirados),
                            Tabelas.coluna("Un. retiradas", 130, RelatorioGeral::unidadesRetiradas)));
                    tabelaConsumo.getItems().setAll(linhas);
                    linhasRelatorio = linhas.stream().map(l -> List.of(
                            l.material(), l.tipo(), String.valueOf(l.entradas()), String.valueOf(l.saidas()),
                            String.valueOf(l.pacotesRecebidos()), String.valueOf(l.unidadesRecebidas()),
                            String.valueOf(l.pacotesRetirados()), String.valueOf(l.unidadesRetiradas()))).toList();
                });
            } else if (entradas) {
                cabecalhoRelatorio = List.of("Material", "Tipo", "Nº entradas", "Pac. recebidos", "Un. por pacote");
                Tarefas.executar(tabelaConsumo, () -> entradaService.entradasPorMaterial(de, ate), linhas -> {
                    tabelaConsumo.getColumns().setAll(List.of(
                            Tabelas.coluna("Material", 240, RelatorioGeral::material),
                            Tabelas.coluna("Tipo", 140, RelatorioGeral::tipo),
                            Tabelas.coluna("Nº entradas", 120, RelatorioGeral::entradas),
                            Tabelas.coluna("Pac. recebidos", 130, RelatorioGeral::pacotesRecebidos),
                            Tabelas.coluna("Un. por pacote", 150, RelatorioGeral::unidadesRecebidas)));
                    tabelaConsumo.getItems().setAll(linhas.stream().map(l -> new RelatorioGeral(
                            l.material(), l.tipo(), l.saidas(), 0L, l.pacotes(), l.unidades(), 0L, 0L)).toList());
                    prepararLinhasRelatorioEntrada(linhas);
                });
            } else {
                cabecalhoRelatorio = List.of("Material", "Tipo", "Nº saídas", "Pac. fechados", "Un. avulsas");
                Tarefas.executar(tabelaConsumo, () -> saidaService.consumo(de, ate), linhas -> {
                    tabelaConsumo.getColumns().setAll(List.of(
                            Tabelas.coluna("Material", 240, RelatorioGeral::material),
                            Tabelas.coluna("Tipo", 140, RelatorioGeral::tipo),
                            Tabelas.coluna("Nº saídas", 100, RelatorioGeral::saidas),
                            Tabelas.coluna("Pac. fechados", 120, RelatorioGeral::pacotesRetirados),
                            Tabelas.coluna("Un. avulsas", 120, RelatorioGeral::unidadesRetiradas)));
                    tabelaConsumo.getItems().setAll(linhas.stream().map(l -> new RelatorioGeral(
                            l.material(), l.tipo(), 0L, l.saidas(), 0L, 0L, l.pacotes(), l.unidades())).toList());
                    prepararLinhasRelatorioSaida(linhas);
                });
            }
        } catch (RegraNegocioException e) {
            AlertUtil.erro(e);
        }
    }

    private void prepararLinhasRelatorioEntrada(List<ConsumoMaterial> linhas) {
        linhasRelatorio = linhas.stream().map(l -> List.of(
                l.material(), l.tipo(), String.valueOf(l.saidas()),
                String.valueOf(l.pacotes()), String.valueOf(l.unidades()))).toList();
    }

    private void prepararLinhasRelatorioSaida(List<ConsumoMaterial> linhas) {
        linhasRelatorio = linhas.stream().map(l -> List.of(
                l.material(), l.tipo(), String.valueOf(l.saidas()),
                String.valueOf(l.pacotes()), String.valueOf(l.unidades()))).toList();
    }

    @FXML private void exportarRelatorio() {
        String formato = switch (relFormato.getValue()) {
            case "TXT" -> "txt";
            case "PDF" -> "pdf";
            case "Word" -> "rtf";
            default -> "csv";
        };
        if (linhasRelatorio.isEmpty()) {
            AlertUtil.erro(new RegraNegocioException("Gere o relatório antes de exportar."));
            return;
        }
        String descricao = switch (formato) {
            case "csv" -> "CSV (*.csv)";
            case "txt" -> "Texto (*.txt)";
            case "pdf" -> "PDF (*.pdf)";
            default -> "Word (*.rtf)";
        };
        String extensao = formato;
        FileChooser escolha = new FileChooser();
        escolha.setTitle("Exportar relatório");
        String prefixo = switch (relTipo.getValue()) {
            case "Entradas" -> "entradas-";
            case "Todos" -> "geral-";
            default -> "saidas-";
        };
        escolha.setInitialFileName(prefixo + LocalDate.now() + "." + extensao);
        escolha.getExtensionFilters().add(new FileChooser.ExtensionFilter(descricao, "*." + extensao));
        java.io.File destino = escolha.showSaveDialog(tituloTela.getScene().getWindow());
        if (destino == null) return;
        RelatorioExportador exportador = new RelatorioExportador();
        String titulo = switch (relTipo.getValue()) {
            case "Entradas" -> "Relatório de entradas";
            case "Todos" -> "Relatório geral de entradas e saídas";
            default -> "Relatório de saídas";
        };
        String periodo = "Período: " + relDe.getText() + " a " + relAte.getText()
                + " — " + linhasRelatorio.size() + " registro(s)";
        try {
            switch (formato) {
                case "csv" -> exportador.csv(destino.toPath(), cabecalhoRelatorio, linhasRelatorio);
                case "txt" -> exportador.txt(destino.toPath(), cabecalhoRelatorio, linhasRelatorio, titulo, periodo);
                case "pdf" -> exportador.pdf(destino.toPath(), cabecalhoRelatorio, linhasRelatorio, titulo, periodo);
                default -> exportador.rtf(destino.toPath(), cabecalhoRelatorio, linhasRelatorio, titulo, periodo);
            }
            AlertUtil.sucesso("Relatório exportado em " + formato.toUpperCase() + ".");
        } catch (java.io.IOException e) {
            AlertUtil.erro(new RegraNegocioException("Falha ao exportar o relatório: " + e.getMessage()));
        }
    }

    @FXML private void fazerBackup() {
        FileChooser escolha = new FileChooser();
        escolha.setTitle("Salvar cópia de segurança");
        escolha.setInitialFileName("estoque-" + LocalDate.now() + ".sql");
        escolha.getExtensionFilters().add(new FileChooser.ExtensionFilter("Script SQL", "*.sql"));
        java.io.File destino = escolha.showSaveDialog(tituloTela.getScene().getWindow());
        if (destino != null) {
            Tarefas.executar(menuPainel.getParent(), () -> {
                backupService.gerar(destino.toPath());
                return destino;
            }, f -> AlertUtil.sucesso("Cópia de segurança salva em " + f.getAbsolutePath()));
        }
    }

    // ------------------------------------------------------------------ detalhes

    private void detalharEntrada(EntradaEstoque e) {
        Modais.criar(tituloTela.getScene().getWindow(), "Detalhes da entrada",
                Modais.coluna(e.getMaterial().getNome(), Modais.campos(
                        "Tipo", e.getMaterial().getTipo(),
                        "Pacotes recebidos", e.getQuantidadePacotes(),
                        "Unidades por pacote", e.getUnidadesPorPacote(),
                        "Data e hora", e.getDataHora(),
                        "Recebedor", e.getRecebedor(),
                        "Emissor", e.getEmissor(),
                        "Observações", e.getObservacoes())), 560).showAndWait();
    }

    private void detalharSaida(SaidaEstoque resumo) {
        Tarefas.executar(tabelaSaidas, () -> saidaService.detalhar(resumo.getId()), s -> {
            Label destaque = new Label(s.getQuantidadeUnidadesRetiradas()
                    + " unidade(s) retirada(s) de pacote aberto");
            destaque.getStyleClass().add("destaque");
            StringBuilder pacotes = new StringBuilder();
            for (ItemSaida i : s.getItens()) {
                pacotes.append("Pacote #").append(i.getPacote().getId()).append(": ")
                        .append(i.getQuantidadePacotesRetirados() == 1 ? "retirado fechado ("
                                + i.getQuantidadeUnidadesRetiradas() + " un.)"
                                : i.getQuantidadeUnidadesRetiradas() + " un.")
                        .append('\n');
            }
            ScrollPane rolagem = new ScrollPane(Modais.coluna(s.getMaterial().getNome(), destaque, Modais.campos(
                    "Tipo", s.getMaterial().getTipo(),
                    "Pacotes fechados retirados", s.getQuantidadePacotesFechadosRetirados(),
                    "Unidades retiradas", s.getQuantidadeUnidadesRetiradas(),
                    "Situação", s.getSituacaoPacote(),
                    "Retirante", s.getRetirante(),
                    "Emissor", s.getEmissor(),
                    "Data", DateTimeUtil.DATA.format(s.getDataHora()),
                    "Hora", DateTimeUtil.HORA.format(s.getDataHora()),
                    "Finalidade", s.getFinalidade(),
                    "Observações", s.getObservacoes(),
                    "Pacotes envolvidos", pacotes.toString().strip())));
            rolagem.setFitToWidth(true);
            rolagem.setPrefViewportHeight(460);
            Modais.criar(tituloTela.getScene().getWindow(), "Detalhes da saída", rolagem, 600).showAndWait();
        });
    }

    /** Pacotes individuais do material, com abertura/fechamento e edição do cadastro. */
    private void detalharMaterial(Long materialId) {
        Material material;
        try {
            material = materialService.porId(materialId);
        } catch (RuntimeException e) {
            AlertUtil.erro(e);
            return;
        }

        TableView<PacoteEstoque> tabela = new TableView<>();
        Tabelas.preparar(tabela, "Nenhum pacote disponível.");
        tabela.getColumns().setAll(List.of(
                Tabelas.coluna("Pacote", 70, p -> "#" + p.getId()),
                Tabelas.coluna("Situação", 90, PacoteEstoque::getStatus),
                Tabelas.coluna("Restante", 120, p -> p.getQuantidadeAtual() + " de " + p.getQuantidadeOriginal()),
                Tabelas.coluna("Recebimento", 140, p -> DateTimeUtil.formatar(p.getEntrada().getDataHora()))));
        tabela.setPrefHeight(240);

        VBox info = new VBox();
        CheckBox aberto = new CheckBox("Pacote aberto");
        aberto.setDisable(true);
        Button anterior = new Button("Anterior");
        Button proxima = new Button("Próxima");
        Label rotuloPagina = new Label();
        CheckBox esgotados = new CheckBox("Mostrar esgotados");
        int[] pagina = {0};

        Runnable carregar = () -> {
            boolean incluir = esgotados.isSelected();
            int numero = pagina[0];
            Tarefas.executar(tabela,
                    () -> estoqueService.pacotesDoMaterial(materialId, incluir, numero, TAMANHO_PAGINA), p -> {
                        Long selecionado = tabela.getSelectionModel().getSelectedItem() == null ? null
                                : tabela.getSelectionModel().getSelectedItem().getId();
                        pagina[0] = p.numero();
                        paginar(tabela, p, rotuloPagina, anterior, proxima);
                        tabela.getItems().stream().filter(x -> x.getId().equals(selecionado)).findFirst()
                                .or(() -> tabela.getItems().stream().findFirst())
                                .ifPresent(x -> tabela.getSelectionModel().select(x));
                    });
        };
        anterior.setOnAction(e -> { pagina[0]--; carregar.run(); });
        proxima.setOnAction(e -> { pagina[0]++; carregar.run(); });
        esgotados.setOnAction(e -> { pagina[0] = 0; carregar.run(); });

        tabela.getSelectionModel().selectedItemProperty().addListener((o, antes, p) -> {
            info.getChildren().clear();
            aberto.setDisable(p == null || p.getStatus() == StatusPacote.ESGOTADO);
            aberto.setSelected(p != null && p.getStatus() == StatusPacote.ABERTO);
            if (p != null) {
                EntradaEstoque e = p.getEntrada();
                info.getChildren().add(Modais.campos(
                        "Pacotes recebidos na entrada", e.getQuantidadePacotes(),
                        "Unidades por pacote", p.getQuantidadeOriginal(),
                        "Data e hora", e.getDataHora(),
                        "Recebedor", e.getRecebedor(),
                        "Emissor", e.getEmissor(),
                        "Situação atual", p.getStatus()));
            }
        });
        aberto.setOnAction(e -> {
            PacoteEstoque p = tabela.getSelectionModel().getSelectedItem();
            boolean marcar = aberto.isSelected();
            aberto.setSelected(!marcar); // só muda na tela depois de gravado
            Tarefas.executar(aberto, () -> {
                estoqueService.marcarAberto(p.getId(), marcar);
                return true;
            }, ok -> {
                carregar.run();
                carregarEstoque();
            });
        });

        TextField nome = new TextField(material.getNome());
        TextField tipo = new TextField(material.getTipo());
        Button salvar = new Button("Salvar cadastro");
        salvar.getStyleClass().add("primario");
        Button excluir = new Button("Excluir material");
        excluir.getStyleClass().add("perigo");
        HBox acoes = new HBox(8, salvar, excluir);
        VBox cadastro = new VBox(8, new Label("Nome"), nome, new Label("Tipo"), tipo, acoes);
        TitledPane edicao = new TitledPane("Editar cadastro do material", cadastro);
        edicao.setExpanded(false);

        Label subtitulo = new Label("Tipo: " + material.getTipo() + "  •  selecione um pacote");
        VBox conteudo = Modais.coluna(material.getNome(), subtitulo, esgotados, tabela,
                new HBox(8, anterior, proxima, rotuloPagina), aberto, info, edicao);
        ScrollPane rolagem = new ScrollPane(conteudo);
        rolagem.setFitToWidth(true);
        rolagem.setPrefViewportHeight(560);
        Dialog<ButtonType> modal = Modais.criar(tituloTela.getScene().getWindow(), "Material em estoque", rolagem, 660);

        salvar.setOnAction(e -> {
            String n = nome.getText();
            String t = tipo.getText();
            Tarefas.executar(salvar, () -> {
                materialService.editar(materialId, n, t);
                return true;
            }, ok -> {
                modal.close();
                abrirEstoque();
                AlertUtil.sucesso("Cadastro atualizado.");
            });
        });
        excluir.setOnAction(e -> {
            if (AlertUtil.confirmar("Remover \"" + material.getNome() + "\" do cadastro?")) {
                Tarefas.executar(excluir, () -> materialService.excluir(materialId), apagado -> {
                    modal.close();
                    abrirEstoque();
                    AlertUtil.sucesso(apagado ? "Material excluído."
                            : "Material inativado. O histórico de movimentações foi preservado.");
                });
            }
        });
        carregar.run();
        modal.showAndWait();
    }

    /** Cadastro de material sem entrada de estoque. */
    @FXML private void cadastrarMaterial() {
        TextField nome = new TextField();
        TextField tipo = new TextField();
        Button salvar = new Button("Cadastrar");
        salvar.getStyleClass().add("primario");
        VBox corpo = Modais.coluna("Novo material",
                new VBox(8, new Label("Nome"), nome, new Label("Tipo"), tipo), salvar);
        Dialog<ButtonType> modal = Modais.criar(tituloTela.getScene().getWindow(), "Novo material", corpo, 440);
        salvar.setOnAction(e -> {
            String n = nome.getText();
            String t = tipo.getText();
            Tarefas.executar(salvar, () -> materialService.cadastrar(n, t), m -> {
                modal.close();
                esZerados.setSelected(true);
                abrirEstoque();
                AlertUtil.sucesso("Material cadastrado.");
            });
        });
        modal.showAndWait();
    }
}
