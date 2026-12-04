package br.com.estoquegrafica.service;

import br.com.estoquegrafica.config.JPAUtil;
import br.com.estoquegrafica.model.*;
import br.com.estoquegrafica.repository.*;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SaidaService {
    private final MaterialRepository materiais = new MaterialRepository();
    private final SaidaRepository saidas = new SaidaRepository();
    private final EntradaRepository entradas = new EntradaRepository();
    private final PacoteEstoqueRepository pacotes = new PacoteEstoqueRepository();

    /**
     * Valida e baixa o estoque dentro de uma transação, com bloqueio pessimista
     * no material e nos pacotes: duas saídas simultâneas não consomem o mesmo estoque.
     */
    public SaidaEstoque registrar(NovaSaida d) {
        String retirante = Validacao.obrigatorio(d.retirante(), "Retirante", 120);
        String emissor = Validacao.obrigatorio(d.emissor(), "Emissor", 120);
        String finalidade = Validacao.obrigatorio(d.finalidade(), "Finalidade", 300);
        String obs = Validacao.limitado(d.observacoes(), "Observações", 1000);
        LocalDateTime dataHora = d.dataHora() == null ? LocalDateTime.now() : d.dataHora();
        Validacao.data(dataHora);
        if (d.materialId() == null) {
            throw new RegraNegocioException("Selecione um material.");
        }
        if (d.pacotesFechados() < 0 || d.unidades() < 0) {
            throw new RegraNegocioException("Quantidades não podem ser negativas.");
        }
        if (d.pacotesFechados() == 0 && d.unidades() == 0) {
            throw new RegraNegocioException("Informe quantos pacotes fechados ou quantas unidades serão retirados.");
        }
        return JPAUtil.emTransacao(em -> {
            Material material = materiais.bloquear(em, d.materialId())
                    .orElseThrow(() -> new RegraNegocioException("Material inexistente."));
            if (saidas.existeChave(em, d.chaveOperacao())) {
                throw new RegraNegocioException("Esta saída já foi registrada.");
            }
            SaidaEstoque saida = new SaidaEstoque(material, d.pacotesFechados(), d.unidades(), retirante,
                    emissor, dataHora, finalidade, obs, d.chaveOperacao());
            if (d.pacotesFechados() > 0) {
                baixarFechados(em, material, d, saida, dataHora);
            }
            if (d.unidades() > 0) {
                baixarUnidades(em, material, d, saida, dataHora);
            }
            saidas.salvar(em, saida);
            return saida;
        });
    }

    private void baixarFechados(jakarta.persistence.EntityManager em, Material material, NovaSaida d,
                                SaidaEstoque saida, LocalDateTime dataHora) {
        List<PacoteEstoque> fechados =
                pacotes.bloquearPorStatus(em, material, StatusPacote.FECHADO, d.pacotesFechados());
        if (fechados.size() < d.pacotesFechados()) {
            throw new RegraNegocioException("Estoque insuficiente: há " + fechados.size()
                    + " pacote(s) fechado(s) de \"" + material.getNome() + "\".");
        }
        for (PacoteEstoque p : fechados) {
            validarData(p, dataHora);
            int conteudo = p.getQuantidadeAtual();
            p.baixarFechado();
            saida.adicionarItem(p, conteudo, true);
        }
    }

    private void baixarUnidades(jakarta.persistence.EntityManager em, Material material, NovaSaida d,
                                SaidaEstoque saida, LocalDateTime dataHora) {
        List<PacoteEstoque> abertos;
        if (d.pacoteAbertoId() != null) {
            PacoteEstoque p = em.find(PacoteEstoque.class, d.pacoteAbertoId(), LockModeType.PESSIMISTIC_WRITE);
            if (p == null || !p.getMaterial().getId().equals(material.getId())
                    || p.getStatus() != StatusPacote.ABERTO) {
                throw new RegraNegocioException("O pacote escolhido não está aberto para este material.");
            }
            abertos = List.of(p);
        } else {
            abertos = new ArrayList<>(
                    pacotes.bloquearPorStatus(em, material, StatusPacote.ABERTO, Integer.MAX_VALUE));
        }
        if (abertos.isEmpty()) {
            throw new RegraNegocioException("Não há pacote aberto de \"" + material.getNome()
                    + "\". Abra um pacote em \"Materiais em estoque\" antes de retirar unidades.");
        }
        long disponivel = abertos.stream().mapToLong(PacoteEstoque::getQuantidadeAtual).sum();
        if (d.unidades() > disponivel) {
            throw new RegraNegocioException("Estoque insuficiente: há " + disponivel + " unidade(s) "
                    + (d.pacoteAbertoId() != null ? "no pacote escolhido." : "nos pacotes abertos."));
        }
        int restante = d.unidades();
        for (PacoteEstoque p : abertos) {
            if (restante == 0) {
                break;
            }
            validarData(p, dataHora);
            int retirar = Math.min(restante, p.getQuantidadeAtual());
            p.retirarUnidades(retirar);
            saida.adicionarItem(p, retirar, false);
            restante -= retirar;
        }
    }

    private static void validarData(PacoteEstoque p, LocalDateTime dataSaida) {
        // comparação por minuto: os formulários não informam segundos
        if (dataSaida.isBefore(p.getEntrada().getDataHora().withSecond(0).withNano(0))) {
            throw new RegraNegocioException("A data da saída é anterior ao recebimento do pacote #" + p.getId() + ".");
        }
    }

    public Pagina<SaidaEstoque> historico(Filtro filtro, int pagina, int tamanho) {
        return JPAUtil.consultar(em -> saidas.pesquisar(em, filtro, pagina, tamanho));
    }

    public SaidaEstoque detalhar(Long id) {
        return JPAUtil.consultar(em -> saidas.buscarComItens(em, id));
    }

    public List<ConsumoMaterial> consumo(java.time.LocalDate de, java.time.LocalDate ate) {
        return JPAUtil.consultar(em ->
                saidas.consumoPorMaterial(em, de.atStartOfDay(), ate.plusDays(1).atStartOfDay()));
    }

    public List<RelatorioGeral> geral(java.time.LocalDate de, java.time.LocalDate ate) {
        return JPAUtil.consultar(em -> {
            LocalDateTime inicio = de.atStartOfDay();
            LocalDateTime fim = ate.plusDays(1).atStartOfDay();
            List<ConsumoMaterial> recebimentos = entradas.entradasPorMaterial(em, inicio, fim);
            List<ConsumoMaterial> retiradas = saidas.consumoPorMaterial(em, inicio, fim);
            Map<String, RelatorioGeral> combinado = new LinkedHashMap<>();
            for (ConsumoMaterial entrada : recebimentos) {
                String chave = entrada.material() + "\u0000" + entrada.tipo();
                combinado.put(chave, new RelatorioGeral(entrada.material(), entrada.tipo(), entrada.saidas(), 0L,
                        entrada.pacotes(), entrada.unidades(), 0L, 0L));
            }
            for (ConsumoMaterial saida : retiradas) {
                String chave = saida.material() + "\u0000" + saida.tipo();
                RelatorioGeral atual = combinado.get(chave);
                if (atual == null) {
                    combinado.put(chave, new RelatorioGeral(saida.material(), saida.tipo(), 0L, saida.saidas(),
                            0L, 0L, saida.pacotes(), saida.unidades()));
                } else {
                    combinado.put(chave, new RelatorioGeral(atual.material(), atual.tipo(), atual.entradas(), saida.saidas(),
                            atual.pacotesRecebidos(), atual.unidadesRecebidas(), saida.pacotes(), saida.unidades()));
                }
            }
            return combinado.values().stream()
                    .sorted(java.util.Comparator.comparing(RelatorioGeral::material,
                            String.CASE_INSENSITIVE_ORDER)).toList();
        });
    }
}
