package creditofiado.model.dao;

import creditofiado.model.Cliente;
import creditofiado.model.Entidade;
import java.util.ArrayList;

public interface ClienteDao {

  public ArrayList<Cliente> getLista();

  public Cliente buscar(Entidade cliente);

  public boolean inserir(Cliente cliente);

  public boolean alterar(Cliente cliente);

  public boolean excluir(Entidade cliente);
}
