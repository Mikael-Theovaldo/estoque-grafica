package br.com.estoquegrafica.controller;

import br.com.estoquegrafica.util.AlertUtil;
import javafx.concurrent.Task;
import javafx.scene.Node;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Executa o acesso ao banco fora da thread da interface, para a tela não travar. */
final class Tarefas {
    private Tarefas() { }

    static <T> void executar(Node bloquear, Supplier<T> trabalho, Consumer<T> sucesso) {
        if (bloquear != null) {
            bloquear.setDisable(true);
        }
        Task<T> tarefa = new Task<>() {
            @Override protected T call() { return trabalho.get(); }
        };
        tarefa.setOnSucceeded(e -> {
            liberar(bloquear);
            sucesso.accept(tarefa.getValue());
        });
        tarefa.setOnFailed(e -> {
            liberar(bloquear);
            AlertUtil.erro(tarefa.getException());
        });
        Thread t = new Thread(tarefa, "banco");
        t.setDaemon(true);
        t.start();
    }

    private static void liberar(Node no) {
        if (no != null) {
            no.setDisable(false);
        }
    }
}
