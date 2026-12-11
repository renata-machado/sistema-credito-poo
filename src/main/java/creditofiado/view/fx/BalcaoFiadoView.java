package creditofiado.view.fx;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.Cliente;
import creditofiado.model.PoliticaCredito;
import creditofiado.model.VendaPrazo;
import creditofiado.model.dao.AvaliacaoCreditoDao;
import creditofiado.model.dao.ClienteDao;
import creditofiado.model.dao.PoliticaCreditoDao;
import creditofiado.model.dao.VendaPrazoDao;
import creditofiado.util.MotorCreditoSad;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class BalcaoFiadoView {

  private final ClienteDao clienteDao;
  private final PoliticaCreditoDao politicaDao;
  private final AvaliacaoCreditoDao avaliacaoDao;
  private final VendaPrazoDao vendaDao;
  private final Runnable aoAbrirCadastroCliente;

  private final VBox root;

  @FXML
  private ComboBox<Cliente> cbCliente;
  @FXML
  private ComboBox<PoliticaCredito> cbPolitica;
  @FXML
  private TextField txtValorCompra;
  @FXML
  private DatePicker dpVencimento;
  @FXML
  private TextField txtAnotacao;

  @FXML
  private Label lblCliRenda;
  @FXML
  private Label lblCliDivida;
  @FXML
  private Label lblCliAtraso;
  @FXML
  private Label lblCliSpc;

  @FXML
  private VBox semaforoCard;
  @FXML
  private Label lblSemaforoBadge;
  @FXML
  private Label lblDecisaoTitulo;
  @FXML
  private Label lblDecisaoSub;
  @FXML
  private ProgressBar barraEscore;
  @FXML
  private Label lblEscoreNum;
  @FXML
  private Label lblLimiteResumo;
  @FXML
  private VBox boxMotivos;

  @FXML
  private Button btnAprovarFiado;
  @FXML
  private Button btnRecusarFiado;

  private MotorCreditoSad.ResultadoAnalise ultimoResultado;

  public BalcaoFiadoView(ClienteDao clienteDao, PoliticaCreditoDao politicaDao,
          AvaliacaoCreditoDao avaliacaoDao, VendaPrazoDao vendaDao,
          Runnable aoAbrirCadastroCliente) {
    this.clienteDao = clienteDao;
    this.politicaDao = politicaDao;
    this.avaliacaoDao = avaliacaoDao;
    this.vendaDao = vendaDao;
    this.aoAbrirCadastroCliente = aoAbrirCadastroCliente;
    this.root = FxUtil.carregarFxml(BalcaoFiadoView.class, "BalcaoFiadoView.fxml", this);
  }

  public Node getView() {
    return root;
  }

  @FXML
  private void initialize() {
    dpVencimento.setValue(LocalDate.now().plusDays(30));

    cbCliente.setConverter(new StringConverter<Cliente>() {
      @Override
      public String toString(Cliente c) {
        return c == null ? "" : c.getNome() + "  (CPF: " + c.getCpf() + ")";
      }
      @Override
      public Cliente fromString(String s) {
        return null;
      }
    });
    cbCliente.valueProperty().addListener((o, a, b) -> recalcularAoVivo());

    cbPolitica.setConverter(new StringConverter<PoliticaCredito>() {
      @Override
      public String toString(PoliticaCredito p) {
        return p == null ? "" : p.getNome();
      }
      @Override
      public PoliticaCredito fromString(String s) {
        return null;
      }
    });
    cbPolitica.valueProperty().addListener((o, a, b) -> recalcularAoVivo());

    txtValorCompra.textProperty().addListener((o, a, b) -> recalcularAoVivo());
  }

  @FXML
  private void abrirCadastroCliente() {
    if (aoAbrirCadastroCliente != null) {
      aoAbrirCadastroCliente.run();
    }
  }

  @FXML
  private void definirValor50() {
    txtValorCompra.setText("50,00");
  }

  @FXML
  private void definirValor100() {
    txtValorCompra.setText("100,00");
  }

  @FXML
  private void definirValor200() {
    txtValorCompra.setText("200,00");
  }

  @FXML
  private void definirValor350() {
    txtValorCompra.setText("350,00");
  }

  @FXML
  private void definirPrazo7() {
    dpVencimento.setValue(LocalDate.now().plusDays(7));
  }

  @FXML
  private void definirPrazo15() {
    dpVencimento.setValue(LocalDate.now().plusDays(15));
  }

  @FXML
  private void definirPrazo30() {
    dpVencimento.setValue(LocalDate.now().plusDays(30));
  }

  @FXML
  private void aprovarFiado() {
    registrarDecisao(true);
  }

  @FXML
  private void recusarFiado() {
    registrarDecisao(false);
  }

  public void recarregar() {
    Cliente selecionadoAntes = cbCliente.getValue();
    PoliticaCredito polAntes = cbPolitica.getValue();

    ArrayList<Cliente> clientes = clienteDao.getLista();
    ArrayList<PoliticaCredito> politicas = politicaDao.getLista();

    cbCliente.setItems(FXCollections.observableArrayList(clientes));
    cbPolitica.setItems(FXCollections.observableArrayList(politicas));

    if (!clientes.isEmpty()) {
      Cliente restaurar = clientes.get(0);
      if (selecionadoAntes != null) {
        for (Cliente c : clientes) {
          if (c.getId() == selecionadoAntes.getId()) {
            restaurar = c;
            break;
          }
        }
      }
      cbCliente.setValue(restaurar);
    }

    if (!politicas.isEmpty()) {
      PoliticaCredito restaurarP = politicas.get(0);
      if (polAntes != null) {
        for (PoliticaCredito p : politicas) {
          if (p.getId() == polAntes.getId()) {
            restaurarP = p;
            break;
          }
        }
      }
      cbPolitica.setValue(restaurarP);
    }

    recalcularAoVivo();
  }

  private void recalcularAoVivo() {
    Cliente cli = cbCliente.getValue();
    PoliticaCredito pol = cbPolitica.getValue();
    if (cli == null || pol == null) {
      ultimoResultado = null;
      return;
    }

    double valorCompra = 0.0;
    try {
      String txt = txtValorCompra.getText().trim();
      if (!txt.isEmpty()) {
        valorCompra = FxUtil.parseDouble(txt);
      }
    } catch (NumberFormatException ignored) {
    }

    ArrayList<VendaPrazo> vendas = vendaDao.getLista();
    MotorCreditoSad.ResultadoAnalise res = MotorCreditoSad.analisar(cli, pol, vendas, valorCompra);
    this.ultimoResultado = res;

    lblCliRenda.setText(FxUtil.formatarMoeda(cli.getRendaDeclarada()) + " (" + cli.getVinculoOcupacional() + ")");
    lblCliDivida.setText(FxUtil.formatarMoeda(res.saldoEmAberto));
    lblCliDivida.setStyle(res.saldoEmAberto > 0
            ? "-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #b45309;"
            : "-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #166534;");
    lblCliAtraso.setText(res.maiorAtrasoAberto > 0 ? res.maiorAtrasoAberto + " dia(s) vencido" : "Em dia (0 dias)");
    lblCliAtraso.setStyle(res.maiorAtrasoAberto > 0
            ? "-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #b91c1c;"
            : "-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #166534;");
    lblCliSpc.setText(cli.isRestricaoExterna() ? "COM RESTRIÇÃO" : "Nome limpo");
    lblCliSpc.setStyle(cli.isRestricaoExterna()
            ? "-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #b91c1c;"
            : "-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #166534;");

    semaforoCard.getStyleClass().removeAll("scoring-box-verde", "scoring-box-amarelo", "scoring-box-vermelho");
    lblSemaforoBadge.getStyleClass().removeAll("badge-verde", "badge-amarelo", "badge-vermelho");

    if (AvaliacaoCredito.SEMAFORO_VERDE.equals(res.semaforo)) {
      semaforoCard.getStyleClass().add("scoring-box-verde");
      lblSemaforoBadge.getStyleClass().add("badge-verde");
      lblSemaforoBadge.setText("SINAL VERDE — APROVAÇÃO RECOMENDADA");
      lblDecisaoTitulo.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #166534;");
      barraEscore.setStyle("-fx-accent: #16a34a;");
    } else if (AvaliacaoCredito.SEMAFORO_AMARELO.equals(res.semaforo)) {
      semaforoCard.getStyleClass().add("scoring-box-amarelo");
      lblSemaforoBadge.getStyleClass().add("badge-amarelo");
      lblSemaforoBadge.setText("SINAL AMARELO — REVISAR COM CUIDADO");
      lblDecisaoTitulo.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #92400e;");
      barraEscore.setStyle("-fx-accent: #d97706;");
    } else {
      semaforoCard.getStyleClass().add("scoring-box-vermelho");
      lblSemaforoBadge.getStyleClass().add("badge-vermelho");
      lblSemaforoBadge.setText("SINAL VERMELHO — ALTO RISCO DE CALOTE");
      lblDecisaoTitulo.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #991b1b;");
      barraEscore.setStyle("-fx-accent: #dc2626;");
    }

    lblDecisaoTitulo.setText(res.tituloDecisao);
    lblDecisaoSub.setText(res.subtituloDecisao);
    lblEscoreNum.setText("Pontuação do Cliente: " + res.escoreFinal + " de 1000 pontos");
    barraEscore.setProgress(res.escoreFinal / 1000.0);
    lblLimiteResumo.setText(String.format(FxUtil.PT_BR,
            "Limite seguro total: %s   |   Já usado: %s   |   Livre para hoje: %s",
            FxUtil.formatarMoeda(res.limiteSugerido),
            FxUtil.formatarMoeda(res.saldoEmAberto),
            FxUtil.formatarMoeda(res.limiteDisponivel)));

    boxMotivos.getChildren().clear();
    for (String motivo : res.motivos) {
      Label lm = new Label("• " + motivo);
      lm.setWrapText(true);
      lm.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #1e293b;");
      boxMotivos.getChildren().add(lm);
    }
  }

  private void registrarDecisao(boolean aprovarVenda) {
    Cliente cli = cbCliente.getValue();
    PoliticaCredito pol = cbPolitica.getValue();
    if (cli == null || pol == null || ultimoResultado == null) {
      FxUtil.mostrarAviso("Atenção", "Selecione um cliente e uma regra da loja antes de continuar.");
      return;
    }

    double valorCompra;
    try {
      valorCompra = FxUtil.parseDouble(txtValorCompra.getText());
      if (aprovarVenda && valorCompra <= 0) {
        FxUtil.mostrarAviso("Valor inválido", "Informe um valor maior que R$ 0,00 para registrar a venda no fiado.");
        return;
      }
    } catch (NumberFormatException ex) {
      FxUtil.mostrarErro("Valor inválido", "Digite um valor numérico válido (ex.: 85,00).");
      return;
    }

    if (aprovarVenda && dpVencimento.getValue() == null) {
      FxUtil.mostrarAviso("Data necessária", "Informe a data combinada para o cliente pagar.");
      return;
    }

    boolean isExcecao = aprovarVenda
            && (AvaliacaoCredito.SEMAFORO_VERMELHO.equals(ultimoResultado.semaforo)
                || ultimoResultado.excedeLimite);

    if (isExcecao) {
      boolean confirmarExcecao = FxUtil.confirmar("Liberar como Exceção Manual?",
              "O sistema NÃO recomendou esta venda (" + ultimoResultado.tituloDecisao + ").\n\n"
              + "Deseja liberar mesmo assim sob responsabilidade do lojista?\n"
              + "(Ficará registrado como APROVADO_EXCECAO no controle do SAD.)");
      if (!confirmarExcecao) {
        return;
      }
    }

    String anotacao = txtAnotacao.getText().trim();
    if (anotacao.isEmpty()) {
      anotacao = aprovarVenda
              ? (isExcecao ? "Liberado por exceção do lojista no balcão." : "Venda aprovada no balcão dentro da recomendação do SAD.")
              : "Fiado recusado no balcão conforme recomendação do sistema.";
    }

    AvaliacaoCredito novaAvaliacao = new AvaliacaoCredito(
            cli, pol, new Date(),
            ultimoResultado.notaPontualidade,
            ultimoResultado.notaComprometimento,
            ultimoResultado.notaRelacionamento,
            ultimoResultado.notaCadastroExterno,
            ultimoResultado.escoreFinal,
            ultimoResultado.semaforo,
            ultimoResultado.limiteSugerido,
            aprovarVenda
                    ? (isExcecao ? AvaliacaoCredito.DECISAO_APROVADO_EXCECAO : AvaliacaoCredito.DECISAO_APROVADO)
                    : AvaliacaoCredito.DECISAO_NEGADO,
            anotacao);

    if (!avaliacaoDao.inserir(novaAvaliacao)) {
      FxUtil.mostrarErro("Erro", "Não foi possível salvar a análise de crédito no arquivo.");
      return;
    }

    if (aprovarVenda) {
      VendaPrazo novaVenda = new VendaPrazo();
      novaVenda.setCliente(cli);
      novaVenda.setAvaliacao(novaAvaliacao);
      novaVenda.setDataCompra(new Date());
      novaVenda.setDataVencimento(FxUtil.toDate(dpVencimento.getValue()));
      novaVenda.setDataQuitacao(null);
      novaVenda.setValor(valorCompra);
      novaVenda.setObservacao(anotacao);
      novaVenda.atualizarStatusEAtraso(new Date());

      if (vendaDao.inserir(novaVenda)) {
        txtAnotacao.clear();
        recalcularAoVivo();
        FxUtil.mostrarInfo("Venda no Fiado Registrada!",
                "Pronto! A conta de " + FxUtil.formatarMoeda(valorCompra) + " para " + cli.getNome()
                + " foi lançada na Caderneta (Venda ID " + novaVenda.getId()
                + ", Análise ID " + novaAvaliacao.getId() + ").\n\n"
                + "Vencimento: " + FxUtil.formatarData(novaVenda.getDataVencimento()));
      } else {
        FxUtil.mostrarErro("Erro", "A análise foi salva, mas falhou ao registrar a venda na Caderneta.");
      }
    } else {
      txtAnotacao.clear();
      recalcularAoVivo();
      FxUtil.mostrarInfo("Fiado Recusado Registrado",
              "Decisão registrada (Análise ID " + novaAvaliacao.getId()
              + "). Nenhuma dívida foi adicionada à caderneta de " + cli.getNome() + ".");
    }
  }
}
