package creditofiado.view.fx;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.VendaPrazo;
import creditofiado.util.UtilConstantes;
import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;
import java.util.Optional;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

public final class FxUtil {

  public static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

  private FxUtil() {
  }

  public static <T> T carregarFxml(Class<?> referencia, String nomeFxml, Object controller) {
    try {
      URL url = referencia.getResource("/view/" + nomeFxml);
      if (url == null) {
        throw new IllegalStateException("Arquivo FXML não encontrado: " + nomeFxml);
      }
      FXMLLoader loader = new FXMLLoader(url);
      loader.setControllerFactory(type -> controller);
      return loader.load();
    } catch (IOException ex) {
      throw new RuntimeException("Falha ao carregar interface FXML: " + nomeFxml, ex);
    }
  }

  public static String formatarMoeda(double valor) {
    return String.format(PT_BR, "R$ %.2f", valor);
  }

  public static String formatarData(Date data) {
    if (data == null) {
      return "—";
    }
    return new SimpleDateFormat(UtilConstantes.FORMATO_DATA_EXIBICAO).format(data);
  }

  public static LocalDate toLocalDate(Date data) {
    if (data == null) {
      return null;
    }
    return Instant.ofEpochMilli(data.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
  }

  public static Date toDate(LocalDate localDate) {
    if (localDate == null) {
      return null;
    }
    return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
  }

  public static double parseDouble(String texto) throws NumberFormatException {
    return Double.parseDouble(texto.trim().replace(',', '.'));
  }

  public static int parseInt(String texto) throws NumberFormatException {
    return Integer.parseInt(texto.trim());
  }

  public static void mostrarInfo(String titulo, String mensagem) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(titulo);
    alert.setHeaderText(null);
    alert.setContentText(mensagem);
    alert.showAndWait();
  }

  public static void mostrarAviso(String titulo, String mensagem) {
    Alert alert = new Alert(Alert.AlertType.WARNING);
    alert.setTitle(titulo);
    alert.setHeaderText(null);
    alert.setContentText(mensagem);
    alert.showAndWait();
  }

  public static void mostrarErro(String titulo, String mensagem) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle(titulo);
    alert.setHeaderText(null);
    alert.setContentText(mensagem);
    alert.showAndWait();
  }

  public static boolean confirmar(String titulo, String mensagem) {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle(titulo);
    alert.setHeaderText(null);
    alert.setContentText(mensagem);
    Optional<ButtonType> result = alert.showAndWait();
    return result.isPresent() && result.get() == ButtonType.OK;
  }

  public static <T> Callback<TableColumn<T, String>, TableCell<T, String>> criarCelulaSemaforo() {
    return col -> new TableCell<T, String>() {
      @Override
      protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null || item.isEmpty()) {
          setGraphic(null);
          setText(null);
        } else {
          Label badge = new Label(item);
          if (AvaliacaoCredito.SEMAFORO_VERDE.equalsIgnoreCase(item)) {
            badge.getStyleClass().add("badge-verde");
          } else if (AvaliacaoCredito.SEMAFORO_AMARELO.equalsIgnoreCase(item)) {
            badge.getStyleClass().add("badge-amarelo");
          } else if (AvaliacaoCredito.SEMAFORO_VERMELHO.equalsIgnoreCase(item)) {
            badge.getStyleClass().add("badge-vermelho");
          } else {
            badge.getStyleClass().add("badge-neutro");
          }
          setAlignment(Pos.CENTER);
          setGraphic(badge);
          setText(null);
        }
      }
    };
  }

  public static <T> Callback<TableColumn<T, String>, TableCell<T, String>> criarCelulaStatusVenda() {
    return col -> new TableCell<T, String>() {
      @Override
      protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
          setGraphic(null);
          setText(null);
        } else {
          Label badge = new Label(item);
          if (VendaPrazo.STATUS_PAGA.equalsIgnoreCase(item)) {
            badge.getStyleClass().add("badge-verde");
          } else if (VendaPrazo.STATUS_ABERTA.equalsIgnoreCase(item)) {
            badge.getStyleClass().add("badge-amarelo");
          } else if (VendaPrazo.STATUS_ATRASADA.equalsIgnoreCase(item)) {
            badge.getStyleClass().add("badge-vermelho");
          } else {
            badge.getStyleClass().add("badge-neutro");
          }
          setAlignment(Pos.CENTER);
          setGraphic(badge);
          setText(null);
        }
      }
    };
  }

  public static <T> Callback<TableColumn<T, Boolean>, TableCell<T, Boolean>> criarCelulaRestricao() {
    return col -> new TableCell<T, Boolean>() {
      @Override
      protected void updateItem(Boolean item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
          setGraphic(null);
          setText(null);
        } else {
          Label badge = new Label(item ? "COM RESTRIÇÃO" : "Sem restrição");
          badge.getStyleClass().add(item ? "badge-vermelho" : "badge-verde");
          setAlignment(Pos.CENTER);
          setGraphic(badge);
          setText(null);
        }
      }
    };
  }
}
