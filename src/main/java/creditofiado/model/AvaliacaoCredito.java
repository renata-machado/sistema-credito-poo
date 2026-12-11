package creditofiado.model;

import creditofiado.util.UtilConstantes;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AvaliacaoCredito implements Entidade {

  public static final String SEMAFORO_VERDE = "VERDE";
  public static final String SEMAFORO_AMARELO = "AMARELO";
  public static final String SEMAFORO_VERMELHO = "VERMELHO";

  public static final String DECISAO_APROVADO = "APROVADO";
  public static final String DECISAO_APROVADO_EXCECAO = "APROVADO_EXCECAO";
  public static final String DECISAO_NEGADO = "NEGADO";

  private int id;
  private Cliente cliente;
  private PoliticaCredito politica;
  private Date dataAvaliacao;
  private double notaPontualidade;
  private double notaComprometimento;
  private double notaRelacionamento;
  private double notaCadastroExterno;
  private int escoreFinal;
  private String semaforo;
  private double limiteSugerido;
  private String decisaoLojista;
  private String justificativa;

  public AvaliacaoCredito() {
    this(-1);
  }

  public AvaliacaoCredito(int id) {
    this.id = id;
    this.cliente = null;
    this.politica = null;
    this.dataAvaliacao = new Date();
    this.notaPontualidade = 0.0;
    this.notaComprometimento = 0.0;
    this.notaRelacionamento = 0.0;
    this.notaCadastroExterno = 0.0;
    this.escoreFinal = 0;
    this.semaforo = SEMAFORO_VERMELHO;
    this.limiteSugerido = 0.0;
    this.decisaoLojista = DECISAO_NEGADO;
    this.justificativa = "";
  }

  public AvaliacaoCredito(Cliente cliente, PoliticaCredito politica, Date dataAvaliacao,
          double notaPontualidade, double notaComprometimento, double notaRelacionamento,
          double notaCadastroExterno, int escoreFinal, String semaforo, double limiteSugerido,
          String decisaoLojista, String justificativa) {
    this(-1, cliente, politica, dataAvaliacao, notaPontualidade, notaComprometimento,
            notaRelacionamento, notaCadastroExterno, escoreFinal, semaforo, limiteSugerido,
            decisaoLojista, justificativa);
  }

  public AvaliacaoCredito(int id, Cliente cliente, PoliticaCredito politica, Date dataAvaliacao,
          double notaPontualidade, double notaComprometimento, double notaRelacionamento,
          double notaCadastroExterno, int escoreFinal, String semaforo, double limiteSugerido,
          String decisaoLojista, String justificativa) {
    this.id = id;
    this.cliente = cliente;
    this.politica = politica;
    this.dataAvaliacao = dataAvaliacao;
    this.notaPontualidade = notaPontualidade;
    this.notaComprometimento = notaComprometimento;
    this.notaRelacionamento = notaRelacionamento;
    this.notaCadastroExterno = notaCadastroExterno;
    this.escoreFinal = escoreFinal;
    this.semaforo = semaforo;
    this.limiteSugerido = limiteSugerido;
    this.decisaoLojista = decisaoLojista;
    this.justificativa = justificativa;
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

  public PoliticaCredito getPolitica() {
    return politica;
  }

  public void setPolitica(PoliticaCredito politica) {
    this.politica = politica;
  }

  public Date getDataAvaliacao() {
    return dataAvaliacao;
  }

  public void setDataAvaliacao(Date dataAvaliacao) {
    this.dataAvaliacao = dataAvaliacao;
  }

  public double getNotaPontualidade() {
    return notaPontualidade;
  }

  public void setNotaPontualidade(double notaPontualidade) {
    this.notaPontualidade = notaPontualidade;
  }

  public double getNotaComprometimento() {
    return notaComprometimento;
  }

  public void setNotaComprometimento(double notaComprometimento) {
    this.notaComprometimento = notaComprometimento;
  }

  public double getNotaRelacionamento() {
    return notaRelacionamento;
  }

  public void setNotaRelacionamento(double notaRelacionamento) {
    this.notaRelacionamento = notaRelacionamento;
  }

  public double getNotaCadastroExterno() {
    return notaCadastroExterno;
  }

  public void setNotaCadastroExterno(double notaCadastroExterno) {
    this.notaCadastroExterno = notaCadastroExterno;
  }

  public int getEscoreFinal() {
    return escoreFinal;
  }

  public void setEscoreFinal(int escoreFinal) {
    this.escoreFinal = escoreFinal;
  }

  public String getSemaforo() {
    return semaforo;
  }

  public void setSemaforo(String semaforo) {
    this.semaforo = semaforo;
  }

  public double getLimiteSugerido() {
    return limiteSugerido;
  }

  public void setLimiteSugerido(double limiteSugerido) {
    this.limiteSugerido = limiteSugerido;
  }

  public String getDecisaoLojista() {
    return decisaoLojista;
  }

  public void setDecisaoLojista(String decisaoLojista) {
    this.decisaoLojista = decisaoLojista;
  }

  public String getJustificativa() {
    return justificativa;
  }

  public void setJustificativa(String justificativa) {
    this.justificativa = justificativa;
  }

  public void calcularEscoreELimite(boolean possuiBloqueioAtraso) {
    if (this.politica == null || this.cliente == null) {
      return;
    }

    double pontuacao = (notaPontualidade * politica.getPesoPontualidade()
            + notaComprometimento * politica.getPesoComprometimento()
            + notaRelacionamento * politica.getPesoRelacionamento()
            + notaCadastroExterno * politica.getPesoCadastroExterno()) * 100.0;

    int escoreCalculado = (int) Math.round(pontuacao);
    if (escoreCalculado < 0) {
      escoreCalculado = 0;
    } else if (escoreCalculado > 1000) {
      escoreCalculado = 1000;
    }
    this.escoreFinal = escoreCalculado;

    if (possuiBloqueioAtraso) {
      this.semaforo = SEMAFORO_VERMELHO;
      this.limiteSugerido = 0.0;
    } else if (this.escoreFinal >= politica.getCorteVerde()) {
      this.semaforo = SEMAFORO_VERDE;
      this.limiteSugerido = Math.min(
              cliente.getRendaDeclarada() * politica.getPercentualLimiteVerde(),
              politica.getTetoMaximoAbsoluto());
    } else if (this.escoreFinal >= politica.getCorteAmarelo()) {
      this.semaforo = SEMAFORO_AMARELO;
      this.limiteSugerido = Math.min(
              cliente.getRendaDeclarada() * politica.getPercentualLimiteAmarelo(),
              politica.getTetoMaximoAbsoluto());
    } else {
      this.semaforo = SEMAFORO_VERMELHO;
      this.limiteSugerido = 0.0;
    }
  }

  public String getRecomendacaoTexto() {
    if (SEMAFORO_VERDE.equals(semaforo)) {
      return "Aprovar (Verde)";
    } else if (SEMAFORO_AMARELO.equals(semaforo)) {
      return "Revisar (Amarelo)";
    } else {
      return "Negar Fiado (Vermelho) - Somente à vista";
    }
  }

  @Override
  public String toString() {
    SimpleDateFormat df = new SimpleDateFormat(UtilConstantes.FORMATO_DATA_EXIBICAO);
    String nomeCliente = (cliente != null) ? cliente.getNome() + " (ID " + cliente.getId() + ")" : "N/A";
    String nomePolitica = (politica != null) ? politica.getNome() + " (ID " + politica.getId() + ")" : "N/A";
    String dataTxt = (dataAvaliacao != null) ? df.format(dataAvaliacao) : "-";
    return String.format(Locale.forLanguageTag("pt-BR"),
            "ID: %d | Data: %s | Cliente: %s | Política: %s | "
            + "Notas [P:%.1f C:%.1f R:%.1f E:%.1f] | Escore: %d pts | "
            + "Semáforo: %s | Limite: R$ %.2f | Decisão: %s | Just.: %s",
            id, dataTxt, nomeCliente, nomePolitica,
            notaPontualidade, notaComprometimento, notaRelacionamento, notaCadastroExterno,
            escoreFinal, semaforo, limiteSugerido, decisaoLojista, justificativa);
  }
}
