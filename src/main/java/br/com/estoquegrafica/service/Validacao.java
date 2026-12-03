package br.com.estoquegrafica.service;

import br.com.estoquegrafica.model.RegraNegocioException;
import java.time.LocalDateTime;

final class Validacao {
    private Validacao() { }

    static String obrigatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new RegraNegocioException("Preencha o campo \"" + campo + "\".");
        }
        return limitado(valor, campo, maximo);
    }

    static String limitado(String valor, String campo, int maximo) {
        String texto = valor == null ? "" : valor.trim();
        if (texto.length() > maximo) {
            throw new RegraNegocioException("O campo \"" + campo + "\" aceita no máximo " + maximo + " caracteres.");
        }
        return texto;
    }

    static void data(LocalDateTime dataHora) {
        if (dataHora == null) {
            throw new RegraNegocioException("Informe a data e a hora.");
        }
        if (dataHora.isAfter(LocalDateTime.now().plusMinutes(5))) {
            throw new RegraNegocioException("A data e a hora não podem estar no futuro.");
        }
    }
}
