package creditofiado;

import creditofiado.view.ConsoleMenuApp;
import creditofiado.view.fx.JavaFxApp;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class SistemaCreditoFiado {

  public static void main(String[] args) {
    boolean modoConsole = false;
    if (args != null) {
      for (String arg : args) {
        if ("--console".equalsIgnoreCase(arg)) {
          modoConsole = true;
          break;
        }
      }
    }

    if (modoConsole) {
      try {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8.name()));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8.name()));
      } catch (UnsupportedEncodingException ex) {

      }
      try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8.name())) {
        ConsoleMenuApp app = new ConsoleMenuApp(scanner);
        app.iniciar();
      }
    } else {
      JavaFxApp.iniciar(args);
    }
  }
}
