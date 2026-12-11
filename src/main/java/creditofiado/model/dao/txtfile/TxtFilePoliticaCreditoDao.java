package creditofiado.model.dao.txtfile;

import creditofiado.model.Entidade;
import creditofiado.model.PoliticaCredito;
import creditofiado.model.dao.PoliticaCreditoDao;
import creditofiado.util.UtilArquivoTxt;
import creditofiado.util.UtilConstantes;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class TxtFilePoliticaCreditoDao implements PoliticaCreditoDao {

  private static final int INDICE_INICIO_REGISTROS = 3;
  private static final int LINHAS_POR_REGISTRO = 12;

  private List<String> lerArquivo() {
    return UtilArquivoTxt.lerLinhasArquivo(
            UtilConstantes.CAMINHO_ARQUIVO_POLITICA_CREDITO, "políticas de crédito");
  }

  private boolean obterRegistrosDeListaDeLinhas(List<String> linhas,
          ArrayList<PoliticaCredito> lista,
          boolean pararEmId,
          PoliticaCredito regProcurado) {
    if (linhas == null || linhas.size() < 2) {
      return false;
    }
    int numRegistros = Integer.parseInt(linhas.get(1).trim());
    for (int indRegistro = 0; indRegistro < numRegistros; ++indRegistro) {
      int pos = INDICE_INICIO_REGISTROS + LINHAS_POR_REGISTRO * indRegistro;
      int id = Integer.parseInt(linhas.get(pos).trim());
      String nome = linhas.get(pos + 1);
      double pesoPontualidade = Double.parseDouble(linhas.get(pos + 2).trim());
      double pesoComprometimento = Double.parseDouble(linhas.get(pos + 3).trim());
      double pesoRelacionamento = Double.parseDouble(linhas.get(pos + 4).trim());
      double pesoCadastroExterno = Double.parseDouble(linhas.get(pos + 5).trim());
      int corteVerde = Integer.parseInt(linhas.get(pos + 6).trim());
      int corteAmarelo = Integer.parseInt(linhas.get(pos + 7).trim());
      double percentualLimiteVerde = Double.parseDouble(linhas.get(pos + 8).trim());
      double percentualLimiteAmarelo = Double.parseDouble(linhas.get(pos + 9).trim());
      int diasBloqueioAtraso = Integer.parseInt(linhas.get(pos + 10).trim());
      double tetoMaximoAbsoluto = Double.parseDouble(linhas.get(pos + 11).trim());

      if (!pararEmId) {
        PoliticaCredito politica = new PoliticaCredito(
                id, nome, pesoPontualidade, pesoComprometimento, pesoRelacionamento,
                pesoCadastroExterno, corteVerde, corteAmarelo, percentualLimiteVerde,
                percentualLimiteAmarelo, diasBloqueioAtraso, tetoMaximoAbsoluto);
        lista.add(politica);
      } else if (id == regProcurado.getId()) {
        regProcurado.setNome(nome);
        regProcurado.setPesoPontualidade(pesoPontualidade);
        regProcurado.setPesoComprometimento(pesoComprometimento);
        regProcurado.setPesoRelacionamento(pesoRelacionamento);
        regProcurado.setPesoCadastroExterno(pesoCadastroExterno);
        regProcurado.setCorteVerde(corteVerde);
        regProcurado.setCorteAmarelo(corteAmarelo);
        regProcurado.setPercentualLimiteVerde(percentualLimiteVerde);
        regProcurado.setPercentualLimiteAmarelo(percentualLimiteAmarelo);
        regProcurado.setDiasBloqueioAtraso(diasBloqueioAtraso);
        regProcurado.setTetoMaximoAbsoluto(tetoMaximoAbsoluto);
        return true;
      }
    }
    return false;
  }

  private boolean salvarListaEmArquivo(ArrayList<PoliticaCredito> lista) {
    try (PrintWriter pw = UtilArquivoTxt.abrirParaEscrita(
            UtilConstantes.CAMINHO_ARQUIVO_POLITICA_CREDITO)) {
      pw.println(UtilConstantes.CABECALHO_NUM_REGISTROS);
      pw.println(lista.size());
      pw.println(UtilConstantes.CABECALHO_REGISTROS);
      for (PoliticaCredito r : lista) {
        pw.println(r.getId());
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getNome()));
        pw.println(r.getPesoPontualidade());
        pw.println(r.getPesoComprometimento());
        pw.println(r.getPesoRelacionamento());
        pw.println(r.getPesoCadastroExterno());
        pw.println(r.getCorteVerde());
        pw.println(r.getCorteAmarelo());
        pw.println(r.getPercentualLimiteVerde());
        pw.println(r.getPercentualLimiteAmarelo());
        pw.println(r.getDiasBloqueioAtraso());
        pw.println(r.getTetoMaximoAbsoluto());
      }
      return true;
    } catch (IOException ex) {
      System.err.println("Falha ao escrever no arquivo de políticas de crédito: " + ex.getMessage());
    }
    return false;
  }

  @Override
  public ArrayList<PoliticaCredito> getLista() {
    List<String> listaLinhas = lerArquivo();
    ArrayList<PoliticaCredito> listaRegistros = new ArrayList<>();
    if (listaLinhas != null) {
      obterRegistrosDeListaDeLinhas(listaLinhas, listaRegistros, false, null);
    }
    return listaRegistros;
  }

  @Override
  public PoliticaCredito buscar(Entidade politica) {
    if (politica == null) {
      return null;
    }
    List<String> listaLinhas = lerArquivo();
    PoliticaCredito regProcurado = new PoliticaCredito(politica.getId());
    boolean encontrado = obterRegistrosDeListaDeLinhas(listaLinhas, null, true, regProcurado);
    return encontrado ? regProcurado : null;
  }

  @Override
  public boolean inserir(PoliticaCredito politica) {
    ArrayList<PoliticaCredito> lista = getLista();
    int maiorId = UtilArquivoTxt.obterMaiorId(lista);
    politica.setId(maiorId + 1);
    lista.add(politica);
    return salvarListaEmArquivo(lista);
  }

  @Override
  public boolean alterar(PoliticaCredito politica) {
    ArrayList<PoliticaCredito> lista = getLista();
    for (PoliticaCredito r : lista) {
      if (r.getId() == politica.getId()) {
        r.setNome(politica.getNome());
        r.setPesoPontualidade(politica.getPesoPontualidade());
        r.setPesoComprometimento(politica.getPesoComprometimento());
        r.setPesoRelacionamento(politica.getPesoRelacionamento());
        r.setPesoCadastroExterno(politica.getPesoCadastroExterno());
        r.setCorteVerde(politica.getCorteVerde());
        r.setCorteAmarelo(politica.getCorteAmarelo());
        r.setPercentualLimiteVerde(politica.getPercentualLimiteVerde());
        r.setPercentualLimiteAmarelo(politica.getPercentualLimiteAmarelo());
        r.setDiasBloqueioAtraso(politica.getDiasBloqueioAtraso());
        r.setTetoMaximoAbsoluto(politica.getTetoMaximoAbsoluto());
        return salvarListaEmArquivo(lista);
      }
    }
    return false;
  }

  @Override
  public boolean excluir(Entidade politica) {
    if (politica == null) {
      return false;
    }
    ArrayList<PoliticaCredito> lista = getLista();
    for (int i = 0; i < lista.size(); ++i) {
      if (lista.get(i).getId() == politica.getId()) {
        lista.remove(i);
        return salvarListaEmArquivo(lista);
      }
    }
    return false;
  }
}
