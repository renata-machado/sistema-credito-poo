package creditofiado.model.dao.txtfile;

import creditofiado.model.dao.AvaliacaoCreditoDao;
import creditofiado.model.dao.ClienteDao;
import creditofiado.model.dao.DaoFactory;
import creditofiado.model.dao.PoliticaCreditoDao;
import creditofiado.model.dao.VendaPrazoDao;

public class TxtFileDaoFactory extends DaoFactory {

  private PoliticaCreditoDao politicaCreditoDao;
  private ClienteDao clienteDao;
  private AvaliacaoCreditoDao avaliacaoCreditoDao;
  private VendaPrazoDao vendaPrazoDao;

  @Override
  public PoliticaCreditoDao getPoliticaCreditoDao() {
    if (politicaCreditoDao == null) {
      politicaCreditoDao = new TxtFilePoliticaCreditoDao();
    }
    return politicaCreditoDao;
  }

  @Override
  public ClienteDao getClienteDao() {
    if (clienteDao == null) {
      clienteDao = new TxtFileClienteDao();
    }
    return clienteDao;
  }

  @Override
  public AvaliacaoCreditoDao getAvaliacaoCreditoDao() {
    if (avaliacaoCreditoDao == null) {
      avaliacaoCreditoDao = new TxtFileAvaliacaoCreditoDao();
    }
    return avaliacaoCreditoDao;
  }

  @Override
  public VendaPrazoDao getVendaPrazoDao() {
    if (vendaPrazoDao == null) {
      vendaPrazoDao = new TxtFileVendaPrazoDao();
    }
    return vendaPrazoDao;
  }
}
