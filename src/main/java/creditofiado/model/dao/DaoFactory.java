package creditofiado.model.dao;

import creditofiado.model.dao.txtfile.TxtFileDaoFactory;
import creditofiado.util.UtilConstantes;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public abstract class DaoFactory {

  public static final int CODIGO_SQLITE = 1;
  public static final int CODIGO_ARQUIVO_TEXTO = 2;
  public static final int CODIGO_POSTGRESQL = 3;

  public static DaoFactory getDaoFactory(int tipo) {
    switch (tipo) {
      case CODIGO_ARQUIVO_TEXTO:
        return new TxtFileDaoFactory();
      case CODIGO_SQLITE:
      case CODIGO_POSTGRESQL:
      default:
        return null;
    }
  }

  public static DaoFactory getDaoFactoryDeArquivoConfig() {
    try (Scanner scanner = new Scanner(
            new FileInputStream(UtilConstantes.CAMINHO_ARQUIVO_CONFIGURACAO),
            StandardCharsets.UTF_8)) {
      if (scanner.hasNextLine()) {
        scanner.nextLine();
      }
      if (scanner.hasNextInt()) {
        int opcao = scanner.nextInt();
        return getDaoFactory(opcao);
      }
      System.err.println("Erro: formato inválido no arquivo de configuração: "
              + UtilConstantes.CAMINHO_ARQUIVO_CONFIGURACAO);
    } catch (FileNotFoundException ex) {
      System.err.println("Erro: arquivo de configuração não encontrado: "
              + UtilConstantes.CAMINHO_ARQUIVO_CONFIGURACAO);
    }
    return null;
  }

  public static DaoFactory getDefaultDaoFactory() {
    return getDaoFactoryDeArquivoConfig();
  }

  public abstract PoliticaCreditoDao getPoliticaCreditoDao();

  public abstract ClienteDao getClienteDao();

  public abstract AvaliacaoCreditoDao getAvaliacaoCreditoDao();

  public abstract VendaPrazoDao getVendaPrazoDao();
}
