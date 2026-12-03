package br.com.estoquegrafica;

import br.com.estoquegrafica.config.DatabaseConfig;
import br.com.estoquegrafica.config.JPAUtil;
import br.com.estoquegrafica.model.*;
import br.com.estoquegrafica.repository.*;
import br.com.estoquegrafica.service.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes contra um PostgreSQL real. Só rodam com ESTOQUE_TESTE_DB_URL definida,
 * apontando para um banco SEPARADO, pois gravam dados de teste.
 */
@EnabledIfEnvironmentVariable(named = "ESTOQUE_TESTE_DB_URL", matches = ".+")
class EstoqueIntegracaoTest {
    private final EntradaService entradas = new EntradaService();
    private final SaidaService saidas = new SaidaService();
    private final EstoqueService estoque = new EstoqueService();
    private final MaterialService materiais = new MaterialService();

    @BeforeAll static void conectar() {
        DatabaseConfig base = DatabaseConfig.carregar();
        JPAUtil.iniciar(new DatabaseConfig(System.getenv("ESTOQUE_TESTE_DB_URL"), base.usuario(), base.senha()));
    }

    @AfterAll static void desconectar() { JPAUtil.encerrar(); }

    private static String chave() { return UUID.randomUUID().toString(); }

    private Long entrada(String nome, int pacotes, int unidades) {
        return entradas.registrar(new NovaEntrada(nome, "Papel", false, pacotes, unidades, LocalDateTime.now(),
                "Ana", "Fornecedor", "", chave())).getMaterial().getId();
    }

    private SaidaEstoque saida(Long material, int pacotes, int unidades, String chave) {
        return saidas.registrar(new NovaSaida(material, pacotes, unidades, null, LocalDateTime.now(),
                "Bruno", "Carla", "Cartazes", "Teste", chave));
    }

    private static String nome() { return "Teste " + UUID.randomUUID(); }

    @Test void exemploDaEspecificacao() {
        Long id = entrada(nome(), 10, 100);
        var pacotes = estoque.pacotesDoMaterial(id, false, 0, 25).itens();
        assertEquals(10, pacotes.size());
        estoque.marcarAberto(pacotes.get(0).getId(), true);
        estoque.marcarAberto(pacotes.get(1).getId(), true);
        saida(id, 0, 30, chave());

        Disponibilidade d = estoque.disponibilidade(id);
        assertEquals(8, d.pacotesFechados());
        assertEquals(2, d.pacotesAbertos());
        assertEquals(170, d.unidadesEmAbertos());
    }

    @Test void recusaExcessoSemAlterarNada() {
        Long id = entrada(nome(), 2, 50);
        assertThrows(RegraNegocioException.class, () -> saida(id, 3, 0, chave()));
        assertThrows(RegraNegocioException.class, () -> saida(id, 0, 1, chave()), "sem pacote aberto");
        estoque.marcarAberto(estoque.pacotesDoMaterial(id, false, 0, 25).itens().get(0).getId(), true);
        // saída mista com unidades demais: o pacote fechado também não pode ser baixado
        assertThrows(RegraNegocioException.class, () -> saida(id, 1, 51, chave()));
        Disponibilidade d = estoque.disponibilidade(id);
        assertEquals(1, d.pacotesFechados());
        assertEquals(50, d.unidadesEmAbertos());
    }

    @Test void saidaMistaEHistoricos() {
        String n = nome();
        Long id = entrada(n, 3, 20);
        estoque.marcarAberto(estoque.pacotesDoMaterial(id, false, 0, 25).itens().get(0).getId(), true);
        SaidaEstoque s = saida(id, 1, 20, chave());
        assertEquals(SituacaoSaida.MISTO, s.getSituacaoPacote());
        assertEquals(2, saidas.detalhar(s.getId()).getItens().size());
        assertEquals(1, estoque.pacotesDoMaterial(id, false, 0, 25).total());
        assertEquals(3, estoque.pacotesDoMaterial(id, true, 0, 25).total());

        Filtro f = new Filtro(n, "Papel", null, LocalDate.now(), LocalDate.now());
        assertEquals(1, entradas.historico(f, 0, 25).total());
        assertEquals(1, saidas.historico(new Filtro(n, null, "bru", null, null), 0, 25).total());
        assertEquals(1, estoque.posicao(n, "Papel", false, 0, 25).total());
        assertTrue(saidas.consumo(LocalDate.now(), LocalDate.now()).stream().anyMatch(c -> c.material().equals(n)));
        estoque.indicadores();
        assertThrows(RegraNegocioException.class, () -> materiais.excluir(id));
    }

    @Test void naoGravaOperacaoDuplicada() {
        Long id = entrada(nome(), 3, 10);
        String chave = chave();
        saida(id, 1, 0, chave);
        assertThrows(RegraNegocioException.class, () -> saida(id, 1, 0, chave));
        assertEquals(2, estoque.disponibilidade(id).pacotesFechados());
    }

    @Test void duasSaidasSimultaneasNaoConsomemOMesmoPacote() throws Exception {
        Long id = entrada(nome(), 1, 10);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch largada = new CountDownLatch(1);
        Callable<Boolean> tentativa = () -> {
            largada.await();
            try {
                saida(id, 1, 0, chave());
                return true;
            } catch (RegraNegocioException e) {
                return false;
            }
        };
        Future<Boolean> a = executor.submit(tentativa);
        Future<Boolean> b = executor.submit(tentativa);
        largada.countDown();
        assertNotEquals(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS));
        executor.shutdown();
    }

    @Test void crudDeMaterial() {
        Material m = materiais.cadastrar(nome(), "Outros", true);
        String novo = nome();
        materiais.editar(m.getId(), novo, "Ferramenta", true);
        assertEquals("Ferramenta", materiais.porNome(novo).orElseThrow().getTipo());
        assertTrue(materiais.excluir(m.getId()));
        assertTrue(materiais.porNome(novo).isEmpty());
    }
}
