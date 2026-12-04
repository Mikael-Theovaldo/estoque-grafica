package br.com.estoquegrafica.service;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Exportações usando apenas bibliotecas da plataforma Java. */
public class RelatorioExportador {
    public void csv(Path destino, List<String> cabecalho, List<List<String>> linhas) throws IOException {
        StringBuilder texto = new StringBuilder();
        texto.append(linhaCsv(cabecalho)).append('\n');
        for (List<String> linha : linhas) texto.append(linhaCsv(linha)).append('\n');
        Files.write(destino, ("\uFEFF" + texto).getBytes(StandardCharsets.UTF_8));
    }

    public void txt(Path destino, List<String> cabecalho, List<List<String>> linhas) throws IOException {
        txt(destino, cabecalho, linhas, "Relatório de estoque", "");
    }

    public void txt(Path destino, List<String> cabecalho, List<List<String>> linhas,
                    String titulo, String periodo) throws IOException {
        int[] larguras = larguras(cabecalho, linhas);
        StringBuilder texto = new StringBuilder();
        texto.append(titulo).append('\n');
        if (!periodo.isBlank()) texto.append(periodo).append('\n');
        texto.append("Registros: ").append(linhas.size()).append("\n\n");
        texto.append(linhaTexto(cabecalho, larguras)).append('\n');
        texto.append("-".repeat(Math.max(20, Arrays.stream(larguras).sum() + (larguras.length - 1) * 3))).append('\n');
        for (List<String> linha : linhas) texto.append(linhaTexto(linha, larguras)).append('\n');
        Files.write(destino, ("\uFEFF" + texto).getBytes(StandardCharsets.UTF_8));
    }

    public void rtf(Path destino, List<String> cabecalho, List<List<String>> linhas) throws IOException {
        rtf(destino, cabecalho, linhas, "Relatório de estoque", "");
    }

    public void rtf(Path destino, List<String> cabecalho, List<List<String>> linhas,
                    String titulo, String periodo) throws IOException {
        int[] larguras = larguras(cabecalho, linhas);
        int total = Arrays.stream(larguras).sum();
        StringBuilder texto = new StringBuilder("{\\rtf1\\ansi\\ansicpg1252\\deff0{\\fonttbl{\\f0 Calibri;}}\\viewkind4\\uc1 ");
        texto.append("\\pard\\qc\\b\\fs30 ").append(rtf(titulo)).append("\\b0\\fs20\\par ");
        if (!periodo.isBlank()) texto.append(rtf(periodo)).append("\\par ");
        texto.append("Registros: ").append(linhas.size()).append("\\par\\pard\\ql\\fs18\\par ");

        texto.append("\\trowd\\trgaph108\\trleft0");
        int posicao = 0;
        for (int largura : larguras) {
            posicao += largura * 110;
            texto.append("\\cellx").append(posicao);
        }
        texto.append("\\trhdr\\b\\cf1\\highlight2\\fs18 ");
        for (String valor : cabecalho) texto.append(rtf(valor)).append("\\cell ");
        texto.append("\\b0\\row");

        for (int i = 0; i < linhas.size(); i++) {
            texto.append("\\trowd\\trgaph108\\trleft0");
            posicao = 0;
            for (int largura : larguras) {
                posicao += largura * 110;
                texto.append("\\cellx").append(posicao);
            }
            if (i % 2 == 1) texto.append("\\highlight6 ");
            else texto.append("\\highlight1 ");
            for (String valor : linhas.get(i)) texto.append(rtf(valor)).append("\\cell ");
            texto.append("\\row");
        }
        texto.append("\\pard\\par ");
        texto.append("}");
        Files.write(destino, texto.toString().getBytes(StandardCharsets.UTF_8));
    }

    public void pdf(Path destino, List<String> cabecalho, List<List<String>> linhas) throws IOException {
        pdf(destino, cabecalho, linhas, "Relatório de estoque", "");
    }

