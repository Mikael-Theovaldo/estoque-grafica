package br.com.estoquegrafica.service;

import br.com.estoquegrafica.config.DatabaseConfig;
import br.com.estoquegrafica.model.RegraNegocioException;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;

/** Cópia de segurança com o pg_dump que acompanha o PostgreSQL. */
public class BackupService {

    public void gerar(Path destino) {
        DatabaseConfig config = DatabaseConfig.carregar();
        URI uri = URI.create(config.url().substring("jdbc:".length()));
        List<String> comando = List.of(localizarPgDump(), "-h", uri.getHost(),
                "-p", String.valueOf(uri.getPort() < 0 ? 5432 : uri.getPort()),
                "-U", config.usuario(), "-F", "p", "--no-owner", "-f", destino.toAbsolutePath().toString(),
                uri.getPath().substring(1));
        ProcessBuilder pb = new ProcessBuilder(comando).redirectErrorStream(true);
        pb.environment().put("PGPASSWORD", config.senha());
        try {
            Process processo = pb.start();
            String saida = new String(processo.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (processo.waitFor() != 0) {
                throw new RegraNegocioException("Falha ao gerar o backup: " + saida.strip());
            }
        } catch (IOException e) {
            throw new RegraNegocioException("Não foi possível executar o pg_dump. Verifique se a pasta \"bin\" "
                    + "do PostgreSQL está no PATH ou defina a variável PG_DUMP. Detalhe: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RegraNegocioException("Backup interrompido.");
        }
    }

    /** Procura em PG_DUMP, na instalação padrão do Windows e, por último, no PATH. */
    private static String localizarPgDump() {
        String definido = System.getenv("PG_DUMP");
        if (definido != null) {
            return definido;
        }
        Path raiz = Path.of("C:\\Program Files\\PostgreSQL");
        if (File.separatorChar == '\\' && Files.isDirectory(raiz)) {
            try (Stream<Path> versoes = Files.list(raiz)) {
                return versoes.map(v -> v.resolve("bin\\pg_dump.exe")).filter(Files::exists)
                        .map(Path::toString).max((a, b) -> a.length() != b.length()
                                ? a.length() - b.length() : a.compareTo(b)).orElse("pg_dump");
            } catch (IOException e) {
                System.getLogger(BackupService.class.getName())
                        .log(System.Logger.Level.WARNING, "Não foi possível procurar o pg_dump", e);
            }
        }
        return "pg_dump";
    }
}
