package creditofiado.model.dao.txtfile;

import creditofiado.model.Cliente;
import creditofiado.model.Entidade;
import creditofiado.model.dao.ClienteDao;
import creditofiado.util.UtilArquivoTxt;
import creditofiado.util.UtilConstantes;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class TxtFileClienteDao implements ClienteDao {

  private static final int INDICE_INICIO_REGISTROS = 3;
  private static final int LINHAS_POR_REGISTRO = 10;

  private List<String> lerArquivo() {
    return UtilArquivoTxt.lerLinhasArquivo(
            UtilConstantes.CAMINHO_ARQUIVO_CLIENTE, "clientes");
  }

  private boolean obterRegistrosDeListaDeLinhas(List<String> linhas,
          ArrayList<Cliente> lista,
          boolean pararEmId,
          Cliente regProcurado) {
    if (linhas == null || linhas.size() < 2) {
      return false;
    }
    int numRegistros = Integer.parseInt(linhas.get(1).trim());
    for (int indRegistro = 0; indRegistro < numRegistros; ++indRegistro) {
      int pos = INDICE_INICIO_REGISTROS + LINHAS_POR_REGISTRO * indRegistro;
      int id = Integer.parseInt(linhas.get(pos).trim());
      String nome = linhas.get(pos + 1);
      String cpf = linhas.get(pos + 2);
      String telefone = linhas.get(pos + 3);
      String endereco = linhas.get(pos + 4);
      int tempoResidenciaMeses = Integer.parseInt(linhas.get(pos + 5).trim());
      int tempoRelacionamentoMeses = Integer.parseInt(linhas.get(pos + 6).trim());
      double rendaDeclarada = Double.parseDouble(linhas.get(pos + 7).trim());
      String vinculoOcupacional = linhas.get(pos + 8);
      boolean restricaoExterna = Boolean.parseBoolean(linhas.get(pos + 9).trim());

      if (!pararEmId) {
        Cliente cliente = new Cliente(id, nome, cpf, telefone, endereco,
                tempoResidenciaMeses, tempoRelacionamentoMeses, rendaDeclarada,
                vinculoOcupacional, restricaoExterna);
        lista.add(cliente);
      } else if (id == regProcurado.getId()) {
        regProcurado.setNome(nome);
        regProcurado.setCpf(cpf);
        regProcurado.setTelefone(telefone);
        regProcurado.setEndereco(endereco);
        regProcurado.setTempoResidenciaMeses(tempoResidenciaMeses);
        regProcurado.setTempoRelacionamentoMeses(tempoRelacionamentoMeses);
        regProcurado.setRendaDeclarada(rendaDeclarada);
        regProcurado.setVinculoOcupacional(vinculoOcupacional);
        regProcurado.setRestricaoExterna(restricaoExterna);
        return true;
      }
    }
    return false;
  }

  private boolean salvarListaEmArquivo(ArrayList<Cliente> lista) {
    try (PrintWriter pw = UtilArquivoTxt.abrirParaEscrita(
            UtilConstantes.CAMINHO_ARQUIVO_CLIENTE)) {
      pw.println(UtilConstantes.CABECALHO_NUM_REGISTROS);
      pw.println(lista.size());
      pw.println(UtilConstantes.CABECALHO_REGISTROS);
      for (Cliente r : lista) {
        pw.println(r.getId());
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getNome()));
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getCpf()));
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getTelefone()));
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getEndereco()));
        pw.println(r.getTempoResidenciaMeses());
        pw.println(r.getTempoRelacionamentoMeses());
        pw.println(r.getRendaDeclarada());
        pw.println(UtilArquivoTxt.sanitizarTexto(r.getVinculoOcupacional()));
        pw.println(r.isRestricaoExterna());
      }
      return true;
    } catch (IOException ex) {
      System.err.println("Falha ao escrever no arquivo de clientes: " + ex.getMessage());
    }
    return false;
  }

  @Override
  public ArrayList<Cliente> getLista() {
    List<String> listaLinhas = lerArquivo();
    ArrayList<Cliente> listaRegistros = new ArrayList<>();
    if (listaLinhas != null) {
      obterRegistrosDeListaDeLinhas(listaLinhas, listaRegistros, false, null);
    }
    return listaRegistros;
  }

  @Override
  public Cliente buscar(Entidade cliente) {
    if (cliente == null) {
      return null;
    }
    List<String> listaLinhas = lerArquivo();
    Cliente regProcurado = new Cliente(cliente.getId());
    boolean encontrado = obterRegistrosDeListaDeLinhas(listaLinhas, null, true, regProcurado);
    return encontrado ? regProcurado : null;
  }

  @Override
  public boolean inserir(Cliente cliente) {
    ArrayList<Cliente> lista = getLista();
    int maiorId = UtilArquivoTxt.obterMaiorId(lista);
    cliente.setId(maiorId + 1);
    lista.add(cliente);
    return salvarListaEmArquivo(lista);
  }

  @Override
  public boolean alterar(Cliente cliente) {
    ArrayList<Cliente> lista = getLista();
    for (Cliente r : lista) {
      if (r.getId() == cliente.getId()) {
        r.setNome(cliente.getNome());
        r.setCpf(cliente.getCpf());
        r.setTelefone(cliente.getTelefone());
        r.setEndereco(cliente.getEndereco());
        r.setTempoResidenciaMeses(cliente.getTempoResidenciaMeses());
        r.setTempoRelacionamentoMeses(cliente.getTempoRelacionamentoMeses());
        r.setRendaDeclarada(cliente.getRendaDeclarada());
        r.setVinculoOcupacional(cliente.getVinculoOcupacional());
        r.setRestricaoExterna(cliente.isRestricaoExterna());
        return salvarListaEmArquivo(lista);
      }
    }
    return false;
  }

  @Override
  public boolean excluir(Entidade cliente) {
    if (cliente == null) {
      return false;
    }
    ArrayList<Cliente> lista = getLista();
    for (int i = 0; i < lista.size(); ++i) {
      if (lista.get(i).getId() == cliente.getId()) {
        lista.remove(i);
        return salvarListaEmArquivo(lista);
      }
    }
    return false;
  }
}
