package br.com.estoquegrafica.repository;

import br.com.estoquegrafica.model.Material;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public class MaterialRepository implements Repositorio<Material> {
    @Override public Class<Material> classe() { return Material.class; }

    public Optional<Material> buscarPorNome(EntityManager em, String nome) {
        return em.createQuery("select m from Material m where m.nomeChave = :chave", Material.class)
                .setParameter("chave", Material.chaveDe(nome)).getResultStream().findFirst();
    }

    /** SELECT ... FOR UPDATE: serializa as operações de estoque de um mesmo material. */
    public Optional<Material> bloquear(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(Material.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public List<Material> ativos(EntityManager em) {
        return em.createQuery("select m from Material m where m.ativo = true order by m.nomeChave", Material.class)
                .getResultList();
    }

    public List<Material> comEstoque(EntityManager em) {
        return em.createQuery("select m from Material m where exists (select 1 from PacoteEstoque p "
                + "where p.material = m and p.status <> br.com.estoquegrafica.model.StatusPacote.ESGOTADO) "
                + "order by m.nomeChave", Material.class).getResultList();
    }

    public List<String> tipos(EntityManager em) {
        return em.createQuery("select distinct m.tipo from Material m order by m.tipo", String.class)
                .getResultList();
    }

    public boolean temMovimentacao(EntityManager em, Material material) {
        return em.createQuery("select count(e) from EntradaEstoque e where e.material = :m", Long.class)
                .setParameter("m", material).getSingleResult() > 0;
    }

    /** Relatório JPQL: posição atual do estoque, paginada. */
    public Pagina<LinhaEstoque> posicaoEstoque(EntityManager em, String nome, String tipo, boolean incluirZerados,
                                               int pagina, int tamanho) {
        boolean porNome = HistoricoRepository.preenchido(nome);
        boolean porTipo = HistoricoRepository.preenchido(tipo);
        String where = " where m.ativo = true"
                + (porNome ? " and lower(m.nome) like :nome escape '!'" : "")
                + (porTipo ? " and m.tipo = :tipo" : "")
                + (incluirZerados ? "" : " and exists (select 1 from PacoteEstoque x where x.material = m "
                        + "and x.status <> br.com.estoquegrafica.model.StatusPacote.ESGOTADO)");

        var contagem = em.createQuery("select count(m) from Material m" + where, Long.class);
        var consulta = em.createQuery("select new br.com.estoquegrafica.repository.LinhaEstoque("
                + "m.id, m.nome, m.tipo, m.ferramentaMaquina, "
                + "sum(case when p.status = br.com.estoquegrafica.model.StatusPacote.FECHADO then 1 else 0 end), "
                + "sum(case when p.status = br.com.estoquegrafica.model.StatusPacote.ABERTO then 1 else 0 end), "
                + "sum(case when p.status = br.com.estoquegrafica.model.StatusPacote.ABERTO "
                + "then p.quantidadeAtual else 0 end), "
                + "coalesce(sum(p.quantidadeAtual), 0)) "
                + "from Material m left join PacoteEstoque p on p.material = m" + where
                + " group by m.id, m.nome, m.nomeChave, m.tipo, m.ferramentaMaquina order by m.nomeChave",
                LinhaEstoque.class);
        if (porNome) {
            contagem.setParameter("nome", HistoricoRepository.contem(nome));
            consulta.setParameter("nome", HistoricoRepository.contem(nome));
        }
        if (porTipo) {
            contagem.setParameter("tipo", tipo);
            consulta.setParameter("tipo", tipo);
        }
        long total = contagem.getSingleResult();
        int numero = Math.max(0, Math.min(pagina, (int) Math.max(0, (total - 1) / tamanho)));
        return new Pagina<>(consulta.setFirstResult(numero * tamanho).setMaxResults(tamanho).getResultList(),
                numero, tamanho, total);
    }
}
