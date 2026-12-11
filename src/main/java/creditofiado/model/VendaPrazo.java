package creditofiado.model;

import creditofiado.util.UtilConstantes;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class VendaPrazo implements Entidade {

  public static final String STATUS_ABERTA = "ABERTA";
  public static final String STATUS_PAGA = "PAGA";
  public static final String STATUS_ATRASADA = "ATRASADA";

  private int id;
  private Cliente cliente;
  private AvaliacaoCredito avaliacao;
  private Date dataCompra;
  private Date dataVencimento;
  private Date dataQuitacao;
  private double valor;
  private String status;
  private int diasAtraso;
  private String observacao;

  public VendaPrazo() {
    this(-1);
  }

  public VendaPrazo(int id) {
    this.id = id;
    this.cliente = null;
    this.avaliacao = null;
    this.dataCompra = new Date();
    this.dataVencimento = new Date();
    this.dataQuitacao = null;
    this.valor = 0.0;
    this.status = STATUS_ABERTA;
    this.diasAtraso = 0;
    this.observacao = "";
  }

  public VendaPrazo(Cliente cliente, AvaliacaoCredito avaliacao, Date dataCompra,
          Date dataVencimento, Date dataQuitacao, double valor, String status,
          int diasAtraso, String observacao) {
    this(-1, cliente, avaliacao, dataCompra, dataVencimento, dataQuitacao, valor,
            status, diasAtraso, observacao);
  }

  public VendaPrazo(int id, Cliente cliente, AvaliacaoCredito avaliacao, Date dataCompra,
          Date dataVencimento, Date dataQuitacao, double valor, String status,
          int diasAtraso, String observacao) {
    this.id = id;
    this.cliente = cliente;
    this.avaliacao = avaliacao;
    this.dataCompra = dataCompra;
    this.dataVencimento = dataVencimento;
    this.dataQuitacao = dataQuitacao;
    this.valor = valor;
    this.status = status;
    this.diasAtraso = diasAtraso;
    this.observacao = observacao;
  }

  @Override
  public int getId() {
    return id;
  }

  @Override
  public void setId(int id) {
    this.id = id;
  }

  public Cliente getCliente() {
    return cliente;
  }

  public void setCliente(Cliente cliente) {
    this.cliente = cliente;
  }

  public AvaliacaoCredito getAvaliacao() {
    return avaliacao;
  }

  public void setAvaliacao(AvaliacaoCredito avaliacao) {
    this.avaliacao = avaliacao;
  }

  public Date getDataCompra() {
    return dataCompra;
  }

  public void setDataCompra(Date dataCompra) {
    this.dataCompra = dataCompra;
  }

  public Date getDataVencimento() {
    return dataVencimento;
  }

  public void setDataVencimento(Date dataVencimento) {
    this.dataVencimento = dataVencimento;
  }

  public Date getDataQuitacao() {
    return dataQuitacao;
  }

  public void setDataQuitacao(Date dataQuitacao) {
    this.dataQuitacao = dataQuitacao;
  }

  public double getValor() {
    return valor;
  }

  public void setValor(double valor) {
    this.valor = valor;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public int getDiasAtraso() {
    return diasAtraso;
  }

  public void setDiasAtraso(int diasAtraso) {
    this.diasAtraso = diasAtraso;
  }

  public String getObservacao() {
    return observacao;
  }

  public void setObservacao(String observacao) {
    this.observacao = observacao;
  }

  public int calcularDiasAtraso(Date dataReferencia) {
    if (this.dataVencimento == null) {
      return 0;
    }
    Date dataBase = (this.dataQuitacao != null) ? this.dataQuitacao : dataReferencia;
    if (dataBase == null) {
      return 0;
    }
    long diffMillis = dataBase.getTime() - this.dataVencimento.getTime();
    if (diffMillis <= 0) {
      return 0;
    }
    return (int) TimeUnit.MILLISECONDS.toDays(diffMillis);
  }

  public void atualizarStatusEAtraso(Date dataReferencia) {
    this.diasAtraso = calcularDiasAtraso(dataReferencia);
    if (this.dataQuitacao != null) {
      this.status = STATUS_PAGA;
    } else if (this.diasAtraso > 0) {
      this.status = STATUS_ATRASADA;
    } else {
      this.status = STATUS_ABERTA;
    }
  }

  @Override
  public String toString() {
    SimpleDateFormat df = new SimpleDateFormat(UtilConstantes.FORMATO_DATA_EXIBICAO);
    String nomeCliente = (cliente != null) ? cliente.getNome() + " (ID " + cliente.getId() + ")" : "N/A";
    String avalId = (avaliacao != null) ? "ID " + avaliacao.getId() : "N/A";
    String compraTxt = (dataCompra != null) ? df.format(dataCompra) : "-";
    String vencTxt = (dataVencimento != null) ? df.format(dataVencimento) : "-";
    String quitTxt = (dataQuitacao != null) ? df.format(dataQuitacao) : "Em aberto";
    return String.format(Locale.forLanguageTag("pt-BR"),
            "ID: %d | Cliente: %s | Aval.: %s | Compra: %s | Venc.: %s | Quitação: %s | "
            + "Valor: R$ %.2f | Status: %s | Atraso: %d dia(s) | Obs.: %s",
            id, nomeCliente, avalId, compraTxt, vencTxt, quitTxt, valor, status, diasAtraso, observacao);
  }
}
