package creditofiado.view.fx;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.Cliente;
import creditofiado.model.VendaPrazo;
import creditofiado.model.dao.AvaliacaoCreditoDao;
import creditofiado.model.dao.ClienteDao;
import creditofiado.model.dao.VendaPrazoDao;
import java.util.ArrayList;
import java.util.Date;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

public class PainelSadView {

  private final ClienteDao clienteDao;
  private final AvaliacaoCreditoDao avaliacaoDao;
  private final VendaPrazoDao vendaDao;

  private final VBox root;
  @FXML
  private Label lblTotalVendidoVal;
  @FXML
  private Label lblTotalVendidoSub;
  @FXML
  private Label lblSaldoAbertoVal;
  @FXML
  private Label lblSaldoAbertoSub;
  @FXML
  private Label lblInadimplenciaVal;
  @FXML
  private Label lblInadimplenciaSub;
  @FXML
  private Label lblAderenciaVal;
  @FXML
  private Label lblAderenciaSub;

  private final ObservableList<ResumoClienteRow> linhasResumo = FXCollections.observableArrayList();
  @FXML
  private TableView<ResumoClienteRow> tabelaResumo;
  @FXML
  private TableColumn<ResumoClienteRow, String> colId;
  @FXML
  private TableColumn<ResumoClienteRow, String> colNome;
  @FXML
  private TableColumn<ResumoClienteRow, String> colRenda;
  @FXML
  private TableColumn<ResumoClienteRow, String> colEscore;
  @FXML
  private TableColumn<ResumoClienteRow, String> colSemaforo;
  @FXML
  private TableColumn<ResumoClienteRow, String> colLimite;
  @FXML
  private TableColumn<ResumoClienteRow, String> colAberto;
  @FXML
  private TableColumn<ResumoClienteRow, String> colDisponivel;
  @FXML
  private TableColumn<ResumoClienteRow, String> colSituacao;

  public PainelSadView(ClienteDao clienteDao, AvaliacaoCreditoDao avaliacaoDao, VendaPrazoDao vendaDao) {
    this.clienteDao = clienteDao;
    this.avaliacaoDao = avaliacaoDao;
    this.vendaDao = vendaDao;
    this.root = FxUtil.carregarFxml(PainelSadView.class, "PainelSadView.fxml", this);
  }

  public Node getView() {
    return root;
  }

