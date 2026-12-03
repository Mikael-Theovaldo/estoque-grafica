package br.com.estoquegrafica.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.*;
import java.util.function.Consumer;
import java.util.function.Function;

final class Tabelas {
    private Tabelas() { }

    static <T> TableColumn<T, String> coluna(String titulo, double largura, Function<T, Object> valor) {
        TableColumn<T, String> c = new TableColumn<>(titulo);
        c.setPrefWidth(largura);
        c.setSortable(false); // a ordenação é feita no banco
        c.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(String.valueOf(valor.apply(d.getValue()))));
        return c;
    }

    static <T> void preparar(TableView<T> tabela, String vazio) {
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPlaceholder(new Label(vazio));
    }

    /** Clique (ou Enter) numa linha abre os detalhes. */
    static <T> void aoAbrir(TableView<T> tabela, Consumer<T> acao) {
        tabela.setRowFactory(t -> {
            TableRow<T> linha = new TableRow<>();
            linha.setOnMouseClicked(e -> {
                if (!linha.isEmpty()) {
                    acao.accept(linha.getItem());
                }
            });
            return linha;
        });
        tabela.setOnKeyPressed(e -> {
            T item = tabela.getSelectionModel().getSelectedItem();
            if (item != null && e.getCode() == javafx.scene.input.KeyCode.ENTER) {
                acao.accept(item);
            }
        });
    }
}
