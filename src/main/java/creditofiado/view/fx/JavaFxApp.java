package creditofiado.view.fx;

import creditofiado.model.dao.AvaliacaoCreditoDao;
import creditofiado.model.dao.ClienteDao;
import creditofiado.model.dao.DaoFactory;
import creditofiado.model.dao.PoliticaCreditoDao;
import creditofiado.model.dao.VendaPrazoDao;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class JavaFxApp extends Application {

  private PoliticaCreditoDao politicaDao;
  private ClienteDao clienteDao;
  private AvaliacaoCreditoDao avaliacaoDao;
  private VendaPrazoDao vendaDao;

  @FXML
  private BorderPane rootLayout;
  @FXML
  private Button btnBalcao;
  @FXML
  private Button btnCaderneta;
  @FXML
  private Button btnClientes;
  @FXML
  private Button btnResumo;
  @FXML
  private Button btnAnalises;
  @FXML
  private Button btnRegras;

  private List<Button> navButtons;

  private BalcaoFiadoView balcaoView;
  private VendaPrazoView vendaView;
  private ClienteView clienteView;
  private PainelSadView painelSadView;
  private AvaliacaoCreditoView avaliacaoView;
  private PoliticaCreditoView politicaView;

  public static void iniciar(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage primaryStage) {
    DaoFactory factory = DaoFactory.getDaoFactoryDeArquivoConfig();
    if (factory == null) {
      FxUtil.mostrarErro("Erro de Configuração",
              "Não foi possível inicializar a DaoFactory a partir de conf/configuracao.txt.");
      return;
    }

    this.politicaDao = factory.getPoliticaCreditoDao();
    this.clienteDao = factory.getClienteDao();
    this.avaliacaoDao = factory.getAvaliacaoCreditoDao();
    this.vendaDao = factory.getVendaPrazoDao();

    this.clienteView = new ClienteView(clienteDao, avaliacaoDao, vendaDao);
    this.vendaView = new VendaPrazoView(vendaDao, clienteDao, avaliacaoDao);
    this.painelSadView = new PainelSadView(clienteDao, avaliacaoDao, vendaDao);
    this.avaliacaoView = new AvaliacaoCreditoView(avaliacaoDao, clienteDao, politicaDao, vendaDao);
    this.politicaView = new PoliticaCreditoView(politicaDao, avaliacaoDao);
    this.balcaoView = new BalcaoFiadoView(clienteDao, politicaDao, avaliacaoDao, vendaDao, () -> {
      clienteView.abrirNovoCliente();
      balcaoView.recarregar();
    });

    this.rootLayout = FxUtil.carregarFxml(JavaFxApp.class, "MainLayout.fxml", this);
    this.navButtons = Arrays.asList(btnBalcao, btnCaderneta, btnClientes, btnResumo, btnAnalises, btnRegras);

    Scene scene = new Scene(rootLayout, 1260, 760);
    URL cssUrl = getClass().getResource("/view/styles.css");
    if (cssUrl != null && !scene.getStylesheets().contains(cssUrl.toExternalForm())) {
      scene.getStylesheets().add(cssUrl.toExternalForm());
    }

    primaryStage.setTitle("Caderneta Segura — Apoio à Decisão de Fiado no Mercadinho");
    primaryStage.setMinWidth(1060);
    primaryStage.setMinHeight(660);
    primaryStage.setScene(scene);

    abrirBalcao();
    primaryStage.show();
  }

  @FXML
  private void abrirBalcao() {
    selecionarTela(btnBalcao, balcaoView.getView(), balcaoView::recarregar);
  }

  @FXML
  private void abrirCaderneta() {
    selecionarTela(btnCaderneta, vendaView.getView(), vendaView::recarregar);
  }

  @FXML
  private void abrirClientes() {
    selecionarTela(btnClientes, clienteView.getView(), clienteView::recarregar);
  }

  @FXML
  private void abrirResumo() {
    selecionarTela(btnResumo, painelSadView.getView(), painelSadView::recarregar);
  }

  @FXML
  private void abrirAnalises() {
    selecionarTela(btnAnalises, avaliacaoView.getView(), avaliacaoView::recarregar);
  }

  @FXML
  private void abrirRegras() {
    selecionarTela(btnRegras, politicaView.getView(), politicaView::recarregar);
  }

  private void selecionarTela(Button ativo, Node conteudo, Runnable aoAbrir) {
    for (Button b : navButtons) {
      b.getStyleClass().remove("nav-button-active");
    }
    if (!ativo.getStyleClass().contains("nav-button-active")) {
      ativo.getStyleClass().add("nav-button-active");
    }
    aoAbrir.run();
    rootLayout.setCenter(conteudo);
  }
}
