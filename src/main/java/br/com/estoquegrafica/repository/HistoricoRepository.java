package br.com.estoquegrafica.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Consulta paginada e filtrada, comum aos históricos de entrada e de saída. */
public abstract class HistoricoRepository<T> implements Repositorio<T> {

    public Pagina<T> pesquisar(EntityManager em, Filtro f, int pagina, int tamanho) {
        String entidade = classe().getSimpleName();
        Map<String, Object> parametros = new HashMap<>();
        StringBuilder where = new StringBuilder(" where 1 = 1");
        if (preenchido(f.material())) {
            where.append(" and lower(m.material.nome) like :material escape '!'");
            parametros.put("material", contem(f.material()));
        }
        if (preenchido(f.tipo())) {
            where.append(" and m.material.tipo = :tipo");
            parametros.put("tipo", f.tipo());
        }
        if (f.de() != null) {
            where.append(" and m.dataHora >= :de");
            parametros.put("de", f.de().atStartOfDay());
        }
        if (f.ate() != null) {
            where.append(" and m.dataHora < :ate");
            parametros.put("ate", f.ate().plusDays(1).atStartOfDay());
        }
        filtrosExtras(f, where, parametros);

        TypedQuery<Long> contagem = em.createQuery("select count(m) from " + entidade + " m" + where, Long.class);
        parametros.forEach(contagem::setParameter);
        long total = contagem.getSingleResult();

        int ultima = (int) Math.max(0, (total - 1) / tamanho);
        int numero = Math.max(0, Math.min(pagina, ultima));
        TypedQuery<T> consulta = em.createQuery("select m from " + entidade + " m join fetch m.material" + where
                + " order by m.dataHora desc, m.id desc", classe());
        parametros.forEach(consulta::setParameter);
        List<T> itens = consulta.setFirstResult(numero * tamanho).setMaxResults(tamanho).getResultList();
        return new Pagina<>(itens, numero, tamanho, total);
    }

    protected void filtrosExtras(Filtro f, StringBuilder where, Map<String, Object> parametros) { }

    public boolean existeChave(EntityManager em, String chaveOperacao) {
        return em.createQuery("select count(m) from " + classe().getSimpleName()
                        + " m where m.chaveOperacao = :chave", Long.class)
                .setParameter("chave", chaveOperacao).getSingleResult() > 0;
    }

    static boolean preenchido(String s) { return s != null && !s.isBlank(); }

    static String contem(String s) {
        return "%" + s.trim().toLowerCase(java.util.Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
