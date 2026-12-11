package creditofiado.view;

import creditofiado.util.UtilConstantes;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class ConsoleHelper {

  private final Scanner scanner;

  public ConsoleHelper(Scanner scanner) {
    this.scanner = scanner;
  }

  public void exibirTitulo(String titulo) {
    System.out.println();
    System.out.println("================================================================================");
    System.out.println("  " + titulo);
    System.out.println("================================================================================");
  }

  public void exibirLinha() {
    System.out.println("--------------------------------------------------------------------------------");
  }

  public String lerStringObrigatoria(String prompt) {
    while (true) {
      System.out.print(prompt);
      if (!scanner.hasNextLine()) {
        return "";
      }
      String valor = scanner.nextLine().trim();
      if (!valor.isEmpty()) {
        return valor;
      }
      System.out.println("  [!] Campo obrigatório. Por favor, informe um valor.");
    }
  }

  public String lerStringOpcional(String prompt, String valorAtual) {
    System.out.print(prompt + " [" + valorAtual + "]: ");
    if (!scanner.hasNextLine()) {
      return valorAtual;
    }
    String valor = scanner.nextLine().trim();
    return valor.isEmpty() ? valorAtual : valor;
  }

  public int lerInteiro(String prompt) {
    while (true) {
      System.out.print(prompt);
      if (!scanner.hasNextLine()) {
        return 0;
      }
      String entrada = scanner.nextLine().trim();
      try {
        return Integer.parseInt(entrada);
      } catch (NumberFormatException ex) {
        System.out.println("  [!] Número inteiro inválido. Tente novamente.");
      }
    }
  }

  public int lerInteiroOpcional(String prompt, int valorAtual) {
    while (true) {
      System.out.print(prompt + " [" + valorAtual + "]: ");
      if (!scanner.hasNextLine()) {
        return valorAtual;
      }
      String entrada = scanner.nextLine().trim();
      if (entrada.isEmpty()) {
        return valorAtual;
      }
      try {
        return Integer.parseInt(entrada);
      } catch (NumberFormatException ex) {
        System.out.println("  [!] Número inteiro inválido. Tente novamente.");
      }
    }
  }

  public double lerDouble(String prompt, double min, double max) {
    while (true) {
      System.out.print(prompt);
      if (!scanner.hasNextLine()) {
        return min;
      }
      String entrada = scanner.nextLine().trim().replace(',', '.');
      try {
        double valor = Double.parseDouble(entrada);
        if (valor < min || valor > max) {
          System.out.printf("  [!] Informe um valor entre %.2f e %.2f.%n", min, max);
        } else {
          return valor;
        }
      } catch (NumberFormatException ex) {
        System.out.println("  [!] Número decimal inválido. Tente novamente.");
      }
    }
  }

  public double lerDoubleOpcional(String prompt, double valorAtual, double min, double max) {
    while (true) {
      System.out.print(prompt + " [" + valorAtual + "]: ");
      if (!scanner.hasNextLine()) {
        return valorAtual;
      }
      String entrada = scanner.nextLine().trim().replace(',', '.');
      if (entrada.isEmpty()) {
        return valorAtual;
      }
      try {
        double valor = Double.parseDouble(entrada);
        if (valor < min || valor > max) {
          System.out.printf("  [!] Informe um valor entre %.2f e %.2f.%n", min, max);
        } else {
          return valor;
        }
      } catch (NumberFormatException ex) {
        System.out.println("  [!] Número decimal inválido. Tente novamente.");
      }
    }
  }

  public boolean lerBooleano(String prompt) {
    while (true) {
      System.out.print(prompt + " (S/N): ");
      if (!scanner.hasNextLine()) {
        return false;
      }
      String entrada = scanner.nextLine().trim().toUpperCase();
      if ("S".equals(entrada) || "SIM".equals(entrada)) {
        return true;
      }
      if ("N".equals(entrada) || "NAO".equals(entrada) || "NÃO".equals(entrada)) {
        return false;
      }
      System.out.println("  [!] Responda S (Sim) ou N (Não).");
    }
  }

  public boolean lerBooleanoOpcional(String prompt, boolean valorAtual) {
    while (true) {
      System.out.print(prompt + " (S/N) [" + (valorAtual ? "S" : "N") + "]: ");
      if (!scanner.hasNextLine()) {
        return valorAtual;
      }
      String entrada = scanner.nextLine().trim().toUpperCase();
      if (entrada.isEmpty()) {
        return valorAtual;
      }
      if ("S".equals(entrada) || "SIM".equals(entrada)) {
        return true;
      }
      if ("N".equals(entrada) || "NAO".equals(entrada) || "NÃO".equals(entrada)) {
        return false;
      }
      System.out.println("  [!] Responda S (Sim) ou N (Não).");
    }
  }

  public Date lerData(String prompt, boolean permitirVazio) {
    SimpleDateFormat df = new SimpleDateFormat(UtilConstantes.FORMATO_DATA_EXIBICAO);
    df.setLenient(false);
    while (true) {
      System.out.print(prompt + (permitirVazio ? " (dd/MM/yyyy ou Enter para vazio): " : " (dd/MM/yyyy): "));
      if (!scanner.hasNextLine()) {
        return permitirVazio ? null : new Date();
      }
      String entrada = scanner.nextLine().trim();
      if (entrada.isEmpty() && permitirVazio) {
        return null;
      }
      try {
        return df.parse(entrada);
      } catch (ParseException ex) {
        System.out.println("  [!] Data inválida. Use o formato dd/MM/yyyy (ex.: 04/12/2026).");
      }
    }
  }

  public Date lerDataOpcional(String prompt, Date valorAtual, boolean permitirLimpar) {
    SimpleDateFormat df = new SimpleDateFormat(UtilConstantes.FORMATO_DATA_EXIBICAO);
    df.setLenient(false);
    String atualTxt = (valorAtual != null) ? df.format(valorAtual) : "vazio";
    while (true) {
      String sufixo = permitirLimpar
              ? " (dd/MM/yyyy, Enter mantém [" + atualTxt + "], '-' limpa): "
              : " (dd/MM/yyyy, Enter mantém [" + atualTxt + "]): ";
      System.out.print(prompt + sufixo);
      if (!scanner.hasNextLine()) {
        return valorAtual;
      }
      String entrada = scanner.nextLine().trim();
      if (entrada.isEmpty()) {
        return valorAtual;
      }
      if (permitirLimpar && "-".equals(entrada)) {
        return null;
      }
      try {
        return df.parse(entrada);
      } catch (ParseException ex) {
        System.out.println("  [!] Data inválida. Use o formato dd/MM/yyyy.");
      }
    }
  }
}
