package br.com.estoquegrafica.util;

import br.com.estoquegrafica.model.RegraNegocioException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class AlertUtil {
    private static final Logger LOG = Logger.getLogger("estoque");

    private AlertUtil() { }

    public static void sucesso(String mensagem) { mostrar(Alert.AlertType.INFORMATION, "Tudo certo", mensagem); }

    /** Mostra uma mensagem compreensível e registra os detalhes técnicos no log. */
    public static void erro(Throwable e) {
        if (e instanceof RegraNegocioException) {
            mostrar(Alert.AlertType.WARNING, "Atenção", e.getMessage());
            return;
        }
        LOG.log(Level.SEVERE, "Erro inesperado", e);
        mostrar(Alert.AlertType.ERROR, "Erro", traduzir(e));
    }

    private static String traduzir(Throwable e) {
        for (Throwable c = e; c != null; c = c.getCause()) {
            if (c instanceof java.sql.SQLException sql && sql.getSQLState() != null) {
                String estado = sql.getSQLState();
                if (estado.startsWith("08")) {
                    return "Não foi possível conectar ao PostgreSQL. Verifique se o serviço está iniciado.";
                }
                if (estado.startsWith("28")) {
                    return "Usuário ou senha do banco incorretos. Confira o arquivo database.properties.";
                }
                if (estado.equals("3D000")) {
                    return "O banco \"estoque_grafica\" não existe. Execute o script sql/01_criar_banco.sql.";
                }
                if (estado.equals("23505")) {
                    return "Registro duplicado: esta operação já foi gravada.";
                }
                if (estado.equals("55P03") || estado.equals("40P01")) {
                    return "O registro está sendo usado por outra operação. Tente novamente.";
                }
            }
            if (c.getMessage() != null && c.getMessage().contains("determine Dialect")) {
                return "Não foi possível conectar ao PostgreSQL. Verifique o serviço e o arquivo database.properties.";
            }
            if (c instanceof jakarta.persistence.OptimisticLockException) {
                return "O registro foi alterado por outra operação. Atualize a tela e tente novamente.";
            }
        }
        return "Não foi possível concluir a operação no banco de dados. Detalhes no arquivo estoque.log.";
    }

    public static boolean confirmar(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        alerta.setTitle("Confirmação");
        alerta.setHeaderText(null);
        return alerta.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo, mensagem, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.getDialogPane().setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        alerta.showAndWait();
    }
}
