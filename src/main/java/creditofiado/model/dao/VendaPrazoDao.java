package creditofiado.model.dao;

import creditofiado.model.Entidade;
import creditofiado.model.VendaPrazo;
import java.util.ArrayList;

public interface VendaPrazoDao {

  public ArrayList<VendaPrazo> getLista();

  public VendaPrazo buscar(Entidade venda);

  public boolean inserir(VendaPrazo venda);

  public boolean alterar(VendaPrazo venda);

  public boolean excluir(Entidade venda);
}
