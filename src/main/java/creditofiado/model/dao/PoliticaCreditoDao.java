package creditofiado.model.dao;

import creditofiado.model.Entidade;
import creditofiado.model.PoliticaCredito;
import java.util.ArrayList;

public interface PoliticaCreditoDao {

  public ArrayList<PoliticaCredito> getLista();

  public PoliticaCredito buscar(Entidade politica);

  public boolean inserir(PoliticaCredito politica);

  public boolean alterar(PoliticaCredito politica);

  public boolean excluir(Entidade politica);
}
