package br.com.estoquegrafica.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Lê a conexão de, em ordem de prioridade: variáveis de ambiente
 * (ESTOQUE_DB_URL / _USER / _PASSWORD), arquivo database.properties na pasta
 * de execução e, por fim, os valores padrão.
 */
public record DatabaseConfig(String url, String usuario, String senha) {

    public static DatabaseConfig carregar() {
        Properties p = new Properties();
        Path arquivo = Path.of("database.properties");
        if (Files.exists(arquivo)) {
            try (Reader r = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
                p.load(r);
            } catch (IOException e) {
                throw new IllegalStateException("Não foi possível ler database.properties: " + e.getMessage(), e);
            }
        }
        return new DatabaseConfig(
                valor("ESTOQUE_DB_URL", p, "db.url", "jdbc:postgresql://localhost:5432/estoque_grafica"),
                valor("ESTOQUE_DB_USER", p, "db.usuario", "postgres"),
                valor("ESTOQUE_DB_PASSWORD", p, "db.senha", "postgres0212"));
    }

    private static String valor(String variavel, Properties p, String chave, String padrao) {
        String env = System.getenv(variavel);
        return env != null ? env : p.getProperty(chave, padrao);
    }
}
