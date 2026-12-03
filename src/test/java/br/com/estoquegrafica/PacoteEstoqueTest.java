package br.com.estoquegrafica;

import br.com.estoquegrafica.model.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

/** Regras do pacote individual (não precisam de banco). */
class PacoteEstoqueTest {

    private static PacoteEstoque pacoteDe(int unidades) {
        Material m = new Material("Papel Couchê", "Papel", false);
        return new PacoteEstoque(new EntradaEstoque(m, 1, unidades, "Ana", "Fornecedor",
                LocalDateTime.now(), "", "chave"));
    }

    @Test void nascidoFechadoECheio() {
        PacoteEstoque p = pacoteDe(100);
        assertEquals(StatusPacote.FECHADO, p.getStatus());
        assertEquals(100, p.getQuantidadeAtual());
    }

    @Test void naoRetiraUnidadesDePacoteFechado() {
        PacoteEstoque p = pacoteDe(100);
        assertThrows(RegraNegocioException.class, () -> p.retirarUnidades(1));
        assertEquals(100, p.getQuantidadeAtual());
    }

    @Test void retiradaParcialEEsgotamento() {
        PacoteEstoque p = pacoteDe(100);
        p.abrir();
        p.retirarUnidades(30);
        assertEquals(70, p.getQuantidadeAtual());
        assertThrows(RegraNegocioException.class, () -> p.retirarUnidades(71));
        assertThrows(RegraNegocioException.class, () -> p.retirarUnidades(-1));
        assertThrows(RegraNegocioException.class, p::fechar);
        p.retirarUnidades(70);
        assertEquals(StatusPacote.ESGOTADO, p.getStatus());
        assertThrows(RegraNegocioException.class, p::abrir);
    }

    @Test void desfazAberturaSemConsumo() {
        PacoteEstoque p = pacoteDe(10);
        p.abrir();
        p.fechar();
        assertEquals(StatusPacote.FECHADO, p.getStatus());
    }
}
