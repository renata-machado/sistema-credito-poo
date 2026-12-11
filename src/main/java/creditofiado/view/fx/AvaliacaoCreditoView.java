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
import java.util.Optional;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class AvaliacaoCreditoView {

  private final AvaliacaoCreditoDao avaliacaoDao;
  private final ClienteDao clienteDao;
  private final PoliticaCreditoDao politicaDao;
  private final VendaPrazoDao vendaDao;

  private final VBox root;
  private final ObservableList<AvaliacaoCredito> dados = FXCollections.observableArrayList();
  @FXML
  private TableView<AvaliacaoCredito> tabela;
  @FXML
  private TableColumn<AvaliacaoCredito, Number> colId;
  @FXML
  private TableColumn<AvaliacaoCredito, String> colData;
  @FXML
  private TableColumn<AvaliacaoCredito, String> colCliente;
  @FXML
  private TableColumn<AvaliacaoCredito, String> colPolitica;
  @FXML
  private TableColumn<AvaliacaoCredito, String> colNotas;
  @FXML
  private TableColumn<AvaliacaoCredito, String> colEscore;
  @FXML
  private TableColumn<AvaliacaoCredito, String> colSemaforo;
  @FXML
  private TableColumn<AvaliacaoCredito, String> colLimite;
  @FXML
  private TableColumn<AvaliacaoCredito, String> colDecisao;
  @FXML
  private TextField txtBuscaId;
  @FXML
  private Label lblContagem;

  public AvaliacaoCreditoView(AvaliacaoCreditoDao avaliacaoDao, ClienteDao clienteDao,
          PoliticaCreditoDao politicaDao, VendaPrazoDao vendaDao) {
    this.avaliacaoDao = avaliacaoDao;
    this.clienteDao = clienteDao;
    this.politicaDao = politicaDao;
    this.vendaDao = vendaDao;
    this.root = FxUtil.carregarFxml(AvaliacaoCreditoView.class, "AvaliacaoCreditoView.fxml", this);
  }

  public Node getView() {
    return root;
  }

  @FXML
  private void initialize() {
    tabela.setItems(dados);
    colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
    colData.setCellValueFactory(d -> new SimpleStringProperty(FxUtil.formatarData(d.getValue().getDataAvaliacao())));
    colCliente.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getCliente() != null ? d.getValue().getCliente().getNome() : "N/A"));
    colPolitica.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getPolitica() != null ? d.getValue().getPolitica().getNome() : "N/A"));
    colNotas.setCellValueFactory(d -> new SimpleStringProperty(String.format(FxUtil.PT_BR,
            "%.1f / %.1f / %.1f / %.1f",
            d.getValue().getNotaPontualidade(),
            d.getValue().getNotaComprometimento(),
            d.getValue().getNotaRelacionamento(),
            d.getValue().getNotaCadastroExterno())));
    colEscore.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEscoreFinal() + " pts"));
    colSemaforo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSemaforo()));
    colSemaforo.setCellFactory(FxUtil.criarCelulaSemaforo());
    colLimite.setCellValueFactory(d -> new SimpleStringProperty(FxUtil.formatarMoeda(d.getValue().getLimiteSugerido())));
    colDecisao.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDecisaoLojista()));
  }

  @FXML
  private void novaAvaliacao() {
    abrirFormulario(null);
  }

  @FXML
  private void alterarSelecionada() {
    AvaliacaoCredito sel = tabela.getSelectionModel().getSelectedItem();
    if (sel == null) {
      FxUtil.mostrarAviso("Seleção necessária", "Selecione uma avaliação na tabela para alterar.");
    } else {
      abrirFormulario(sel);
    }
  }

  @FXML
  public void recarregar() {
    txtBuscaId.clear();
    dados.setAll(avaliacaoDao.getLista());
    lblContagem.setText("Total exibido: " + dados.size() + " avaliação(ões) — salvo em txt_data/avaliacao_credito.txt");
  }

  @FXML
  private void buscarPorId() {
    String txt = txtBuscaId.getText().trim();
    if (txt.isEmpty()) {
      recarregar();
      return;
    }
    try {
      int id = FxUtil.parseInt(txt);
      AvaliacaoCredito encontrada = avaliacaoDao.buscar(new AvaliacaoCredito(id));
      dados.clear();
      if (encontrada != null) {
        dados.add(encontrada);
        tabela.getSelectionModel().selectFirst();
        lblContagem.setText("Resultado da busca por ID " + id + ": 1 registro encontrado.");
      } else {
        lblContagem.setText("Nenhuma avaliação encontrada com ID " + id + ".");
        FxUtil.mostrarAviso("Busca por ID", "Avaliação de crédito com ID " + id + " não encontrada.");
      }
    } catch (NumberFormatException ex) {
      FxUtil.mostrarErro("ID inválido", "Informe um número inteiro válido.");
    }
  }

  private boolean verificarBloqueioPorAtraso(int idCliente, int diasBloqueio) {
    Date hoje = new Date();
    for (VendaPrazo v : vendaDao.getLista()) {
      if (v.getCliente() != null && v.getCliente().getId() == idCliente
              && v.getDataQuitacao() == null) {
        int atraso = Math.max(v.getDiasAtraso(), v.calcularDiasAtraso(hoje));
        if (atraso > diasBloqueio) {
          return true;
        }
      }
    }
    return false;
  }

  private void abrirFormulario(AvaliacaoCredito existente) {
    ArrayList<Cliente> clientes = clienteDao.getLista();
    ArrayList<PoliticaCredito> politicas = politicaDao.getLista();
    if (clientes.isEmpty() || politicas.isEmpty()) {
      FxUtil.mostrarAviso("Cadastros necessários",
              "É necessário ter ao menos um Cliente e uma Política de Crédito cadastrados.");
      return;
    }

    boolean edicao = (existente != null);
    Dialog<AvaliacaoCredito> dialog = new Dialog<>();
    dialog.setTitle(edicao ? "Alterar Avaliação (ID " + existente.getId() + ")" : "Nova Avaliação de Crédito (Credit Scoring)");
    dialog.setHeaderText("Ajuste as notas (0 a 10) para visualizar o Escore, Semáforo e Limite em tempo real");

    ButtonType btnSalvar = new ButtonType("Salvar Avaliação", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(btnSalvar, ButtonType.CANCEL);

    ComboBox<Cliente> cbCliente = new ComboBox<>(FXCollections.observableArrayList(clientes));
    cbCliente.setMaxWidth(Double.MAX_VALUE);
    cbCliente.setConverter(new StringConverter<Cliente>() {
      @Override
      public String toString(Cliente c) {
        return c == null ? "" : c.getId() + " - " + c.getNome() + " (Renda: " + FxUtil.formatarMoeda(c.getRendaDeclarada()) + ")";
      }
      @Override
      public Cliente fromString(String s) {
        return null;
      }
    });

    ComboBox<PoliticaCredito> cbPolitica = new ComboBox<>(FXCollections.observableArrayList(politicas));
    cbPolitica.setMaxWidth(Double.MAX_VALUE);
    cbPolitica.setConverter(new StringConverter<PoliticaCredito>() {
      @Override
      public String toString(PoliticaCredito p) {
        return p == null ? "" : p.getId() + " - " + p.getNome();
      }
      @Override
      public PoliticaCredito fromString(String s) {
        return null;
      }
    });

    if (edicao && existente.getCliente() != null) {
      for (Cliente c : clientes) {
        if (c.getId() == existente.getCliente().getId()) {
          cbCliente.setValue(c);
          break;
        }
      }
    } else {
      cbCliente.getSelectionModel().selectFirst();
    }

    if (edicao && existente.getPolitica() != null) {
      for (PoliticaCredito p : politicas) {
        if (p.getId() == existente.getPolitica().getId()) {
          cbPolitica.setValue(p);
          break;
        }
      }
    } else {
      cbPolitica.getSelectionModel().selectFirst();
    }

    DatePicker dpData = new DatePicker(edicao && existente.getDataAvaliacao() != null
            ? FxUtil.toLocalDate(existente.getDataAvaliacao()) : LocalDate.now());
    dpData.setMaxWidth(Double.MAX_VALUE);

    Slider slPont = criarSliderNota(edicao ? existente.getNotaPontualidade() : 7.0);
    Slider slComp = criarSliderNota(edicao ? existente.getNotaComprometimento() : 7.0);
    Slider slRel = criarSliderNota(edicao ? existente.getNotaRelacionamento() : 6.0);
    Slider slExt = criarSliderNota(edicao ? existente.getNotaCadastroExterno() : 8.0);

    Label lblValPont = new Label();
    Label lblValComp = new Label();
    Label lblValRel = new Label();
    Label lblValExt = new Label();

    ComboBox<String> cbDecisao = new ComboBox<>(FXCollections.observableArrayList(
            AvaliacaoCredito.DECISAO_APROVADO,
            AvaliacaoCredito.DECISAO_APROVADO_EXCECAO,
            AvaliacaoCredito.DECISAO_NEGADO));
    cbDecisao.setMaxWidth(Double.MAX_VALUE);
    cbDecisao.setValue(edicao ? existente.getDecisaoLojista() : AvaliacaoCredito.DECISAO_APROVADO);

    TextArea txtJustificativa = new TextArea(edicao ? existente.getJustificativa() : "");
    txtJustificativa.setPromptText("Registre a justificativa da decisão (ex.: histórico positivo, revisão manual ou justificativa de atraso passado)...");
    txtJustificativa.setPrefRowCount(3);
    txtJustificativa.setWrapText(true);

    Label lblEscoreTitulo = new Label("RESULTADO DO MOTOR DE CREDIT SCORING");
    lblEscoreTitulo.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #475569;");
    Label lblEscoreBig = new Label();
    lblEscoreBig.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");
    Label lblSemaforoRec = new Label();
    lblSemaforoRec.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
    Label lblLimiteSug = new Label();
    lblLimiteSug.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
    Label lblBreakdown = new Label();
    lblBreakdown.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
    lblBreakdown.setWrapText(true);
    Label lblTrava = new Label();
    lblTrava.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #991b1b;");
    lblTrava.setWrapText(true);

    VBox previewBox = new VBox(5, lblEscoreTitulo, lblEscoreBig, lblSemaforoRec, lblLimiteSug, lblBreakdown, lblTrava);
    previewBox.setPrefWidth(540);

    AvaliacaoCredito previewModel = new AvaliacaoCredito();

    Runnable recalcular = () -> {
      Cliente cli = cbCliente.getValue();
      PoliticaCredito pol = cbPolitica.getValue();
      double nP = arredondarMeio(slPont.getValue());
      double nC = arredondarMeio(slComp.getValue());
      double nR = arredondarMeio(slRel.getValue());
      double nE = arredondarMeio(slExt.getValue());

      lblValPont.setText(String.format(FxUtil.PT_BR, "%.1f", nP));
      lblValComp.setText(String.format(FxUtil.PT_BR, "%.1f", nC));
      lblValRel.setText(String.format(FxUtil.PT_BR, "%.1f", nR));
      lblValExt.setText(String.format(FxUtil.PT_BR, "%.1f", nE));

      if (cli == null || pol == null) {
        return;
      }

      boolean bloqueio = verificarBloqueioPorAtraso(cli.getId(), pol.getDiasBloqueioAtraso());
      previewModel.setCliente(cli);
      previewModel.setPolitica(pol);
      previewModel.setNotaPontualidade(nP);
      previewModel.setNotaComprometimento(nC);
      previewModel.setNotaRelacionamento(nR);
      previewModel.setNotaCadastroExterno(nE);
      previewModel.calcularEscoreELimite(bloqueio);

      lblEscoreBig.setText(previewModel.getEscoreFinal() + " / 1000 pontos");
      lblSemaforoRec.setText("Semáforo: " + previewModel.getSemaforo() + " — " + previewModel.getRecomendacaoTexto());
      lblLimiteSug.setText("Limite Seguro Sugerido: " + FxUtil.formatarMoeda(previewModel.getLimiteSugerido())
              + " (Teto da política: " + FxUtil.formatarMoeda(pol.getTetoMaximoAbsoluto()) + ")");
      lblBreakdown.setText(String.format(FxUtil.PT_BR,
              "Composição: Pontualidade %.0f pts (%.0f%%) + Comprometimento %.0f pts (%.0f%%) + "
              + "Relacionamento %.0f pts (%.0f%%) + Cadastro Ext. %.0f pts (%.0f%%)",
              nP * pol.getPesoPontualidade() * 100, pol.getPesoPontualidade() * 100,
              nC * pol.getPesoComprometimento() * 100, pol.getPesoComprometimento() * 100,
              nR * pol.getPesoRelacionamento() * 100, pol.getPesoRelacionamento() * 100,
              nE * pol.getPesoCadastroExterno() * 100, pol.getPesoCadastroExterno() * 100));

      lblTrava.setText(bloqueio
              ? "TRAVA AUTOMÁTICA ATIVA: cliente possui parcela em aberto vencida há mais de "
                + pol.getDiasBloqueioAtraso() + " dias! Semáforo forçado para VERMELHO."
              : "");
      lblTrava.setManaged(bloqueio);
      lblTrava.setVisible(bloqueio);

      previewBox.getStyleClass().removeAll("scoring-box-verde", "scoring-box-amarelo", "scoring-box-vermelho");
      if (AvaliacaoCredito.SEMAFORO_VERDE.equals(previewModel.getSemaforo())) {
        previewBox.getStyleClass().add("scoring-box-verde");
        lblEscoreBig.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #166534;");
      } else if (AvaliacaoCredito.SEMAFORO_AMARELO.equals(previewModel.getSemaforo())) {
        previewBox.getStyleClass().add("scoring-box-amarelo");
        lblEscoreBig.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #92400e;");
      } else {
        previewBox.getStyleClass().add("scoring-box-vermelho");
        lblEscoreBig.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #991b1b;");
      }

      if (!edicao) {
        if (AvaliacaoCredito.SEMAFORO_VERMELHO.equals(previewModel.getSemaforo())) {
          cbDecisao.setValue(AvaliacaoCredito.DECISAO_NEGADO);
        } else {
          cbDecisao.setValue(AvaliacaoCredito.DECISAO_APROVADO);
        }
      }
    };

    cbCliente.valueProperty().addListener((o, a, b) -> recalcular.run());
    cbPolitica.valueProperty().addListener((o, a, b) -> recalcular.run());
    slPont.valueProperty().addListener((o, a, b) -> recalcular.run());
    slComp.valueProperty().addListener((o, a, b) -> recalcular.run());
    slRel.valueProperty().addListener((o, a, b) -> recalcular.run());
    slExt.valueProperty().addListener((o, a, b) -> recalcular.run());
    recalcular.run();

    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(10);
    grid.setPadding(new Insets(12));

    Button btnAutoNotas = new Button("Calcular Notas Automaticamente do Histórico");
    btnAutoNotas.getStyleClass().add("btn-secondary");
    btnAutoNotas.setOnAction(e -> {
      Cliente cli = cbCliente.getValue();
      PoliticaCredito pol = cbPolitica.getValue();
      if (cli != null && pol != null) {
        MotorCreditoSad.ResultadoAnalise auto = MotorCreditoSad.analisar(cli, pol, vendaDao.getLista(), 0.0);
        slPont.setValue(auto.notaPontualidade);
        slComp.setValue(auto.notaComprometimento);
        slRel.setValue(auto.notaRelacionamento);
        slExt.setValue(auto.notaCadastroExterno);
      }
    });

    int r = 0;
    grid.add(new Label("Cliente*:"), 0, r);
    grid.add(cbCliente, 1, r++);
    grid.add(new Label("Política de Crédito*:"), 0, r);
    grid.add(cbPolitica, 1, r++);
    grid.add(new Label("Data da Avaliação*:"), 0, r);
    grid.add(dpData, 1, r++);
    grid.add(btnAutoNotas, 1, r++);
    grid.add(new Label("Nota Pontualidade (0–10):"), 0, r);
    grid.add(linhaSlider(slPont, lblValPont), 1, r++);
    grid.add(new Label("Nota Comprometimento (0–10):"), 0, r);
    grid.add(linhaSlider(slComp, lblValComp), 1, r++);
    grid.add(new Label("Nota Relacionamento (0–10):"), 0, r);
    grid.add(linhaSlider(slRel, lblValRel), 1, r++);
    grid.add(new Label("Nota Cadastro Externo (0–10):"), 0, r);
    grid.add(linhaSlider(slExt, lblValExt), 1, r++);
    grid.add(new Label("Decisão Final do Lojista*:"), 0, r);
    grid.add(cbDecisao, 1, r++);
    grid.add(new Label("Justificativa*:"), 0, r);
    grid.add(txtJustificativa, 1, r);

    VBox content = new VBox(12, grid, previewBox);
    content.setPadding(new Insets(4));
    dialog.getDialogPane().setContent(content);

    Button okButton = (Button) dialog.getDialogPane().lookupButton(btnSalvar);
    okButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
      if (cbCliente.getValue() == null || cbPolitica.getValue() == null
              || dpData.getValue() == null || txtJustificativa.getText().trim().isEmpty()) {
        FxUtil.mostrarAviso("Campos obrigatórios", "Selecione Cliente, Política, Data e informe a Justificativa.");
        ev.consume();
      }
    });

    dialog.setResultConverter(btn -> {
      if (btn == btnSalvar) {
        recalcular.run();
        AvaliacaoCredito av = edicao ? existente : new AvaliacaoCredito();
        av.setCliente(cbCliente.getValue());
        av.setPolitica(cbPolitica.getValue());
        av.setDataAvaliacao(FxUtil.toDate(dpData.getValue()));
        av.setNotaPontualidade(arredondarMeio(slPont.getValue()));
        av.setNotaComprometimento(arredondarMeio(slComp.getValue()));
        av.setNotaRelacionamento(arredondarMeio(slRel.getValue()));
        av.setNotaCadastroExterno(arredondarMeio(slExt.getValue()));
        av.setEscoreFinal(previewModel.getEscoreFinal());
        av.setSemaforo(previewModel.getSemaforo());
        av.setLimiteSugerido(previewModel.getLimiteSugerido());
        String dec = cbDecisao.getValue();
        if (AvaliacaoCredito.SEMAFORO_VERMELHO.equals(av.getSemaforo())
                && AvaliacaoCredito.DECISAO_APROVADO.equals(dec)) {
          dec = AvaliacaoCredito.DECISAO_APROVADO_EXCECAO;
        }
        av.setDecisaoLojista(dec);
        av.setJustificativa(txtJustificativa.getText().trim());
        return av;
      }
      return null;
    });

    Optional<AvaliacaoCredito> resultado = dialog.showAndWait();
    if (resultado.isPresent()) {
      AvaliacaoCredito av = resultado.get();
      boolean ok = edicao ? avaliacaoDao.alterar(av) : avaliacaoDao.inserir(av);
      if (ok) {
        recarregar();
        FxUtil.mostrarInfo("Sucesso", edicao
                ? "Avaliação alterada e salva em arquivo!"
                : "Avaliação salva com ID " + av.getId() + " (Escore " + av.getEscoreFinal() + " pts — " + av.getSemaforo() + ")!");
      } else {
        FxUtil.mostrarErro("Erro ao salvar", "Não foi possível gravar a avaliação de crédito.");
      }
    }
  }

  private Slider criarSliderNota(double valorInicial) {
    Slider slider = new Slider(0.0, 10.0, valorInicial);
    slider.setMajorTickUnit(1.0);
    slider.setMinorTickCount(1);
    slider.setSnapToTicks(true);
    slider.setShowTickMarks(true);
    slider.setPrefWidth(290);
    return slider;
  }

  private HBox linhaSlider(Slider slider, Label valor) {
    valor.setMinWidth(38);
    valor.setAlignment(Pos.CENTER_RIGHT);
    valor.setStyle("-fx-font-weight: bold; -fx-font-size: 13.5px; -fx-text-fill: #1e293b;");
    HBox box = new HBox(10, slider, valor);
    box.setAlignment(Pos.CENTER_LEFT);
    return box;
  }

  private double arredondarMeio(double v) {
    return Math.round(v * 2.0) / 2.0;
  }

  @FXML
  private void excluirSelecionada() {
    AvaliacaoCredito sel = tabela.getSelectionModel().getSelectedItem();
    if (sel == null) {
      FxUtil.mostrarAviso("Seleção necessária", "Selecione uma avaliação na tabela para excluir.");
      return;
    }

    for (VendaPrazo v : vendaDao.getLista()) {
      if (v.getAvaliacao() != null && v.getAvaliacao().getId() == sel.getId()) {
        FxUtil.mostrarAviso("Exclusão bloqueada",
                "Não é possível excluir esta avaliação pois existe a Venda a Prazo ID "
                + v.getId() + " vinculada a ela.");
        return;
      }
    }

    if (FxUtil.confirmar("Confirmar exclusão",
            "Deseja realmente excluir a Avaliação de Crédito ID " + sel.getId() + "?")) {
      if (avaliacaoDao.excluir(sel)) {
        recarregar();
        FxUtil.mostrarInfo("Excluída", "Avaliação de crédito excluída do arquivo com sucesso.");
      } else {
        FxUtil.mostrarErro("Erro", "Falha ao excluir avaliação de crédito.");
      }
    }
  }
}
