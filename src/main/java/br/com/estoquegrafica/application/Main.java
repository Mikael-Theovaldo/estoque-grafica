package br.com.estoquegrafica.application;

import br.com.estoquegrafica.config.JPAUtil;
import br.com.estoquegrafica.util.AlertUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main extends Application {
    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    @Override
    public void start(Stage stage) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> AlertUtil.erro(e));
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main.fxml"));
        Parent raiz = loader.load();
        Scene cena = new Scene(raiz, 1200, 760);
        cena.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        stage.setTitle("Estoque Gráfica");
        stage.setMinWidth(960);
        stage.setMinHeight(620);
        stage.setScene(cena);
        stage.show();
    }

    @Override
    public void stop() {
        JPAUtil.encerrar();
    }

    public static void main(String[] args) {
        configurarLog();
        launch(args);
    }

    private static void configurarLog() {
        try {
            FileHandler arquivo = new FileHandler("estoque.log", 1_000_000, 3, true);
            arquivo.setFormatter(new SimpleFormatter());
            arquivo.setEncoding("UTF-8");
            Logger.getLogger("").addHandler(arquivo);
        } catch (java.io.IOException e) {
            LOG.log(Level.WARNING, "Não foi possível criar o arquivo de log", e);
        }
    }
}
