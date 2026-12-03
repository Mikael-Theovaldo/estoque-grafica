package br.com.estoquegrafica.repository;

import br.com.estoquegrafica.model.Material;
import br.com.estoquegrafica.model.PacoteEstoque;
import br.com.estoquegrafica.model.StatusPacote;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;

public class PacoteEstoqueRepository implements Repositorio<PacoteEstoque> {
    @Override public Class<PacoteEstoque> classe() { return PacoteEstoque.class; }

    /** Pacotes mais antigos primeiro, bloqueados até o fim da transação. */
    public List<PacoteEstoque> bloquearPorStatus(EntityManager em, Material material, StatusPacote status, int limite) {
        return em.createQuery("select p from PacoteEstoque p where p.material = :m and p.status = :s "
                        + "order by p.entrada.dataHora, p.id", PacoteEstoque.class)
                .setParameter("m", material).setParameter("s", status)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE).setMaxResults(limite).getResultList();
    }

    public Pagina<PacoteEstoque> doMaterial(EntityManager em, Long materialId, boolean incluirEsgotados,
                                            int pagina, int tamanho) {
        String where = " where p.material.id = :id" + (incluirEsgotados ? ""
                : " and p.status <> br.com.estoquegrafica.model.StatusPacote.ESGOTADO");
        long total = em.createQuery("select count(p) from PacoteEstoque p" + where, Long.class)
                .setParameter("id", materialId).getSingleResult();
        int numero = Math.max(0, Math.min(pagina, (int) Math.max(0, (total - 1) / tamanho)));
        var itens = em.createQuery("select p from PacoteEstoque p join fetch p.entrada join fetch p.material" + where
                        + " order by case when p.status = br.com.estoquegrafica.model.StatusPacote.ABERTO then 0 "
                        + "when p.status = br.com.estoquegrafica.model.StatusPacote.FECHADO then 1 else 2 end, "
                        + "p.entrada.dataHora, p.id", PacoteEstoque.class)
                .setParameter("id", materialId).setFirstResult(numero * tamanho).setMaxResults(tamanho)
                .getResultList();
        return new Pagina<>(itens, numero, tamanho, total);
    }

    public List<PacoteEstoque> abertos(EntityManager em, Long materialId) {
        return em.createQuery("select p from PacoteEstoque p join fetch p.entrada where p.material.id = :id "
                        + "and p.status = br.com.estoquegrafica.model.StatusPacote.ABERTO "
                        + "order by p.entrada.dataHora, p.id", PacoteEstoque.class)
                .setParameter("id", materialId).getResultList();
    }

    public long contar(EntityManager em, Long materialId, StatusPacote status) {
        var consulta = em.createQuery("select count(p) from PacoteEstoque p where p.status = :s"
                        + (materialId == null ? "" : " and p.material.id = :id"), Long.class)
                .setParameter("s", status);
        if (materialId != null) {
            consulta.setParameter("id", materialId);
        }
        return consulta.getSingleResult();
    }
}
