package creditofiado.model.dao;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.Entidade;
import java.util.ArrayList;

public interface AvaliacaoCreditoDao {

  public ArrayList<AvaliacaoCredito> getLista();

  public AvaliacaoCredito buscar(Entidade avaliacao);

  public boolean inserir(AvaliacaoCredito avaliacao);

  public boolean alterar(AvaliacaoCredito avaliacao);

  public boolean excluir(Entidade avaliacao);
}
