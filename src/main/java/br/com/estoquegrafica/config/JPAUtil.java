package br.com.estoquegrafica.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import java.util.Map;
import java.util.function.Function;

public final class JPAUtil {
    private static EntityManagerFactory fabrica;

    private JPAUtil() { }

    public static synchronized void iniciar(DatabaseConfig config) {
        encerrar();
        fabrica = Persistence.createEntityManagerFactory("estoquePU", Map.of(
                "jakarta.persistence.jdbc.url", config.url(),
                "jakarta.persistence.jdbc.user", config.usuario(),
                "jakarta.persistence.jdbc.password", config.senha()));
    }

    private static synchronized EntityManagerFactory fabrica() {
        if (fabrica == null) {
            iniciar(DatabaseConfig.carregar());
        }
        return fabrica;
    }

    /** Executa o trabalho numa transação; qualquer erro desfaz tudo. */
    public static <T> T emTransacao(Function<EntityManager, T> trabalho) {
        try (EntityManager em = fabrica().createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                T resultado = trabalho.apply(em);
                tx.commit();
                return resultado;
            } finally {
                if (tx.isActive()) {
                    tx.rollback();
                }
            }
        }
    }

    public static <T> T consultar(Function<EntityManager, T> consulta) {
        try (EntityManager em = fabrica().createEntityManager()) {
            return consulta.apply(em);
        }
    }

    public static synchronized void encerrar() {
        if (fabrica != null) {
            fabrica.close();
            fabrica = null;
        }
    }
}
