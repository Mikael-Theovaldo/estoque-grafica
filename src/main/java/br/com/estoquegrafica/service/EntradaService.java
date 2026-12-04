package br.com.estoquegrafica.service;

import br.com.estoquegrafica.config.JPAUtil;
import br.com.estoquegrafica.model.*;
import br.com.estoquegrafica.repository.*;

public class EntradaService {
    public static final int MAXIMO_PACOTES = 5000;
    public static final int MAXIMO_UNIDADES = 10_000_000;

    private final MaterialRepository materiais = new MaterialRepository();
    private final EntradaRepository entradas = new EntradaRepository();
    private final PacoteEstoqueRepository pacotes = new PacoteEstoqueRepository();

    /** Grava a entrada e um registro para cada pacote, numa única transação. */
    public EntradaEstoque registrar(NovaEntrada d) {
        String nome = Validacao.obrigatorio(d.material(), "Material", 150);
        String tipo = Validacao.obrigatorio(d.tipo(), "Tipo", 80);
        String recebedor = Validacao.obrigatorio(d.recebedor(), "Recebedor", 120);
        String emissor = Validacao.obrigatorio(d.emissor(), "Emissor", 120);
        String obs = Validacao.limitado(d.observacoes(), "Observações", 1000);
        Validacao.data(d.dataHora());
        if (d.pacotes() <= 0 || d.unidadesPorPacote() <= 0) {
            throw new RegraNegocioException("Pacotes e unidades por pacote devem ser maiores que zero.");
        }
        if (d.pacotes() > MAXIMO_PACOTES || d.unidadesPorPacote() > MAXIMO_UNIDADES) {
            throw new RegraNegocioException("Limite por entrada: " + MAXIMO_PACOTES + " pacotes e "
                    + MAXIMO_UNIDADES + " unidades por pacote.");
        }
        return JPAUtil.emTransacao(em -> {
            if (entradas.existeChave(em, d.chaveOperacao())) {
                throw new RegraNegocioException("Esta entrada já foi registrada.");
            }
            Material material = materiais.buscarPorNome(em, nome).orElse(null);
            if (material == null) {
                material = new Material(nome, tipo);
                materiais.salvar(em, material);
            } else {
                material = materiais.bloquear(em, material.getId()).orElseThrow();
                if (!material.getTipo().equalsIgnoreCase(tipo)) {
                    throw new RegraNegocioException("\"" + material.getNome() + "\" está cadastrado com o tipo \""
                            + material.getTipo() + "\". Para mudar o tipo, edite o cadastro do material.");
                }
                material.setAtivo(true);
            }
            EntradaEstoque entrada = new EntradaEstoque(material, d.pacotes(), d.unidadesPorPacote(),
                    recebedor, emissor, d.dataHora(), obs, d.chaveOperacao());
            entradas.salvar(em, entrada);
            for (int i = 0; i < d.pacotes(); i++) {
                pacotes.salvar(em, new PacoteEstoque(entrada));
            }
            return entrada;
        });
    }

    public java.util.List<br.com.estoquegrafica.repository.ConsumoMaterial> entradasPorMaterial(
            java.time.LocalDate de, java.time.LocalDate ate) {
        return JPAUtil.consultar(em -> entradas.entradasPorMaterial(em,
                de.atStartOfDay(), ate.plusDays(1).atStartOfDay()));
    }

    public Pagina<EntradaEstoque> historico(Filtro filtro, int pagina, int tamanho) {
        return JPAUtil.consultar(em -> entradas.pesquisar(em, filtro, pagina, tamanho));
    }
}
