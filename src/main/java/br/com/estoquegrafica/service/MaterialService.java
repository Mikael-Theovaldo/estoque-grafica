package br.com.estoquegrafica.service;

import br.com.estoquegrafica.config.JPAUtil;
import br.com.estoquegrafica.model.Material;
import br.com.estoquegrafica.model.RegraNegocioException;
import br.com.estoquegrafica.repository.MaterialRepository;
import java.util.List;
import java.util.Optional;

/** CRUD do cadastro de materiais. A criação também acontece na primeira entrada. */
public class MaterialService {
    private final MaterialRepository materiais = new MaterialRepository();

    public Material cadastrar(String nome, String tipo, boolean ferramentaMaquina) {
        String n = Validacao.obrigatorio(nome, "Material", 150);
        String t = Validacao.obrigatorio(tipo, "Tipo", 80);
        return JPAUtil.emTransacao(em -> {
            if (materiais.buscarPorNome(em, n).isPresent()) {
                throw new RegraNegocioException("Já existe um material chamado \"" + n + "\".");
            }
            Material m = new Material(n, t, ferramentaMaquina);
            materiais.salvar(em, m);
            return m;
        });
    }

    public void editar(Long id, String nome, String tipo, boolean ferramentaMaquina) {
        String n = Validacao.obrigatorio(nome, "Material", 150);
        String t = Validacao.obrigatorio(tipo, "Tipo", 80);
        JPAUtil.emTransacao(em -> {
            Material m = materiais.bloquear(em, id)
                    .orElseThrow(() -> new RegraNegocioException("Material não encontrado."));
            materiais.buscarPorNome(em, n).filter(outro -> !outro.getId().equals(id)).ifPresent(outro -> {
                throw new RegraNegocioException("Já existe um material chamado \"" + n + "\".");
            });
            m.setNome(n);
            m.setTipo(t);
            m.setFerramentaMaquina(ferramentaMaquina);
            return m;
        });
    }

    /**
     * Exclui um material sem histórico; com histórico, apenas o inativa
     * (as movimentações são permanentes). Retorna true se foi excluído.
     */
    public boolean excluir(Long id) {
        return JPAUtil.emTransacao(em -> {
            Material m = materiais.bloquear(em, id)
                    .orElseThrow(() -> new RegraNegocioException("Material não encontrado."));
            if (!materiais.temMovimentacao(em, m)) {
                materiais.remover(em, m);
                return true;
            }
            long disponiveis = em.createQuery("select count(p) from PacoteEstoque p where p.material = :m "
                            + "and p.status <> br.com.estoquegrafica.model.StatusPacote.ESGOTADO", Long.class)
                    .setParameter("m", m).getSingleResult();
            if (disponiveis > 0) {
                throw new RegraNegocioException("Este material ainda tem " + disponiveis
                        + " pacote(s) em estoque. Registre as saídas antes de removê-lo.");
            }
            m.setAtivo(false);
            return false;
        });
    }

    public List<Material> ativos() { return JPAUtil.consultar(materiais::ativos); }

    public List<Material> comEstoque() { return JPAUtil.consultar(materiais::comEstoque); }

    public List<String> tipos() { return JPAUtil.consultar(materiais::tipos); }

    public Optional<Material> porNome(String nome) {
        return JPAUtil.consultar(em -> materiais.buscarPorNome(em, nome));
    }

    public Material porId(Long id) {
        return JPAUtil.consultar(em -> materiais.buscar(em, id)
                .orElseThrow(() -> new RegraNegocioException("Material não encontrado.")));
    }
}
