package br.com.estoquegrafica.service;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Exportação simples usando apenas bibliotecas da plataforma Java. */
public class RelatorioExportador {
    public void csv(Path destino, List<String> cabecalho, List<List<String>> linhas) throws IOException {
        StringBuilder texto = new StringBuilder();
        texto.append(linhaCsv(cabecalho)).append('\n');
        for (List<String> linha : linhas) texto.append(linhaCsv(linha)).append('\n');
        Files.writeString(destino, texto, StandardCharsets.UTF_8);
    }

    public void txt(Path destino, List<String> cabecalho, List<List<String>> linhas) throws IOException {
        StringBuilder texto = new StringBuilder();
        texto.append(String.join("\t", cabecalho)).append('\n');
        for (List<String> linha : linhas) texto.append(String.join("\t", linha)).append('\n');
        Files.writeString(destino, texto, StandardCharsets.UTF_8);
    }

    public void rtf(Path destino, List<String> cabecalho, List<List<String>> linhas) throws IOException {
        StringBuilder texto = new StringBuilder("{\\rtf1\\ansi\\deff0 ");
        texto.append("\\b ").append(rtf(cabecalho)).append("\\b0\\par\n");
        for (List<String> linha : linhas) texto.append(rtf(linha)).append("\\par\n");
        texto.append('}');
        Files.writeString(destino, texto, StandardCharsets.UTF_8);
    }

    public void pdf(Path destino, List<String> cabecalho, List<List<String>> linhas) throws IOException {
        List<String> objetos = new ArrayList<>();
        objetos.add("<< /Type /Catalog /Pages 2 0 R >>");
        objetos.add("<< /Type /Pages /Kids [3 0 R] /Count 1 >>");
        StringBuilder content = new StringBuilder("BT /F1 9 Tf 40 800 Td 14 TL\n");
        content.append("(").append(pdf(String.join(" | ", cabecalho))).append(") Tj T*\n");
        for (List<String> linha : linhas) {
            content.append("(").append(pdf(String.join(" | ", linha))).append(") Tj T*\n");
        }
        content.append("ET");
        String stream = content.toString();
        objetos.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>");
        objetos.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");
        objetos.add("<< /Length " + stream.getBytes(StandardCharsets.UTF_8).length + " >>\nstream\n" + stream + "\nendstream");

        byte[] header = "%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1);
        ByteBuffer out = ByteBuffer.allocate(header.length + 20000 + stream.length() * 2);
        out.put(header);
        int[] offsets = new int[objetos.size() + 1];
        for (int i = 0; i < objetos.size(); i++) {
            offsets[i + 1] = out.position();
            out.put((i + 1 + " 0 obj\n" + objetos.get(i) + "\nendobj\n").getBytes(StandardCharsets.ISO_8859_1));
        }
        int xref = out.position();
        StringBuilder xrefTexto = new StringBuilder("xref\n0 " + (objetos.size() + 1) + "\n0000000000 65535 f \n");
        for (int i = 1; i <= objetos.size(); i++) {
            xrefTexto.append(String.format("%010d 00000 n \n", offsets[i]));
        }
        xrefTexto.append("trailer\n<< /Size ").append(objetos.size() + 1).append(" /Root 1 0 R >>\nstartxref\n")
                .append(xref).append("\n%%EOF\n");
        out.put(xrefTexto.toString().getBytes(StandardCharsets.ISO_8859_1));
        Files.write(destino, java.util.Arrays.copyOf(out.array(), out.position()));
    }

    private static String linhaCsv(List<String> valores) {
        List<String> escapados = new ArrayList<>();
        for (String valor : valores) {
            String texto = valor == null ? "" : valor;
            escapados.add("\"" + texto.replace("\"", "\"\"") + "\"");
        }
        return String.join(";", escapados);
    }

    private static String rtf(List<String> valores) {
        return String.join("\\tab ", valores.stream().map(RelatorioExportador::rtf).toList());
    }

    private static String rtf(String valor) {
        return (valor == null ? "" : valor).replace("\\", "\\\\").replace("{", "\\{").replace("}", "\\}");
    }

    private static String pdf(String valor) {
        String texto = valor == null ? "" : valor;
        texto = texto.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
        return texto.replaceAll("[^\\x20-\\x7E]", "?");
    }
}
