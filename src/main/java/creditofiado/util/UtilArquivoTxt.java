package creditofiado.util;

import creditofiado.model.Entidade;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public final class UtilArquivoTxt {

  private UtilArquivoTxt() {
  }

  public static List<String> lerLinhasArquivo(String caminhoArquivo, String descricaoEntidade) {
    List<String> listaLinhas = new ArrayList<>();
    try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(new FileInputStream(caminhoArquivo), StandardCharsets.UTF_8))) {
      String linha;
      while ((linha = reader.readLine()) != null) {
        listaLinhas.add(linha);
      }
      return listaLinhas;
    } catch (FileNotFoundException ex) {
      System.err.println("Aviso: arquivo de " + descricaoEntidade + " não encontrado em " + caminhoArquivo);
    } catch (IOException ex) {
      System.err.println("Erro ao ler arquivo de " + descricaoEntidade + ": " + ex.getMessage());
    }
    return null;
  }

  public static PrintWriter abrirParaEscrita(String caminhoArquivo) throws IOException {
    File arquivo = new File(caminhoArquivo);
    File pastaPai = arquivo.getParentFile();
    if (pastaPai != null && !pastaPai.exists()) {
      pastaPai.mkdirs();
    }
    return new PrintWriter(
            new OutputStreamWriter(new FileOutputStream(arquivo), StandardCharsets.UTF_8));
  }

  public static int obterMaiorId(List<? extends Entidade> lista) {
    int maiorId = 0;
    for (Entidade item : lista) {
      if (item.getId() > maiorId) {
        maiorId = item.getId();
      }
    }
    return maiorId;
  }

  public static String sanitizarTexto(String texto) {
    if (texto == null) {
      return "";
    }
    return texto.replace("\r", " ").replace("\n", " ").trim();
  }

  public static String formatarDataArquivo(Date data) {
    if (data == null) {
      return UtilConstantes.MARCADOR_NULO;
    }
    SimpleDateFormat df = new SimpleDateFormat(UtilConstantes.FORMATO_DATA_ARQUIVO);
    return df.format(data);
  }

  public static Date parseDataArquivo(String texto) {
    if (texto == null || texto.trim().isEmpty()
            || UtilConstantes.MARCADOR_NULO.equalsIgnoreCase(texto.trim())) {
      return null;
    }
    SimpleDateFormat df = new SimpleDateFormat(UtilConstantes.FORMATO_DATA_ARQUIVO);
    df.setLenient(false);
    try {
      return df.parse(texto.trim());
    } catch (ParseException ex) {
      System.err.println("Erro ao converter data do arquivo: '" + texto + "'");
      return null;
    }
  }
}
