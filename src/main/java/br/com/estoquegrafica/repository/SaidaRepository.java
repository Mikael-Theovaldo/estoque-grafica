package br.com.estoquegrafica.repository;

import br.com.estoquegrafica.model.SaidaEstoque;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SaidaRepository extends HistoricoRepository<SaidaEstoque> {
    @Override public Class<SaidaEstoque> classe() { return SaidaEstoque.class; }

    @Override
    protected void filtrosExtras(Filtro f, StringBuilder where, Map<String, Object> parametros) {
        if (preenchido(f.retirante())) {
            where.append(" and lower(m.retirante) like :retirante escape '!'");
            parametros.put("retirante", contem(f.retirante()));
        }
    }

    public SaidaEstoque buscarComItens(EntityManager em, Long id) {
        return em.createQuery("select s from SaidaEstoque s join fetch s.material "
                        + "left join fetch s.itens i left join fetch i.pacote where s.id = :id", SaidaEstoque.class)
                .setParameter("id", id).getSingleResult();
    }

    /** Relatório JPQL: consumo por material no período. */
    public List<ConsumoMaterial> consumoPorMaterial(EntityManager em, LocalDateTime de, LocalDateTime ate) {
        return em.createQuery("select new br.com.estoquegrafica.repository.ConsumoMaterial("
                        + "s.material.nome, s.material.tipo, count(s), "
                        + "sum(s.quantidadePacotesFechadosRetirados), sum(s.quantidadeUnidadesRetiradas)) "
                        + "from SaidaEstoque s where s.dataHora >= :de and s.dataHora < :ate "
                        + "group by s.material.nome, s.material.tipo "
                        + "order by count(s) desc, s.material.nome", ConsumoMaterial.class)
                .setParameter("de", de).setParameter("ate", ate).getResultList();
    }
}
