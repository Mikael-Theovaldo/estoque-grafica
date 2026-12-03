package br.com.estoquegrafica.util;

import br.com.estoquegrafica.model.RegraNegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public final class DateTimeUtil {
    public static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    private DateTimeUtil() { }

    public static String formatar(LocalDateTime valor) { return DATA_HORA.format(valor); }

    public static LocalDate data(String texto) {
        try {
            return LocalDate.parse(texto.trim(), DATA);
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Data inválida: use o formato dd/mm/aaaa.");
        }
    }

    public static LocalDateTime combinar(String data, String hora) {
        try {
            return LocalDateTime.of(data(data == null ? "" : data), LocalTime.parse(hora.trim(), HORA));
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Hora inválida: use o formato hh:mm (24 horas).");
        }
    }
}
