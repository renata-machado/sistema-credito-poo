package creditofiado.view.fx;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.Cliente;
import creditofiado.model.VendaPrazo;
import creditofiado.model.dao.AvaliacaoCreditoDao;
import creditofiado.model.dao.ClienteDao;
import creditofiado.model.dao.VendaPrazoDao;
import java.util.Optional;
import javafx.beans.property.SimpleBooleanProperty;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class ClienteView {

  private final ClienteDao clienteDao;
  private final AvaliacaoCreditoDao avaliacaoDao;
  private final VendaPrazoDao vendaDao;

  private final VBox root;
  private final ObservableList<Cliente> dados = FXCollections.observableArrayList();
  @FXML
  private TableView<Cliente> tabela;
  @FXML
  private TableColumn<Cliente, Number> colId;
  @FXML
  private TableColumn<Cliente, String> colNome;
  @FXML
  private TableColumn<Cliente, String> colCpf;
  @FXML
  private TableColumn<Cliente, String> colTel;
  @FXML
  private TableColumn<Cliente, String> colRenda;
  @FXML
  private TableColumn<Cliente, String> colVinculo;
  @FXML
  private TableColumn<Cliente, String> colTempos;
  @FXML
  private TableColumn<Cliente, Boolean> colRestricao;
  @FXML
  private TextField txtBuscaId;
  @FXML
  private Label lblContagem;

  public ClienteView(ClienteDao clienteDao, AvaliacaoCreditoDao avaliacaoDao, VendaPrazoDao vendaDao) {
    this.clienteDao = clienteDao;
    this.avaliacaoDao = avaliacaoDao;
    this.vendaDao = vendaDao;
    this.root = FxUtil.carregarFxml(ClienteView.class, "ClienteView.fxml", this);
  }

  public Node getView() {
    return root;
  }

  public void abrirNovoCliente() {
    abrirFormulario(null);
  }

  @FXML
  private void initialize() {
    tabela.setItems(dados);
    colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
    colNome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNome()));
    colCpf.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCpf()));
    colTel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefone()));
    colRenda.setCellValueFactory(d -> new SimpleStringProperty(FxUtil.formatarMoeda(d.getValue().getRendaDeclarada())));
    colVinculo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVinculoOcupacional()));
    colTempos.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getTempoResidenciaMeses() + "m / " + d.getValue().getTempoRelacionamentoMeses() + "m"));
    colRestricao.setCellValueFactory(d -> new SimpleBooleanProperty(d.getValue().isRestricaoExterna()));
    colRestricao.setCellFactory(FxUtil.criarCelulaRestricao());
  }

  @FXML
  private void novoCliente() {
    abrirFormulario(null);
  }

  @FXML
  private void alterarSelecionado() {
    Cliente sel = tabela.getSelectionModel().getSelectedItem();
    if (sel == null) {
      FxUtil.mostrarAviso("Seleção necessária", "Selecione um cliente na tabela para alterar.");
    } else {
      abrirFormulario(sel);
    }
  }

  @FXML
  public void recarregar() {
    txtBuscaId.clear();
    dados.setAll(clienteDao.getLista());
    lblContagem.setText("Total exibido: " + dados.size() + " cliente(s) — salvo em txt_data/cliente.txt");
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
      Cliente encontrado = clienteDao.buscar(new Cliente(id));
      dados.clear();
      if (encontrado != null) {
        dados.add(encontrado);
        tabela.getSelectionModel().selectFirst();
        lblContagem.setText("Resultado da busca por ID " + id + ": 1 registro encontrado.");
      } else {
        lblContagem.setText("Nenhum cliente encontrado com ID " + id + ".");
        FxUtil.mostrarAviso("Busca por ID", "Cliente com ID " + id + " não encontrado.");
      }
    } catch (NumberFormatException ex) {
      FxUtil.mostrarErro("ID inválido", "Informe um número inteiro válido para a busca.");
    }
  }

  private void abrirFormulario(Cliente existente) {
    boolean edicao = (existente != null);
    Dialog<Cliente> dialog = new Dialog<>();
    dialog.setTitle(edicao ? "Alterar Cliente (ID " + existente.getId() + ")" : "Novo Cliente");
    dialog.setHeaderText(edicao ? "Atualize os dados do cliente" : "Preencha os dados cadastrais do novo cliente");

    ButtonType btnSalvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(btnSalvar, ButtonType.CANCEL);

    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(10);
    grid.setPadding(new Insets(16));

    TextField txtNome = new TextField(edicao ? existente.getNome() : "");
    txtNome.setPrefWidth(320);
    TextField txtCpf = new TextField(edicao ? existente.getCpf() : "");
    TextField txtTelefone = new TextField(edicao ? existente.getTelefone() : "");
    TextField txtEndereco = new TextField(edicao ? existente.getEndereco() : "");
    TextField txtTempoRes = new TextField(edicao ? String.valueOf(existente.getTempoResidenciaMeses()) : "12");
    TextField txtTempoRel = new TextField(edicao ? String.valueOf(existente.getTempoRelacionamentoMeses()) : "0");
    TextField txtRenda = new TextField(edicao ? String.valueOf(existente.getRendaDeclarada()) : "1800.00");

    ComboBox<String> cbVinculo = new ComboBox<>(FXCollections.observableArrayList(
            "CLT", "Autônomo", "Aposentado", "Servidor Público", "Empresário", "Informal"));
    cbVinculo.setEditable(true);
    cbVinculo.setValue(edicao ? existente.getVinculoOcupacional() : "CLT");
    cbVinculo.setMaxWidth(Double.MAX_VALUE);

    CheckBox chkRestricao = new CheckBox("Possui restrição ativa no SPC/Serasa");
    chkRestricao.setSelected(edicao && existente.isRestricaoExterna());

    int row = 0;
    grid.add(new Label("Nome completo*:"), 0, row);
    grid.add(txtNome, 1, row++);
    grid.add(new Label("CPF*:"), 0, row);
    grid.add(txtCpf, 1, row++);
    grid.add(new Label("Telefone*:"), 0, row);
    grid.add(txtTelefone, 1, row++);
    grid.add(new Label("Endereço*:"), 0, row);
    grid.add(txtEndereco, 1, row++);
    grid.add(new Label("Tempo residência (meses)*:"), 0, row);
    grid.add(txtTempoRes, 1, row++);
    grid.add(new Label("Tempo relacionamento loja (meses)*:"), 0, row);
    grid.add(txtTempoRel, 1, row++);
    grid.add(new Label("Renda declarada (R$)*:"), 0, row);
    grid.add(txtRenda, 1, row++);
    grid.add(new Label("Vínculo ocupacional*:"), 0, row);
    grid.add(cbVinculo, 1, row++);
    grid.add(new Label("Situação externa:"), 0, row);
    grid.add(chkRestricao, 1, row);

    dialog.getDialogPane().setContent(grid);

    Button okButton = (Button) dialog.getDialogPane().lookupButton(btnSalvar);
    okButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
      if (txtNome.getText().trim().isEmpty() || txtCpf.getText().trim().isEmpty()
              || txtTelefone.getText().trim().isEmpty() || txtEndereco.getText().trim().isEmpty()
              || cbVinculo.getEditor().getText().trim().isEmpty()) {
        FxUtil.mostrarAviso("Campos obrigatórios", "Preencha todos os campos obrigatórios (*).");
        ev.consume();
        return;
      }
      try {
        int res = FxUtil.parseInt(txtTempoRes.getText());
        int rel = FxUtil.parseInt(txtTempoRel.getText());
        double renda = FxUtil.parseDouble(txtRenda.getText());
        if (res < 0 || rel < 0 || renda < 0) {
          FxUtil.mostrarAviso("Valores inválidos", "Tempos e renda não podem ser negativos.");
          ev.consume();
        }
      } catch (NumberFormatException ex) {
        FxUtil.mostrarErro("Erro numérico", "Verifique os campos de tempo (inteiros) e renda (decimal).");
        ev.consume();
      }
    });

    dialog.setResultConverter(btn -> {
      if (btn == btnSalvar) {
        String vinculo = cbVinculo.getEditor().getText().trim();
        Cliente c = edicao ? existente : new Cliente();
        c.setNome(txtNome.getText().trim());
        c.setCpf(txtCpf.getText().trim());
        c.setTelefone(txtTelefone.getText().trim());
        c.setEndereco(txtEndereco.getText().trim());
        c.setTempoResidenciaMeses(FxUtil.parseInt(txtTempoRes.getText()));
        c.setTempoRelacionamentoMeses(FxUtil.parseInt(txtTempoRel.getText()));
        c.setRendaDeclarada(FxUtil.parseDouble(txtRenda.getText()));
        c.setVinculoOcupacional(vinculo);
        c.setRestricaoExterna(chkRestricao.isSelected());
        return c;
      }
      return null;
    });

    Optional<Cliente> resultado = dialog.showAndWait();
    if (resultado.isPresent()) {
      Cliente cliente = resultado.get();
      boolean ok = edicao ? clienteDao.alterar(cliente) : clienteDao.inserir(cliente);
      if (ok) {
        recarregar();
        FxUtil.mostrarInfo("Sucesso", edicao
                ? "Cliente alterado e salvo em arquivo!"
                : "Cliente inserido com ID " + cliente.getId() + " e salvo em arquivo!");
      } else {
        FxUtil.mostrarErro("Erro ao salvar", "Não foi possível gravar os dados do cliente.");
      }
    }
  }

  @FXML
  private void excluirSelecionado() {
    Cliente sel = tabela.getSelectionModel().getSelectedItem();
    if (sel == null) {
      FxUtil.mostrarAviso("Seleção necessária", "Selecione um cliente na tabela para excluir.");
      return;
    }

    for (AvaliacaoCredito av : avaliacaoDao.getLista()) {
      if (av.getCliente() != null && av.getCliente().getId() == sel.getId()) {
        FxUtil.mostrarAviso("Exclusão bloqueada",
                "Não é possível excluir este cliente pois existe a Avaliação de Crédito ID "
                + av.getId() + " vinculada a ele.");
        return;
      }
    }
    for (VendaPrazo v : vendaDao.getLista()) {
      if (v.getCliente() != null && v.getCliente().getId() == sel.getId()) {
        FxUtil.mostrarAviso("Exclusão bloqueada",
                "Não é possível excluir este cliente pois existe a Venda a Prazo ID "
                + v.getId() + " vinculada a ele.");
        return;
      }
    }

    if (FxUtil.confirmar("Confirmar exclusão",
            "Deseja realmente excluir o cliente \"" + sel.getNome() + "\" (ID " + sel.getId() + ")?")) {
      if (clienteDao.excluir(sel)) {
        recarregar();
        FxUtil.mostrarInfo("Excluído", "Cliente excluído do arquivo com sucesso.");
      } else {
        FxUtil.mostrarErro("Erro", "Falha ao excluir cliente.");
      }
    }
  }
}
