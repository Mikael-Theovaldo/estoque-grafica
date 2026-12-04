package br.com.estoquegrafica.controller;

import br.com.estoquegrafica.util.DateTimeUtil;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;

/** Janelas de detalhe construídas em Java (o projeto tem um único FXML). */
final class Modais {
    private Modais() { }

    static Dialog<ButtonType> criar(Window dono, String titulo, Node conteudo, double largura) {
        Dialog<ButtonType> d = new Dialog<>();
        d.initOwner(dono);
        d.setTitle(titulo);
        d.setResizable(true);
        DialogPane painel = d.getDialogPane();
        painel.setContent(conteudo);
        painel.setPrefWidth(largura);
        painel.getButtonTypes().add(new ButtonType("Fechar", ButtonBar.ButtonData.CANCEL_CLOSE));
        painel.getStylesheets().add(Modais.class.getResource("/css/style.css").toExternalForm());
        return d;
    }

    /** Pares rótulo/valor somente para leitura. mostrá apenas o rótulo */
    static GridPane campos(Object... pares) {
        GridPane g = new GridPane();
        g.getStyleClass().add("detalhes");
        for (int i = 0; i < pares.length; i += 2) {
            Label rotulo = new Label(pares[i].toString());
            rotulo.getStyleClass().add("rotulo");
            String texto = pares[i + 1] instanceof java.time.LocalDateTime t
                    ? DateTimeUtil.formatar(t) : String.valueOf(pares[i + 1]);
            Label valor = new Label(texto.isBlank() ? "—" : texto);
            valor.setWrapText(true);
            valor.setMaxWidth(420);
            g.addRow(i / 2, rotulo, valor);
        }
        return g;
    }

    static VBox coluna(String titulo, Node... nos) {
        Label t = new Label(titulo);
        t.getStyleClass().add("titulo-modal");
        VBox v = new VBox(14, t);
        v.getChildren().addAll(nos);
        return v;
    }
}
