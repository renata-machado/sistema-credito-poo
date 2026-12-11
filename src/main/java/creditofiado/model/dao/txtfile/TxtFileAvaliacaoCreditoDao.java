package creditofiado.model.dao.txtfile;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.Cliente;
import creditofiado.model.Entidade;
import creditofiado.model.PoliticaCredito;
import creditofiado.model.dao.AvaliacaoCreditoDao;
import creditofiado.model.dao.DaoFactory;
import creditofiado.util.UtilArquivoTxt;
import creditofiado.util.UtilConstantes;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TxtFileAvaliacaoCreditoDao implements AvaliacaoCreditoDao {

  private static final int INDICE_INICIO_REGISTROS = 3;
  private static final int LINHAS_POR_REGISTRO = 13;

  private List<String> lerArquivo() {
    return UtilArquivoTxt.lerLinhasArquivo(
            UtilConstantes.CAMINHO_ARQUIVO_AVALIACAO_CREDITO, "avaliações de crédito");
  }

  private boolean obterRegistrosDeListaDeLinhas(List<String> linhas,
          ArrayList<AvaliacaoCredito> lista,
          boolean pararEmId,
          AvaliacaoCredito regProcurado) {
    if (linhas == null || linhas.size() < 2) {
      return false;
    }
    int numRegistros = Integer.parseInt(linhas.get(1).trim());
    DaoFactory factory = DaoFactory.getDaoFactoryDeArquivoConfig();
    for (int indRegistro = 0; indRegistro < numRegistros; ++indRegistro) {
      int pos = INDICE_INICIO_REGISTROS + LINHAS_POR_REGISTRO * indRegistro;
      int id = Integer.parseInt(linhas.get(pos).trim());
      if (pararEmId && id != regProcurado.getId()) {
        continue;
      }
      int idCliente = Integer.parseInt(linhas.get(pos + 1).trim());
      int idPolitica = Integer.parseInt(linhas.get(pos + 2).trim());
      Date dataAvaliacao = UtilArquivoTxt.parseDataArquivo(linhas.get(pos + 3));
      double notaPontualidade = Double.parseDouble(linhas.get(pos + 4).trim());
      double notaComprometimento = Double.parseDouble(linhas.get(pos + 5).trim());
      double notaRelacionamento = Double.parseDouble(linhas.get(pos + 6).trim());
      double notaCadastroExterno = Double.parseDouble(linhas.get(pos + 7).trim());
      int escoreFinal = Integer.parseInt(linhas.get(pos + 8).trim());
      String semaforo = linhas.get(pos + 9);
      double limiteSugerido = Double.parseDouble(linhas.get(pos + 10).trim());
      String decisaoLojista = linhas.get(pos + 11);
      String justificativa = linhas.get(pos + 12);

      Cliente cliente = factory.getClienteDao().buscar(new Cliente(idCliente));
      PoliticaCredito politica = factory.getPoliticaCreditoDao().buscar(new PoliticaCredito(idPolitica));

      if (!pararEmId) {
        AvaliacaoCredito avaliacao = new AvaliacaoCredito(
                id, cliente, politica, dataAvaliacao, notaPontualidade, notaComprometimento,
                notaRelacionamento, notaCadastroExterno, escoreFinal, semaforo,
                limiteSugerido, decisaoLojista, justificativa);
        lista.add(avaliacao);
      } else {
        regProcurado.setCliente(cliente);
        regProcurado.setPolitica(politica);
        regProcurado.setDataAvaliacao(dataAvaliacao);
        regProcurado.setNotaPontualidade(notaPontualidade);
        regProcurado.setNotaComprometimento(notaComprometimento);
        regProcurado.setNotaRelacionamento(notaRelacionamento);
        regProcurado.setNotaCadastroExterno(notaCadastroExterno);
        regProcurado.setEscoreFinal(escoreFinal);
        regProcurado.setSemaforo(semaforo);
        regProcurado.setLimiteSugerido(limiteSugerido);
        regProcurado.setDecisaoLojista(decisaoLojista);
        regProcurado.setJustificativa(justificativa);
        return true;
      }
    }
    return false;
  }

  private boolean salvarListaEmArquivo(ArrayList<AvaliacaoCredito> lista) {
    try (PrintWriter pw = UtilArquivoTxt.abrirParaEscrita(
            UtilConstantes.CAMINHO_ARQUIVO_AVALIACAO_CREDITO)) {
      pw.println(UtilConstantes.CABECALHO_NUM_REGISTROS);
      pw.println(lista.size());
      pw.println(UtilConstantes.CABECALHO_REGISTROS);
      for (AvaliacaoCredito r : lista) {
        pw.println(r.getId());
        pw.println(r.getCliente() != null ? r.getCliente().getId() : -1);
        pw.println(r.getPolitica() != null ? r.getPolitica().getId() : -1);
        pw.println(UtilArquivoTxt.formatarDataArquivo(r.getDataAvaliacao()));
        pw.println(r.getNotaPontualidade());
        pw.println(r.getNotaComprometimento());
        pw.println(r.getNotaRelacionamento());
        pw.println(r.getNotaCadastroExterno());
        pw.println(r.getEscoreFinal());
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getSemaforo()));
        pw.println(r.getLimiteSugerido());
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getDecisaoLojista()));
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getJustificativa()));
      }
      return true;
    } catch (IOException ex) {
      System.err.println("Falha ao escrever no arquivo de avaliações de crédito: " + ex.getMessage());
    }
    return false;
  }

  @Override
  public ArrayList<AvaliacaoCredito> getLista() {
    List<String> listaLinhas = lerArquivo();
    ArrayList<AvaliacaoCredito> listaRegistros = new ArrayList<>();
    if (listaLinhas != null) {
      obterRegistrosDeListaDeLinhas(listaLinhas, listaRegistros, false, null);
    }
    return listaRegistros;
  }

  @Override
  public AvaliacaoCredito buscar(Entidade avaliacao) {
    if (avaliacao == null) {
      return null;
    }
    List<String> listaLinhas = lerArquivo();
    AvaliacaoCredito regProcurado = new AvaliacaoCredito(avaliacao.getId());
    boolean encontrado = obterRegistrosDeListaDeLinhas(listaLinhas, null, true, regProcurado);
    return encontrado ? regProcurado : null;
  }

  @Override
  public boolean inserir(AvaliacaoCredito avaliacao) {
    ArrayList<AvaliacaoCredito> lista = getLista();
    int maiorId = UtilArquivoTxt.obterMaiorId(lista);
    avaliacao.setId(maiorId + 1);
    lista.add(avaliacao);
    return salvarListaEmArquivo(lista);
  }

  @Override
  public boolean alterar(AvaliacaoCredito avaliacao) {
    ArrayList<AvaliacaoCredito> lista = getLista();
    for (AvaliacaoCredito r : lista) {
      if (r.getId() == avaliacao.getId()) {
        r.setCliente(avaliacao.getCliente());
        r.setPolitica(avaliacao.getPolitica());
        r.setDataAvaliacao(avaliacao.getDataAvaliacao());
        r.setNotaPontualidade(avaliacao.getNotaPontualidade());
        r.setNotaComprometimento(avaliacao.getNotaComprometimento());
        r.setNotaRelacionamento(avaliacao.getNotaRelacionamento());
        r.setNotaCadastroExterno(avaliacao.getNotaCadastroExterno());
        r.setEscoreFinal(avaliacao.getEscoreFinal());
        r.setSemaforo(avaliacao.getSemaforo());
        r.setLimiteSugerido(avaliacao.getLimiteSugerido());
        r.setDecisaoLojista(avaliacao.getDecisaoLojista());
        r.setJustificativa(avaliacao.getJustificativa());
        return salvarListaEmArquivo(lista);
      }
    }
    return false;
  }

  @Override
  public boolean excluir(Entidade avaliacao) {
    if (avaliacao == null) {
      return false;
    }
    ArrayList<AvaliacaoCredito> lista = getLista();
    for (int i = 0; i < lista.size(); ++i) {
      if (lista.get(i).getId() == avaliacao.getId()) {
        lista.remove(i);
        return salvarListaEmArquivo(lista);
      }
    }
    return false;
  }
}
