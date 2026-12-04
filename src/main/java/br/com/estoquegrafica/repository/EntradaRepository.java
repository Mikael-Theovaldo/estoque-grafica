package br.com.estoquegrafica.repository;

import br.com.estoquegrafica.model.EntradaEstoque;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;

public class EntradaRepository extends HistoricoRepository<EntradaEstoque> {
    @Override public Class<EntradaEstoque> classe() { return EntradaEstoque.class; }

    public List<ConsumoMaterial> entradasPorMaterial(EntityManager em, LocalDateTime de, LocalDateTime ate) {
        return em.createQuery("select new br.com.estoquegrafica.repository.ConsumoMaterial("
                        + "e.material.nome, e.material.tipo, count(e), "
                        + "sum(e.quantidadePacotes), sum(e.unidadesPorPacote)) "
                        + "from EntradaEstoque e where e.dataHora >= :de and e.dataHora < :ate "
                        + "group by e.material.nome, e.material.tipo "
                        + "order by count(e) desc, e.material.nome", ConsumoMaterial.class)
                .setParameter("de", de).setParameter("ate", ate).getResultList();
    }
}