    public void pdf(Path destino, List<String> cabecalho, List<List<String>> linhas,
                    String titulo, String periodo) throws IOException {
        final int larguraPagina= 595, margem = 36, alturaLinha = 22;
        final int larguraConteudo = larguraPagina - margem * 2;
        int[] larguras = larguras(cabecalho, linhas);
        int[] largurasPdf = new int[larguras.length];
        int larguraTelaTotal = Arrays.stream(largurasTela(cabecalho)).sum();
        int usado = 0;
        for (int i = 0; i < larguras.length; i++) {
            if (i == larguras.length - 1) largurasPdf[i] = larguraConteudo - usado;
            else {
                largurasPdf[i] = largurasTela(cabecalho)[i] * larguraConteudo / larguraTelaTotal;
                usado += largurasPdf[i];
            }
        }

        List<String> paginas = new ArrayList<>();
        int linhasPorPagina = 28;
        for (int inicio = 0; inicio < linhas.size(); inicio += linhasPorPagina) {
            int fim = Math.min(linhas.size(), inicio + linhasPorPagina);
            StringBuilder content = new StringBuilder();
            content.append("0.20 0.20 0.20 rg BT /F1-B 13 Tf 36 810 Td (").append(pdf(titulo)).append(") Tj ET\n");
            if (!periodo.isBlank()) content.append("0.20 0.20 0.20 rg BT /F1 8 Tf 36 790 Td (").append(pdf(periodo)).append(") Tj ET\n");
            int y = 765;
            int x = margem;
            for (int i = 0; i < cabecalho.size(); i++) {
                content.append("0.20 0.40 0.65 rg ");
                content.append(String.format("%d %d %d %d re f\n", x, y - alturaLinha, largurasPdf[i], alturaLinha));
                content.append("1 1 1 rg BT /F1-B 8 Tf ").append(x + 4).append(' ').append(y - 14).append(" Td (")
                        .append(pdf(cabecalho.get(i))).append(") Tj ET\n");
                x += largurasPdf[i];
            }
            y -= alturaLinha;

            for (int r = inicio; r < fim; r++) {
                y -= alturaLinha;
                x = margem;
                for (int i = 0; i < linhas.get(r).size(); i++) {
                    content.append((r % 2 == 0 ? "0.94 0.97 1.00 rg " : "0.86 0.92 0.96 rg "))
                            .append(String.format("%d %d %d %d re f\n", x, y - alturaLinha, largurasPdf[i], alturaLinha));
                    content.append("0.20 0.20 0.20 rg\nBT /F1 8 Tf ").append(x + 4).append(' ').append(y - 14).append(" Td (")
                            .append(pdf(linhas.get(r).get(i))).append(") Tj ET\n");
                    x += largurasPdf[i];
                }
            }
            paginas.add(content.toString());
        }
        if (paginas.isEmpty()) paginas.add("BT /F1 10 Tf 36 790 Td (Nenhum registro.) Tj ET");

        List<String> objetos = new ArrayList<>();
        objetos.add("<< /Type /Catalog /Pages 2 0 R >>");
        StringBuilder paginasKids = new StringBuilder();
        int primeiraPaginaObj = 5;
        for (int i = 0; i < paginas.size(); i++) {
            paginasKids.append(primeiraPaginaObj + i * 2).append(" 0 R ");
        }
        objetos.add("<< /Type /Pages /Kids [" + paginasKids + "] /Count " + paginas.size() + " >>");
        objetos.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
        objetos.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");

        for (int i = 0; i < paginas.size(); i++) {
            objetos.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R /F1-B 4 0 R >> >> /Contents "
                    + (6 + i * 2) + " 0 R >>");
            String stream = paginas.get(i);
            objetos.add("<< /Length " + stream.getBytes(StandardCharsets.ISO_8859_1).length
                    + " >>\nstream\n" + stream + "\nendstream");
        }

