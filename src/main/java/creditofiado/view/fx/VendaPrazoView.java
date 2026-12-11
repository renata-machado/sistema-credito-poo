package creditofiado.view.fx;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.Cliente;
import creditofiado.model.VendaPrazo;
import creditofiado.model.dao.AvaliacaoCreditoDao;
import creditofiado.model.dao.ClienteDao;
import creditofiado.model.dao.VendaPrazoDao;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class VendaPrazoView {

  private final VendaPrazoDao vendaDao;
  private final ClienteDao clienteDao;
  private final AvaliacaoCreditoDao avaliacaoDao;

  private final VBox root;
  private final ObservableList<VendaPrazo> dados = FXCollections.observableArrayList();
  @FXML
  private TableView<VendaPrazo> tabela;
  @FXML
  private TableColumn<VendaPrazo, Number> colId;
  @FXML
  private TableColumn<VendaPrazo, String> colCliente;
  @FXML
  private TableColumn<VendaPrazo, String> colAval;
  @FXML
  private TableColumn<VendaPrazo, String> colCompra;
  @FXML
  private TableColumn<VendaPrazo, String> colVenc;
  @FXML
  private TableColumn<VendaPrazo, String> colQuit;
  @FXML
  private TableColumn<VendaPrazo, String> colValor;
  @FXML
  private TableColumn<VendaPrazo, String> colStatus;
  @FXML
  private TableColumn<VendaPrazo, String> colAtraso;
  @FXML
  private TextField txtBuscaId;
  @FXML
  private Label lblContagem;

  public VendaPrazoView(VendaPrazoDao vendaDao, ClienteDao clienteDao, AvaliacaoCreditoDao avaliacaoDao) {
    this.vendaDao = vendaDao;
    this.clienteDao = clienteDao;
    this.avaliacaoDao = avaliacaoDao;
    this.root = FxUtil.carregarFxml(VendaPrazoView.class, "VendaPrazoView.fxml", this);
  }

  public Node getView() {
    return root;
  }

  @FXML
  private void initialize() {
    tabela.setItems(dados);
    colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
    colCliente.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getCliente() != null ? d.getValue().getCliente().getNome() : "N/A"));
    colAval.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getAvaliacao() != null
                    ? "ID " + d.getValue().getAvaliacao().getId() + " (" + d.getValue().getAvaliacao().getSemaforo() + ")"
                    : "N/A"));
    colCompra.setCellValueFactory(d -> new SimpleStringProperty(FxUtil.formatarData(d.getValue().getDataCompra())));
    colVenc.setCellValueFactory(d -> new SimpleStringProperty(FxUtil.formatarData(d.getValue().getDataVencimento())));
    colQuit.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getDataQuitacao() != null ? FxUtil.formatarData(d.getValue().getDataQuitacao()) : "Em aberto"));
    colValor.setCellValueFactory(d -> new SimpleStringProperty(FxUtil.formatarMoeda(d.getValue().getValor())));
    colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
    colStatus.setCellFactory(FxUtil.criarCelulaStatusVenda());
    colAtraso.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDiasAtraso() + " dia(s)"));
  }

  @FXML
  private void novaVenda() {
    abrirFormulario(null);
  }

  @FXML
  private void alterarSelecionada() {
    VendaPrazo sel = tabela.getSelectionModel().getSelectedItem();
    if (sel == null) {
      FxUtil.mostrarAviso("Seleção necessária", "Selecione uma venda na tabela para alterar.");
    } else {
      abrirFormulario(sel);
    }
  }

  @FXML
  public void recarregar() {
    txtBuscaId.clear();
    ArrayList<VendaPrazo> lista = vendaDao.getLista();
    lista.sort((a, b) -> Integer.compare(prioridadeStatus(a.getStatus()), prioridadeStatus(b.getStatus())));
    dados.setAll(lista);
    lblContagem.setText("Total exibido: " + dados.size() + " conta(s) (atrasadas aparecem primeiro) — salvo em txt_data/venda_prazo.txt");
  }

  private int prioridadeStatus(String status) {
    if (VendaPrazo.STATUS_ATRASADA.equalsIgnoreCase(status)) {
      return 0;
    }
    if (VendaPrazo.STATUS_ABERTA.equalsIgnoreCase(status)) {
      return 1;
    }
    return 2;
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
      VendaPrazo encontrada = vendaDao.buscar(new VendaPrazo(id));
      dados.clear();
      if (encontrada != null) {
        dados.add(encontrada);
        tabela.getSelectionModel().selectFirst();
        lblContagem.setText("Resultado da busca por ID " + id + ": 1 registro encontrado.");
      } else {
        lblContagem.setText("Nenhuma venda encontrada com ID " + id + ".");
        FxUtil.mostrarAviso("Busca por ID", "Venda a prazo com ID " + id + " não encontrada.");
      }
    } catch (NumberFormatException ex) {
      FxUtil.mostrarErro("ID inválido", "Informe um número inteiro válido.");
    }
  }

  private double calcularSaldoEmAberto(int idCliente, int ignorarVendaId) {
    double total = 0.0;
    for (VendaPrazo v : vendaDao.getLista()) {
      if (v.getId() != ignorarVendaId && v.getCliente() != null
              && v.getCliente().getId() == idCliente && v.getDataQuitacao() == null) {
        total += v.getValor();
      }
    }
    return total;
  }

  @FXML
  private void quitarSelecionada() {
    VendaPrazo sel = tabela.getSelectionModel().getSelectedItem();
    if (sel == null) {
      FxUtil.mostrarAviso("Seleção necessária", "Selecione uma venda em aberto para registrar a quitação.");
      return;
    }
    if (sel.getDataQuitacao() != null) {
      FxUtil.mostrarInfo("Já quitada", "Esta venda já foi quitada em " + FxUtil.formatarData(sel.getDataQuitacao()) + ".");
      return;
    }
    if (FxUtil.confirmar("Registrar Baixa de Pagamento",
            "Confirmar quitação da Venda ID " + sel.getId() + " (" + FxUtil.formatarMoeda(sel.getValor())
            + ") com data de hoje?")) {
      sel.setDataQuitacao(new Date());
      sel.atualizarStatusEAtraso(new Date());
      if (vendaDao.alterar(sel)) {
        recarregar();
        FxUtil.mostrarInfo("Pagamento registrado",
                "Baixa efetuada com sucesso! Status atualizado para " + sel.getStatus() + ".");
      } else {
        FxUtil.mostrarErro("Erro", "Falha ao salvar quitação da venda.");
      }
    }
  }

  private void abrirFormulario(VendaPrazo existente) {
    ArrayList<Cliente> clientes = clienteDao.getLista();
    ArrayList<AvaliacaoCredito> todasAvaliacoes = avaliacaoDao.getLista();
    if (clientes.isEmpty() || todasAvaliacoes.isEmpty()) {
      FxUtil.mostrarAviso("Cadastros necessários",
              "É necessário ter ao menos um Cliente e uma Avaliação de Crédito cadastrados.");
      return;
    }

    boolean edicao = (existente != null);
    Dialog<VendaPrazo> dialog = new Dialog<>();
    dialog.setTitle(edicao ? "Alterar Venda a Prazo (ID " + existente.getId() + ")" : "Nova Venda a Prazo (Fiado)");
    dialog.setHeaderText("Associe a venda ao cliente e à sua avaliação de crédito");

    ButtonType btnSalvar = new ButtonType("Salvar Venda", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(btnSalvar, ButtonType.CANCEL);

    ComboBox<Cliente> cbCliente = new ComboBox<>(FXCollections.observableArrayList(clientes));
    cbCliente.setMaxWidth(Double.MAX_VALUE);
    cbCliente.setConverter(new StringConverter<Cliente>() {
      @Override
      public String toString(Cliente c) {
        return c == null ? "" : c.getId() + " - " + c.getNome();
      }
      @Override
      public Cliente fromString(String s) {
        return null;
      }
    });

    ComboBox<AvaliacaoCredito> cbAvaliacao = new ComboBox<>();
    cbAvaliacao.setMaxWidth(Double.MAX_VALUE);
    cbAvaliacao.setConverter(new StringConverter<AvaliacaoCredito>() {
      @Override
      public String toString(AvaliacaoCredito a) {
        return a == null ? "" : "ID " + a.getId() + " | " + a.getSemaforo()
                + " (" + a.getEscoreFinal() + " pts) | Limite: " + FxUtil.formatarMoeda(a.getLimiteSugerido());
      }
      @Override
      public AvaliacaoCredito fromString(String s) {
        return null;
      }
    });

    Label lblResumoLimite = new Label();
    lblResumoLimite.setWrapText(true);
    lblResumoLimite.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

    TextField txtValor = new TextField(edicao ? String.valueOf(existente.getValor()) : "100.00");
    DatePicker dpCompra = new DatePicker(edicao && existente.getDataCompra() != null
            ? FxUtil.toLocalDate(existente.getDataCompra()) : LocalDate.now());
    DatePicker dpVenc = new DatePicker(edicao && existente.getDataVencimento() != null
            ? FxUtil.toLocalDate(existente.getDataVencimento()) : LocalDate.now().plusDays(30));
    DatePicker dpQuit = new DatePicker(edicao && existente.getDataQuitacao() != null
            ? FxUtil.toLocalDate(existente.getDataQuitacao()) : null);
    dpQuit.setPromptText("Deixe vazio se em aberto");

    dpCompra.setMaxWidth(Double.MAX_VALUE);
    dpVenc.setMaxWidth(Double.MAX_VALUE);
    dpQuit.setMaxWidth(Double.MAX_VALUE);

    TextArea txtObs = new TextArea(edicao ? existente.getObservacao() : "");
    txtObs.setPrefRowCount(3);
    txtObs.setWrapText(true);

    Runnable atualizarAvaliacoes = () -> {
      Cliente cli = cbCliente.getValue();
      List<AvaliacaoCredito> filtradas = new ArrayList<>();
      if (cli != null) {
        for (AvaliacaoCredito av : todasAvaliacoes) {
          if (av.getCliente() != null && av.getCliente().getId() == cli.getId()) {
            filtradas.add(av);
          }
        }
      }
      cbAvaliacao.setItems(FXCollections.observableArrayList(filtradas));
      if (!filtradas.isEmpty()) {
        cbAvaliacao.getSelectionModel().selectLast();
      } else {
        cbAvaliacao.setValue(null);
      }
    };

    Runnable atualizarAlertaLimite = () -> {
      Cliente cli = cbCliente.getValue();
      AvaliacaoCredito av = cbAvaliacao.getValue();
      if (cli == null || av == null) {
        lblResumoLimite.setText("Este cliente não possui avaliação de crédito cadastrada.");
        lblResumoLimite.setStyle("-fx-text-fill: #991b1b; -fx-font-weight: bold;");
        return;
      }
      double saldoAberto = calcularSaldoEmAberto(cli.getId(), edicao ? existente.getId() : -1);
      double valorCompra = 0.0;
      try {
        valorCompra = FxUtil.parseDouble(txtValor.getText());
      } catch (NumberFormatException ignored) {
      }
      double totalComCompra = (dpQuit.getValue() == null) ? saldoAberto + valorCompra : saldoAberto;
      boolean excede = totalComCompra > av.getLimiteSugerido();
      lblResumoLimite.setText(String.format(FxUtil.PT_BR,
              "Saldo em aberto: %s | Com esta compra: %s | Limite sugerido: %s %s",
              FxUtil.formatarMoeda(saldoAberto),
              FxUtil.formatarMoeda(totalComCompra),
              FxUtil.formatarMoeda(av.getLimiteSugerido()),
              excede ? "(EXCEDE LIMITE!)" : "(Dentro do limite)"));
      lblResumoLimite.setStyle(excede
              ? "-fx-text-fill: #b91c1c; -fx-font-weight: bold;"
              : "-fx-text-fill: #166534; -fx-font-weight: bold;");
    };

    cbCliente.valueProperty().addListener((o, a, b) -> {
      atualizarAvaliacoes.run();
      atualizarAlertaLimite.run();
    });
    cbAvaliacao.valueProperty().addListener((o, a, b) -> atualizarAlertaLimite.run());
    txtValor.textProperty().addListener((o, a, b) -> atualizarAlertaLimite.run());
    dpQuit.valueProperty().addListener((o, a, b) -> atualizarAlertaLimite.run());

    if (edicao && existente.getCliente() != null) {
      for (Cliente c : clientes) {
        if (c.getId() == existente.getCliente().getId()) {
          cbCliente.setValue(c);
          break;
        }
      }
      atualizarAvaliacoes.run();
      if (existente.getAvaliacao() != null) {
        for (AvaliacaoCredito av : cbAvaliacao.getItems()) {
          if (av.getId() == existente.getAvaliacao().getId()) {
            cbAvaliacao.setValue(av);
            break;
          }
        }
      }
    } else {
      cbCliente.getSelectionModel().selectFirst();
      atualizarAvaliacoes.run();
    }
    atualizarAlertaLimite.run();

    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(10);
    grid.setPadding(new Insets(16));
    grid.setPrefWidth(520);

    int r = 0;
    grid.add(new Label("Cliente*:"), 0, r);
    grid.add(cbCliente, 1, r++);
    grid.add(new Label("Avaliação Vinculada*:"), 0, r);
    grid.add(cbAvaliacao, 1, r++);
    grid.add(new Label("Valor da Venda (R$)*:"), 0, r);
    grid.add(txtValor, 1, r++);
    grid.add(lblResumoLimite, 1, r++);
    grid.add(new Label("Data da Compra*:"), 0, r);
    grid.add(dpCompra, 1, r++);
    grid.add(new Label("Data de Vencimento*:"), 0, r);
    grid.add(dpVenc, 1, r++);
    grid.add(new Label("Data de Quitação:"), 0, r);
    grid.add(dpQuit, 1, r++);
    grid.add(new Label("Observação*:"), 0, r);
    grid.add(txtObs, 1, r);

    dialog.getDialogPane().setContent(grid);

    Button okButton = (Button) dialog.getDialogPane().lookupButton(btnSalvar);
    okButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
      if (cbCliente.getValue() == null || cbAvaliacao.getValue() == null
              || dpCompra.getValue() == null || dpVenc.getValue() == null
              || txtObs.getText().trim().isEmpty()) {
        FxUtil.mostrarAviso("Campos obrigatórios", "Preencha Cliente, Avaliação, Valor, Datas e Observação.");
        ev.consume();
        return;
      }
      double valor;
      try {
        valor = FxUtil.parseDouble(txtValor.getText());
        if (valor <= 0) {
          FxUtil.mostrarAviso("Valor inválido", "O valor da venda deve ser maior que zero.");
          ev.consume();
          return;
        }
      } catch (NumberFormatException ex) {
        FxUtil.mostrarErro("Valor inválido", "Informe um valor decimal válido.");
        ev.consume();
        return;
      }
      double saldoAberto = calcularSaldoEmAberto(cbCliente.getValue().getId(), edicao ? existente.getId() : -1);
      if (dpQuit.getValue() == null && saldoAberto + valor > cbAvaliacao.getValue().getLimiteSugerido()) {
        boolean prosseguir = FxUtil.confirmar("Alerta de Limite do SAD",
                "Saldo em aberto (" + FxUtil.formatarMoeda(saldoAberto) + ") + Nova compra ("
                + FxUtil.formatarMoeda(valor) + ") excede o limite sugerido ("
                + FxUtil.formatarMoeda(cbAvaliacao.getValue().getLimiteSugerido()) + ").\n\n"
                + "Deseja registrar a venda mesmo assim (exceção do lojista)?");
        if (!prosseguir) {
          ev.consume();
        }
      }
    });

    dialog.setResultConverter(btn -> {
      if (btn == btnSalvar) {
        VendaPrazo v = edicao ? existente : new VendaPrazo();
        v.setCliente(cbCliente.getValue());
        v.setAvaliacao(cbAvaliacao.getValue());
        v.setDataCompra(FxUtil.toDate(dpCompra.getValue()));
        v.setDataVencimento(FxUtil.toDate(dpVenc.getValue()));
        v.setDataQuitacao(FxUtil.toDate(dpQuit.getValue()));
        v.setValor(FxUtil.parseDouble(txtValor.getText()));
        v.setObservacao(txtObs.getText().trim());
        v.atualizarStatusEAtraso(new Date());
        return v;
      }
      return null;
    });

    Optional<VendaPrazo> resultado = dialog.showAndWait();
    if (resultado.isPresent()) {
      VendaPrazo venda = resultado.get();
      boolean ok = edicao ? vendaDao.alterar(venda) : vendaDao.inserir(venda);
      if (ok) {
        recarregar();
        FxUtil.mostrarInfo("Sucesso", edicao
                ? "Venda alterada e salva em arquivo! Status: " + venda.getStatus()
                : "Venda registrada com ID " + venda.getId() + " e salva em arquivo!");
      } else {
        FxUtil.mostrarErro("Erro ao salvar", "Não foi possível gravar a venda a prazo.");
      }
    }
  }

  @FXML
  private void excluirSelecionada() {
    VendaPrazo sel = tabela.getSelectionModel().getSelectedItem();
    if (sel == null) {
      FxUtil.mostrarAviso("Seleção necessária", "Selecione uma venda na tabela para excluir.");
      return;
    }
    if (FxUtil.confirmar("Confirmar exclusão",
            "Deseja realmente excluir a Venda a Prazo ID " + sel.getId() + " (" + FxUtil.formatarMoeda(sel.getValor()) + ")?")) {
      if (vendaDao.excluir(sel)) {
        recarregar();
        FxUtil.mostrarInfo("Excluída", "Venda a prazo excluída do arquivo com sucesso.");
      } else {
        FxUtil.mostrarErro("Erro", "Falha ao excluir venda a prazo.");
      }
    }
  }
}