  @FXML
  private void initialize() {
    tabelaResumo.setItems(linhasResumo);
    colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().id)));
    colNome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().nome));
    colRenda.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().renda));
    colEscore.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().escore));
    colSemaforo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().semaforo));
    colSemaforo.setCellFactory(FxUtil.criarCelulaSemaforo());
    colLimite.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().limite));
    colAberto.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().saldoAberto));
    colDisponivel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().disponivel));
    colSituacao.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().alerta));
  }

  @FXML
  public void recarregar() {
    ArrayList<Cliente> clientes = clienteDao.getLista();
    ArrayList<AvaliacaoCredito> avaliacoes = avaliacaoDao.getLista();
    ArrayList<VendaPrazo> vendas = vendaDao.getLista();

    double totalVendido = 0.0;
    double totalPago = 0.0;
    double totalAberto = 0.0;
    double totalVencido30d = 0.0;
    Date hoje = new Date();

    for (VendaPrazo v : vendas) {
      totalVendido += v.getValor();
      if (v.getDataQuitacao() != null) {
        totalPago += v.getValor();
      } else {
        totalAberto += v.getValor();
        int atraso = Math.max(v.getDiasAtraso(), v.calcularDiasAtraso(hoje));
        if (atraso > 30) {
          totalVencido30d += v.getValor();
        }
      }
    }

    double taxaInad = (totalVendido > 0) ? (totalVencido30d / totalVendido) * 100.0 : 0.0;

    int aderentes = 0;
    int excecoes = 0;
    for (AvaliacaoCredito av : avaliacoes) {
      if (AvaliacaoCredito.DECISAO_APROVADO_EXCECAO.equals(av.getDecisaoLojista())) {
        excecoes++;
      } else {
        aderentes++;
      }
    }
    double indiceAderencia = avaliacoes.isEmpty() ? 0.0 : (aderentes * 100.0 / avaliacoes.size());

    lblTotalVendidoVal.setText(FxUtil.formatarMoeda(totalVendido));
    lblTotalVendidoSub.setText(vendas.size() + " venda(s) | Quitado: " + FxUtil.formatarMoeda(totalPago));

    lblSaldoAbertoVal.setText(FxUtil.formatarMoeda(totalAberto));
    lblSaldoAbertoSub.setText("Vencido > 30 dias: " + FxUtil.formatarMoeda(totalVencido30d));

    lblInadimplenciaVal.setText(String.format(FxUtil.PT_BR, "%.1f%%", taxaInad));
    lblInadimplenciaSub.setText(taxaInad <= 7.0 ? "Dentro da meta SAD (<= 7,0%)" : "Acima da meta SAD (meta: <= 7,0%)");

    lblAderenciaVal.setText(String.format(FxUtil.PT_BR, "%.1f%%", indiceAderencia));
    lblAderenciaSub.setText(aderentes + " aderentes / " + excecoes + " exceção(ões) manual(is)");

    linhasResumo.clear();
    for (Cliente c : clientes) {
      double saldoCliente = 0.0;
      int maiorAtrasoAberto = 0;
      for (VendaPrazo v : vendas) {
        if (v.getCliente() != null && v.getCliente().getId() == c.getId()
                && v.getDataQuitacao() == null) {
          saldoCliente += v.getValor();
          int atraso = Math.max(v.getDiasAtraso(), v.calcularDiasAtraso(hoje));
          if (atraso > maiorAtrasoAberto) {
            maiorAtrasoAberto = atraso;
          }
        }
      }

      AvaliacaoCredito ultima = null;
      for (AvaliacaoCredito av : avaliacoes) {
        if (av.getCliente() != null && av.getCliente().getId() == c.getId()) {
          ultima = av;
        }
      }

      String escoreTxt = (ultima != null) ? ultima.getEscoreFinal() + " pts" : "Sem avaliação";
      String semaforoTxt = (ultima != null) ? ultima.getSemaforo() : "SEM AVAL.";
      double limiteVal = (ultima != null) ? ultima.getLimiteSugerido() : 0.0;
      double disponivelVal = Math.max(0.0, limiteVal - saldoCliente);
      int diasBloqueio = (ultima != null && ultima.getPolitica() != null)
              ? ultima.getPolitica().getDiasBloqueioAtraso() : 15;
      String alertaTxt = (maiorAtrasoAberto > diasBloqueio)
              ? "BLOQUEIO (" + maiorAtrasoAberto + "d atraso)"
              : (c.isRestricaoExterna() ? "Restrição SPC/Serasa" : "Regular");

      linhasResumo.add(new ResumoClienteRow(
              c.getId(), c.getNome(), FxUtil.formatarMoeda(c.getRendaDeclarada()),
              escoreTxt, semaforoTxt, FxUtil.formatarMoeda(limiteVal),
              FxUtil.formatarMoeda(saldoCliente), FxUtil.formatarMoeda(disponivelVal), alertaTxt));
    }
  }

  private static class ResumoClienteRow {
    final int id;
    final String nome;
    final String renda;
    final String escore;
    final String semaforo;
    final String limite;
    final String saldoAberto;
    final String disponivel;
    final String alerta;

    ResumoClienteRow(int id, String nome, String renda, String escore, String semaforo,
            String limite, String saldoAberto, String disponivel, String alerta) {
      this.id = id;
      this.nome = nome;
      this.renda = renda;
      this.escore = escore;
      this.semaforo = semaforo;
      this.limite = limite;
      this.saldoAberto = saldoAberto;
      this.disponivel = disponivel;
      this.alerta = alerta;
    }
  }
}
