package creditofiado.view.fx;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.PoliticaCredito;
import creditofiado.model.dao.AvaliacaoCreditoDao;
import creditofiado.model.dao.PoliticaCreditoDao;
import java.util.Optional;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class PoliticaCreditoView {

  private final PoliticaCreditoDao politicaDao;
  private final AvaliacaoCreditoDao avaliacaoDao;

  private final VBox root;
  private final ObservableList<PoliticaCredito> dados = FXCollections.observableArrayList();
  @FXML
  private TableView<PoliticaCredito> tabela;
  @FXML
  private TableColumn<PoliticaCredito, Number> colId;
  @FXML
  private TableColumn<PoliticaCredito, String> colNome;
  @FXML
  private TableColumn<PoliticaCredito, String> colPesos;
  @FXML
  private TableColumn<PoliticaCredito, String> colCortes;
  @FXML
  private TableColumn<PoliticaCredito, String> colPerc;
  @FXML
  private TableColumn<PoliticaCredito, String> colBloq;
  @FXML
  private TableColumn<PoliticaCredito, String> colTeto;
  @FXML
  private TextField txtBuscaId;
  @FXML
  private Label lblContagem;

  public PoliticaCreditoView(PoliticaCreditoDao politicaDao, AvaliacaoCreditoDao avaliacaoDao) {
    this.politicaDao = politicaDao;
    this.avaliacaoDao = avaliacaoDao;
    this.root = FxUtil.carregarFxml(PoliticaCreditoView.class, "PoliticaCreditoView.fxml", this);
  }

  public Node getView() {
    return root;
  }

  @FXML
  private void initialize() {
    tabela.setItems(dados);
    colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
    colNome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNome()));
    colPesos.setCellValueFactory(d -> new SimpleStringProperty(String.format(FxUtil.PT_BR,
            "%.2f / %.2f / %.2f / %.2f",
            d.getValue().getPesoPontualidade(),
            d.getValue().getPesoComprometimento(),
            d.getValue().getPesoRelacionamento(),
            d.getValue().getPesoCadastroExterno())));
    colCortes.setCellValueFactory(d -> new SimpleStringProperty(
            ">= " + d.getValue().getCorteVerde() + " / >= " + d.getValue().getCorteAmarelo()));
    colPerc.setCellValueFactory(d -> new SimpleStringProperty(String.format(FxUtil.PT_BR,
            "%.0f%% / %.0f%%",
            d.getValue().getPercentualLimiteVerde() * 100.0,
            d.getValue().getPercentualLimiteAmarelo() * 100.0)));
    colBloq.setCellValueFactory(d -> new SimpleStringProperty("> " + d.getValue().getDiasBloqueioAtraso() + " dias"));
    colTeto.setCellValueFactory(d -> new SimpleStringProperty(FxUtil.formatarMoeda(d.getValue().getTetoMaximoAbsoluto())));
  }

  @FXML
  private void novaPolitica() {
    abrirFormulario(null);
  }

  @FXML
  private void alterarSelecionada() {
    PoliticaCredito sel = tabela.getSelectionModel().getSelectedItem();
    if (sel == null) {
      FxUtil.mostrarAviso("Seleção necessária", "Selecione uma política na tabela para alterar.");
    } else {
      abrirFormulario(sel);
    }
  }

  @FXML
  public void recarregar() {
    txtBuscaId.clear();
    dados.setAll(politicaDao.getLista());
    lblContagem.setText("Total exibido: " + dados.size() + " política(s) — salvo em txt_data/politica_credito.txt");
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
      PoliticaCredito encontrada = politicaDao.buscar(new PoliticaCredito(id));
      dados.clear();
      if (encontrada != null) {
        dados.add(encontrada);
        tabela.getSelectionModel().selectFirst();
        lblContagem.setText("Resultado da busca por ID " + id + ": 1 registro encontrado.");
      } else {
        lblContagem.setText("Nenhuma política encontrada com ID " + id + ".");
        FxUtil.mostrarAviso("Busca por ID", "Política de crédito com ID " + id + " não encontrada.");
      }
    } catch (NumberFormatException ex) {
      FxUtil.mostrarErro("ID inválido", "Informe um número inteiro válido.");
    }
  }

  private void abrirFormulario(PoliticaCredito existente) {
    boolean edicao = (existente != null);
    Dialog<PoliticaCredito> dialog = new Dialog<>();
    dialog.setTitle(edicao ? "Alterar Política de Crédito (ID " + existente.getId() + ")" : "Nova Política de Crédito");
    dialog.setHeaderText("Configure os pesos (soma ideal = 1,00), cortes e regras de limite");

    ButtonType btnSalvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(btnSalvar, ButtonType.CANCEL);

    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(10);
    grid.setPadding(new Insets(16));

    TextField txtNome = new TextField(edicao ? existente.getNome() : "");
    txtNome.setPrefWidth(280);
    TextField txtPesoP = new TextField(edicao ? String.valueOf(existente.getPesoPontualidade()) : "0.40");
    TextField txtPesoC = new TextField(edicao ? String.valueOf(existente.getPesoComprometimento()) : "0.25");
    TextField txtPesoR = new TextField(edicao ? String.valueOf(existente.getPesoRelacionamento()) : "0.20");
    TextField txtPesoE = new TextField(edicao ? String.valueOf(existente.getPesoCadastroExterno()) : "0.15");
    TextField txtCorteV = new TextField(edicao ? String.valueOf(existente.getCorteVerde()) : "700");
    TextField txtCorteA = new TextField(edicao ? String.valueOf(existente.getCorteAmarelo()) : "450");
    TextField txtPercV = new TextField(edicao ? String.valueOf(existente.getPercentualLimiteVerde()) : "0.20");
    TextField txtPercA = new TextField(edicao ? String.valueOf(existente.getPercentualLimiteAmarelo()) : "0.10");
    TextField txtDiasBloq = new TextField(edicao ? String.valueOf(existente.getDiasBloqueioAtraso()) : "15");
    TextField txtTeto = new TextField(edicao ? String.valueOf(existente.getTetoMaximoAbsoluto()) : "1000.0");

    Label lblSomaPesos = new Label();
    Runnable atualizarSoma = () -> {
      try {
        double soma = FxUtil.parseDouble(txtPesoP.getText())
                + FxUtil.parseDouble(txtPesoC.getText())
                + FxUtil.parseDouble(txtPesoR.getText())
                + FxUtil.parseDouble(txtPesoE.getText());
        boolean valida = Math.abs(soma - 1.0) <= 0.001;
        lblSomaPesos.setText(String.format(FxUtil.PT_BR,
                "Soma dos pesos: %.2f %s", soma, valida ? "(OK)" : "(recomendado: 1,00)"));
        lblSomaPesos.setStyle(valida ? "-fx-text-fill: #166534; -fx-font-weight: bold;"
                : "-fx-text-fill: #b45309; -fx-font-weight: bold;");
      } catch (NumberFormatException ex) {
        lblSomaPesos.setText("Soma dos pesos: valor inválido");
        lblSomaPesos.setStyle("-fx-text-fill: #991b1b; -fx-font-weight: bold;");
      }
    };
    txtPesoP.textProperty().addListener((o, a, b) -> atualizarSoma.run());
    txtPesoC.textProperty().addListener((o, a, b) -> atualizarSoma.run());
    txtPesoR.textProperty().addListener((o, a, b) -> atualizarSoma.run());
    txtPesoE.textProperty().addListener((o, a, b) -> atualizarSoma.run());
    atualizarSoma.run();

    int row = 0;
    grid.add(new Label("Nome da política*:"), 0, row);
    grid.add(txtNome, 1, row++);
    grid.add(new Label("Peso Pontualidade (0–1):"), 0, row);
    grid.add(txtPesoP, 1, row++);
    grid.add(new Label("Peso Comprometimento Renda (0–1):"), 0, row);
    grid.add(txtPesoC, 1, row++);
    grid.add(new Label("Peso Relacionamento Loja (0–1):"), 0, row);
    grid.add(txtPesoR, 1, row++);
    grid.add(new Label("Peso Cadastro Externo (0–1):"), 0, row);
    grid.add(txtPesoE, 1, row++);
    grid.add(lblSomaPesos, 1, row++);
    grid.add(new Label("Corte VERDE (0–1000):"), 0, row);
    grid.add(txtCorteV, 1, row++);
    grid.add(new Label("Corte AMARELO (0–1000):"), 0, row);
    grid.add(txtCorteA, 1, row++);
    grid.add(new Label("Percentual limite VERDE (ex.: 0.20):"), 0, row);
    grid.add(txtPercV, 1, row++);
    grid.add(new Label("Percentual limite AMARELO (ex.: 0.10):"), 0, row);
    grid.add(txtPercA, 1, row++);
    grid.add(new Label("Trava bloqueio por atraso (dias):"), 0, row);
    grid.add(txtDiasBloq, 1, row++);
    grid.add(new Label("Teto máximo absoluto por CPF (R$):"), 0, row);
    grid.add(txtTeto, 1, row);

    dialog.getDialogPane().setContent(grid);

    Button okButton = (Button) dialog.getDialogPane().lookupButton(btnSalvar);
    okButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
      if (txtNome.getText().trim().isEmpty()) {
        FxUtil.mostrarAviso("Campo obrigatório", "Informe o nome da política de crédito.");
        ev.consume();
        return;
      }
      try {
        double pP = FxUtil.parseDouble(txtPesoP.getText());
        double pC = FxUtil.parseDouble(txtPesoC.getText());
        double pR = FxUtil.parseDouble(txtPesoR.getText());
        double pE = FxUtil.parseDouble(txtPesoE.getText());
        int cV = FxUtil.parseInt(txtCorteV.getText());
        int cA = FxUtil.parseInt(txtCorteA.getText());
        double percV = FxUtil.parseDouble(txtPercV.getText());
        double percA = FxUtil.parseDouble(txtPercA.getText());
        int dias = FxUtil.parseInt(txtDiasBloq.getText());
        double teto = FxUtil.parseDouble(txtTeto.getText());
        if (pP < 0 || pC < 0 || pR < 0 || pE < 0 || cV < 0 || cV > 1000 || cA < 0 || cA > cV
                || percV < 0 || percV > 1 || percA < 0 || percA > 1 || dias < 0 || teto < 0) {
          FxUtil.mostrarAviso("Valores inválidos",
                  "Verifique as faixas: pesos/percentuais entre 0 e 1, 0 <= Corte Amarelo <= Corte Verde <= 1000.");
          ev.consume();
        }
      } catch (NumberFormatException ex) {
        FxUtil.mostrarErro("Erro numérico", "Verifique os campos numéricos informados.");
        ev.consume();
      }
    });

    dialog.setResultConverter(btn -> {
      if (btn == btnSalvar) {
        PoliticaCredito p = edicao ? existente : new PoliticaCredito();
        p.setNome(txtNome.getText().trim());
        p.setPesoPontualidade(FxUtil.parseDouble(txtPesoP.getText()));
        p.setPesoComprometimento(FxUtil.parseDouble(txtPesoC.getText()));
        p.setPesoRelacionamento(FxUtil.parseDouble(txtPesoR.getText()));
        p.setPesoCadastroExterno(FxUtil.parseDouble(txtPesoE.getText()));
        p.setCorteVerde(FxUtil.parseInt(txtCorteV.getText()));
        p.setCorteAmarelo(FxUtil.parseInt(txtCorteA.getText()));
        p.setPercentualLimiteVerde(FxUtil.parseDouble(txtPercV.getText()));
        p.setPercentualLimiteAmarelo(FxUtil.parseDouble(txtPercA.getText()));
        p.setDiasBloqueioAtraso(FxUtil.parseInt(txtDiasBloq.getText()));
        p.setTetoMaximoAbsoluto(FxUtil.parseDouble(txtTeto.getText()));
        return p;
      }
      return null;
    });

    Optional<PoliticaCredito> resultado = dialog.showAndWait();
    if (resultado.isPresent()) {
      PoliticaCredito politica = resultado.get();
      boolean ok = edicao ? politicaDao.alterar(politica) : politicaDao.inserir(politica);
      if (ok) {
        recarregar();
        FxUtil.mostrarInfo("Sucesso", edicao
                ? "Política de crédito alterada e salva em arquivo!"
                : "Política de crédito inserida com ID " + politica.getId() + " e salva em arquivo!");
      } else {
        FxUtil.mostrarErro("Erro ao salvar", "Não foi possível gravar a política de crédito.");
      }
    }
  }

  @FXML
  private void excluirSelecionada() {
    PoliticaCredito sel = tabela.getSelectionModel().getSelectedItem();
    if (sel == null) {
      FxUtil.mostrarAviso("Seleção necessária", "Selecione uma política na tabela para excluir.");
      return;
    }

    for (AvaliacaoCredito av : avaliacaoDao.getLista()) {
      if (av.getPolitica() != null && av.getPolitica().getId() == sel.getId()) {
        FxUtil.mostrarAviso("Exclusão bloqueada",
                "Não é possível excluir esta política pois existe a Avaliação de Crédito ID "
                + av.getId() + " vinculada a ela.");
        return;
      }
    }

    if (FxUtil.confirmar("Confirmar exclusão",
            "Deseja realmente excluir a política \"" + sel.getNome() + "\" (ID " + sel.getId() + ")?")) {
      if (politicaDao.excluir(sel)) {
        recarregar();
        FxUtil.mostrarInfo("Excluída", "Política de crédito excluída do arquivo com sucesso.");
      } else {
        FxUtil.mostrarErro("Erro", "Falha ao excluir política de crédito.");
      }
    }
  }
}
