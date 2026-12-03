package br.com.estoquegrafica.service;

import br.com.estoquegrafica.config.JPAUtil;
import br.com.estoquegrafica.model.*;
import br.com.estoquegrafica.repository.*;
import java.util.List;

public class EstoqueService {
    private final MaterialRepository materiais = new MaterialRepository();
    private final PacoteEstoqueRepository pacotes = new PacoteEstoqueRepository();

    public Pagina<LinhaEstoque> posicao(String nome, String tipo, boolean incluirZerados, int pagina, int tamanho) {
        return JPAUtil.consultar(em -> materiais.posicaoEstoque(em, nome, tipo, incluirZerados, pagina, tamanho));
    }

    public Pagina<PacoteEstoque> pacotesDoMaterial(Long materialId, boolean incluirEsgotados, int pagina, int tamanho) {
        return JPAUtil.consultar(em -> pacotes.doMaterial(em, materialId, incluirEsgotados, pagina, tamanho));
    }

    public List<PacoteEstoque> pacotesAbertos(Long materialId) {
        return JPAUtil.consultar(em -> pacotes.abertos(em, materialId));
    }

    public Disponibilidade disponibilidade(Long materialId) {
        return JPAUtil.consultar(em -> new Disponibilidade(
                pacotes.contar(em, materialId, StatusPacote.FECHADO),
                pacotes.contar(em, materialId, StatusPacote.ABERTO),
                pacotes.abertos(em, materialId).stream().mapToLong(PacoteEstoque::getQuantidadeAtual).sum()));
    }

    public Indicadores indicadores() {
        return JPAUtil.consultar(em -> new Indicadores(
                materiais.posicaoEstoque(em, null, null, false, 0, 1).total(),
                pacotes.contar(em, null, StatusPacote.FECHADO),
                pacotes.contar(em, null, StatusPacote.ABERTO)));
    }

    /** Marca um pacote como aberto (true) ou fechado (false). */
    public void marcarAberto(Long pacoteId, boolean aberto) {
        JPAUtil.emTransacao(em -> {
            PacoteEstoque p = pacotes.buscar(em, pacoteId)
                    .orElseThrow(() -> new RegraNegocioException("Pacote não encontrado."));
            // mesma ordem de bloqueio das saídas (material, depois pacote)
            materiais.bloquear(em, p.getMaterial().getId());
            em.refresh(p, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            if (aberto) {
                p.abrir();
            } else {
                p.fechar();
            }
            return p;
        });
    }
}