        ByteBuffer out = ByteBuffer.allocate(headerSize() + 20000 + paginas.stream().mapToInt(p -> p.length() * 2).sum());
        out.put("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));
        int[] offsets = new int[objetos.size() + 1];
        for (int i = 0; i < objetos.size(); i++) {
            offsets[i + 1] = out.position();
            out.put((i + 1 + " 0 obj\n" + objetos.get(i) + "\nendobj\n").getBytes(StandardCharsets.ISO_8859_1));
        }
        int xref = out.position();
        StringBuilder xrefTexto = new StringBuilder("xref\n0 " + (objetos.size() + 1) + "\n0000000000 65535 f \n");
        for (int i = 1; i <= objetos.size(); i++) xrefTexto.append(String.format("%010d 00000 n \n", offsets[i]));
        xrefTexto.append("trailer\n<< /Size ").append(objetos.size() + 1).append(" /Root 1 0 R >>\nstartxref\n")
                .append(xref).append("\n%%EOF\n");
        out.put(xrefTexto.toString().getBytes(StandardCharsets.ISO_8859_1));
        Files.write(destino, Arrays.copyOf(out.array(), out.position()));
    }

    private static int headerSize() { return 9; }

    private static int[] largurasTela(List<String> cabecalho) {
        int[] larguras = new int[cabecalho.size()];
        for (int i = 0; i < cabecalho.size(); i++) {
            larguras[i] = switch (cabecalho.get(i)) {
                case "Material" -> 240;
                case "Tipo" -> 140;
                case "Nº de entradas", "Nº de saídas", "Nº entradas", "Nº saídas" -> 120;
                case "Pacotes recebidos", "Pacotes fechados", "Pac. recebidos", "Pac. retirados" -> 130;
                case "Unidades por pacote", "Unidades avulsas", "Un. recebidas", "Un. retiradas" -> 150;
                default -> 120;
            };
        }
        return larguras;
    }

    private static int[] larguras(List<String> cabecalho, List<List<String>> linhas) {
        int[] larguras = new int[cabecalho.size()];
        for (int i = 0; i < cabecalho.size(); i++) {
            larguras[i] = cabecalho.get(i).length();
            for (List<String> linha : linhas) if (i < linha.size()) larguras[i] = Math.max(larguras[i], linha.get(i).length());
            larguras[i] = Math.min(larguras[i], 24);
        }
        return larguras;
    }

    private static String linhaTexto(List<String> valores, int[] larguras) {
        StringBuilder linha = new StringBuilder();
        for (int i = 0; i < larguras.length; i++) {
            String valor = i < valores.size() ? (valores.get(i) == null ? "" : valores.get(i)) : "";
            if (valor.length() > larguras[i]) valor = valor.substring(0, larguras[i] - 1) + "…";
            linha.append(String.format("%-" + larguras[i] + "s", valor));
            if (i < larguras.length - 1) linha.append("   ");
        }
        return linha.toString();
    }

    private static String linhaCsv(List<String> valores) {
        List<String> escapados = new ArrayList<>();
        for (String valor : valores) {
            String texto = valor == null ? "" : valor;
            escapados.add("\"" + texto.replace("\"", "\"\"") + "\"");
        }
        return String.join(";", escapados);
    }

    private static String rtf(String valor) {
        if (valor == null) return "";
        StringBuilder texto = new StringBuilder();
        for (char c : valor.toCharArray()) {
            if (c == '\\') texto.append("\\\\");
            else if (c == '{') texto.append("\\{");
            else if (c == '}') texto.append("\\}");
            else if (c <= 127) texto.append(c);
            else {
                int codigo = c > 32767 ? c - 65536 : c;
                texto.append("\\u").append(codigo).append('?');
            }
        }
        return texto.toString();
    }

    private static String pdf(String valor) {
        String texto = valor == null ? "" : valor;
        texto = texto.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
        texto = texto.replace("á", "\\341").replace("à", "\\340").replace("â", "\\342")
                .replace("ã", "\\343").replace("é", "\\351").replace("ê", "\\352")
                .replace("í", "\\355").replace("ó", "\\363").replace("ô", "\\364")
                .replace("õ", "\\365").replace("ú", "\\372").replace("ç", "\\347")
                .replace("Á", "\\301").replace("É", "\\311").replace("Í", "\\315")
                .replace("Ó", "\\323").replace("Ú", "\\332").replace("Ç", "\\307")
                .replace("º", "\\272").replace("ª", "\\252").replace("—", "-");
        return texto.replaceAll("[^\\x20-\\x7E\\\\]", "?");
    }
}
