package creditofiado.model.dao.txtfile;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.Cliente;
import creditofiado.model.Entidade;
import creditofiado.model.VendaPrazo;
import creditofiado.model.dao.DaoFactory;
import creditofiado.model.dao.VendaPrazoDao;
import creditofiado.util.UtilArquivoTxt;
import creditofiado.util.UtilConstantes;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TxtFileVendaPrazoDao implements VendaPrazoDao {

  private static final int INDICE_INICIO_REGISTROS = 3;
  private static final int LINHAS_POR_REGISTRO = 10;

  private List<String> lerArquivo() {
    return UtilArquivoTxt.lerLinhasArquivo(
            UtilConstantes.CAMINHO_ARQUIVO_VENDA_PRAZO, "vendas a prazo");
  }

  private boolean obterRegistrosDeListaDeLinhas(List<String> linhas,
          ArrayList<VendaPrazo> lista,
          boolean pararEmId,
          VendaPrazo regProcurado) {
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
      int idAvaliacao = Integer.parseInt(linhas.get(pos + 2).trim());
      Date dataCompra = UtilArquivoTxt.parseDataArquivo(linhas.get(pos + 3));
      Date dataVencimento = UtilArquivoTxt.parseDataArquivo(linhas.get(pos + 4));
      Date dataQuitacao = UtilArquivoTxt.parseDataArquivo(linhas.get(pos + 5));
      double valor = Double.parseDouble(linhas.get(pos + 6).trim());
      String status = linhas.get(pos + 7);
      int diasAtraso = Integer.parseInt(linhas.get(pos + 8).trim());
      String observacao = linhas.get(pos + 9);

      Cliente cliente = factory.getClienteDao().buscar(new Cliente(idCliente));
      AvaliacaoCredito avaliacao = factory.getAvaliacaoCreditoDao().buscar(new AvaliacaoCredito(idAvaliacao));

      if (!pararEmId) {
        VendaPrazo venda = new VendaPrazo(id, cliente, avaliacao, dataCompra, dataVencimento,
                dataQuitacao, valor, status, diasAtraso, observacao);
        lista.add(venda);
      } else {
        regProcurado.setCliente(cliente);
        regProcurado.setAvaliacao(avaliacao);
        regProcurado.setDataCompra(dataCompra);
        regProcurado.setDataVencimento(dataVencimento);
        regProcurado.setDataQuitacao(dataQuitacao);
        regProcurado.setValor(valor);
        regProcurado.setStatus(status);
        regProcurado.setDiasAtraso(diasAtraso);
        regProcurado.setObservacao(observacao);
        return true;
      }
    }
    return false;
  }

  private boolean salvarListaEmArquivo(ArrayList<VendaPrazo> lista) {
    try (PrintWriter pw = UtilArquivoTxt.abrirParaEscrita(
            UtilConstantes.CAMINHO_ARQUIVO_VENDA_PRAZO)) {
      pw.println(UtilConstantes.CABECALHO_NUM_REGISTROS);
      pw.println(lista.size());
      pw.println(UtilConstantes.CABECALHO_REGISTROS);
      for (VendaPrazo r : lista) {
        pw.println(r.getId());
        pw.println(r.getCliente() != null ? r.getCliente().getId() : -1);
        pw.println(r.getAvaliacao() != null ? r.getAvaliacao().getId() : -1);
        pw.println(UtilArquivoTxt.formatarDataArquivo(r.getDataCompra()));
        pw.println(UtilArquivoTxt.formatarDataArquivo(r.getDataVencimento()));
        pw.println(UtilArquivoTxt.formatarDataArquivo(r.getDataQuitacao()));
        pw.println(r.getValor());
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getStatus()));
        pw.println(r.getDiasAtraso());
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getObservacao()));
      }
      return true;
    } catch (IOException ex) {
      System.err.println("Falha ao escrever no arquivo de vendas a prazo: " + ex.getMessage());
    }
    return false;
  }

  @Override
  public ArrayList<VendaPrazo> getLista() {
    List<String> listaLinhas = lerArquivo();
    ArrayList<VendaPrazo> listaRegistros = new ArrayList<>();
    if (listaLinhas != null) {
      obterRegistrosDeListaDeLinhas(listaLinhas, listaRegistros, false, null);
    }
    return listaRegistros;
  }

  @Override
  public VendaPrazo buscar(Entidade venda) {
    if (venda == null) {
      return null;
    }
    List<String> listaLinhas = lerArquivo();
    VendaPrazo regProcurado = new VendaPrazo(venda.getId());
    boolean encontrado = obterRegistrosDeListaDeLinhas(listaLinhas, null, true, regProcurado);
    return encontrado ? regProcurado : null;
  }

  @Override
  public boolean inserir(VendaPrazo venda) {
    ArrayList<VendaPrazo> lista = getLista();
    int maiorId = UtilArquivoTxt.obterMaiorId(lista);
    venda.setId(maiorId + 1);
    lista.add(venda);
    return salvarListaEmArquivo(lista);
  }

  @Override
  public boolean alterar(VendaPrazo venda) {
    ArrayList<VendaPrazo> lista = getLista();
    for (VendaPrazo r : lista) {
      if (r.getId() == venda.getId()) {
        r.setCliente(venda.getCliente());
        r.setAvaliacao(venda.getAvaliacao());
        r.setDataCompra(venda.getDataCompra());
        r.setDataVencimento(venda.getDataVencimento());
        r.setDataQuitacao(venda.getDataQuitacao());
        r.setValor(venda.getValor());
        r.setStatus(venda.getStatus());
        r.setDiasAtraso(venda.getDiasAtraso());
        r.setObservacao(venda.getObservacao());
        return salvarListaEmArquivo(lista);
      }
    }
    return false;
  }

  @Override
  public boolean excluir(Entidade venda) {
    if (venda == null) {
      return false;
    }
    ArrayList<VendaPrazo> lista = getLista();
    for (int i = 0; i < lista.size(); ++i) {
      if (lista.get(i).getId() == venda.getId()) {
        lista.remove(i);
        return salvarListaEmArquivo(lista);
      }
    }
    return false;
  }
}
