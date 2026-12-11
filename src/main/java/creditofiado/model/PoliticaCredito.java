package creditofiado.model;

import java.util.Locale;

public class PoliticaCredito implements Entidade {

  private int id;
  private String nome;
  private double pesoPontualidade;
  private double pesoComprometimento;
  private double pesoRelacionamento;
  private double pesoCadastroExterno;
  private int corteVerde;
  private int corteAmarelo;
  private double percentualLimiteVerde;
  private double percentualLimiteAmarelo;
  private int diasBloqueioAtraso;
  private double tetoMaximoAbsoluto;

  public PoliticaCredito() {
    this(-1);
  }

  public PoliticaCredito(int id) {
    this.id = id;
    this.nome = "";
    this.pesoPontualidade = 0.40;
    this.pesoComprometimento = 0.25;
    this.pesoRelacionamento = 0.20;
    this.pesoCadastroExterno = 0.15;
    this.corteVerde = 700;
    this.corteAmarelo = 450;
    this.percentualLimiteVerde = 0.20;
    this.percentualLimiteAmarelo = 0.10;
    this.diasBloqueioAtraso = 15;
    this.tetoMaximoAbsoluto = 1000.0;
  }

  public PoliticaCredito(String nome, double pesoPontualidade, double pesoComprometimento,
          double pesoRelacionamento, double pesoCadastroExterno, int corteVerde, int corteAmarelo,
          double percentualLimiteVerde, double percentualLimiteAmarelo, int diasBloqueioAtraso,
          double tetoMaximoAbsoluto) {
    this(-1, nome, pesoPontualidade, pesoComprometimento, pesoRelacionamento, pesoCadastroExterno,
            corteVerde, corteAmarelo, percentualLimiteVerde, percentualLimiteAmarelo,
            diasBloqueioAtraso, tetoMaximoAbsoluto);
  }

  public PoliticaCredito(int id, String nome, double pesoPontualidade, double pesoComprometimento,
          double pesoRelacionamento, double pesoCadastroExterno, int corteVerde, int corteAmarelo,
          double percentualLimiteVerde, double percentualLimiteAmarelo, int diasBloqueioAtraso,
          double tetoMaximoAbsoluto) {
    this.id = id;
    this.nome = nome;
    this.pesoPontualidade = pesoPontualidade;
    this.pesoComprometimento = pesoComprometimento;
    this.pesoRelacionamento = pesoRelacionamento;
    this.pesoCadastroExterno = pesoCadastroExterno;
    this.corteVerde = corteVerde;
    this.corteAmarelo = corteAmarelo;
    this.percentualLimiteVerde = percentualLimiteVerde;
    this.percentualLimiteAmarelo = percentualLimiteAmarelo;
    this.diasBloqueioAtraso = diasBloqueioAtraso;
    this.tetoMaximoAbsoluto = tetoMaximoAbsoluto;
  }

  @Override
  public int getId() {
    return id;
  }

  @Override
  public void setId(int id) {
    this.id = id;
  }

  public String getNome() {
    return nome;
  }

  public void setNome(String nome) {
    this.nome = nome;
  }

  public double getPesoPontualidade() {
    return pesoPontualidade;
  }

  public void setPesoPontualidade(double pesoPontualidade) {
    this.pesoPontualidade = pesoPontualidade;
  }

  public double getPesoComprometimento() {
    return pesoComprometimento;
  }

  public void setPesoComprometimento(double pesoComprometimento) {
    this.pesoComprometimento = pesoComprometimento;
  }

  public double getPesoRelacionamento() {
    return pesoRelacionamento;
  }

  public void setPesoRelacionamento(double pesoRelacionamento) {
    this.pesoRelacionamento = pesoRelacionamento;
  }

  public double getPesoCadastroExterno() {
    return pesoCadastroExterno;
  }

  public void setPesoCadastroExterno(double pesoCadastroExterno) {
    this.pesoCadastroExterno = pesoCadastroExterno;
  }

  public int getCorteVerde() {
    return corteVerde;
  }

  public void setCorteVerde(int corteVerde) {
    this.corteVerde = corteVerde;
  }

  public int getCorteAmarelo() {
    return corteAmarelo;
  }

  public void setCorteAmarelo(int corteAmarelo) {
    this.corteAmarelo = corteAmarelo;
  }

  public double getPercentualLimiteVerde() {
    return percentualLimiteVerde;
  }

  public void setPercentualLimiteVerde(double percentualLimiteVerde) {
    this.percentualLimiteVerde = percentualLimiteVerde;
  }

  public double getPercentualLimiteAmarelo() {
    return percentualLimiteAmarelo;
  }

  public void setPercentualLimiteAmarelo(double percentualLimiteAmarelo) {
    this.percentualLimiteAmarelo = percentualLimiteAmarelo;
  }

  public int getDiasBloqueioAtraso() {
    return diasBloqueioAtraso;
  }

  public void setDiasBloqueioAtraso(int diasBloqueioAtraso) {
    this.diasBloqueioAtraso = diasBloqueioAtraso;
  }

  public double getTetoMaximoAbsoluto() {
    return tetoMaximoAbsoluto;
  }

  public void setTetoMaximoAbsoluto(double tetoMaximoAbsoluto) {
    this.tetoMaximoAbsoluto = tetoMaximoAbsoluto;
  }

  public double getSomaPesos() {
    return pesoPontualidade + pesoComprometimento + pesoRelacionamento + pesoCadastroExterno;
  }

  public boolean isSomaPesosValida() {
    return Math.abs(getSomaPesos() - 1.0) <= 0.001;
  }

  @Override
  public String toString() {
    return String.format(Locale.forLanguageTag("pt-BR"),
            "ID: %d | %s | Pesos [Pont: %.2f, Comp: %.2f, Rel: %.2f, Ext: %.2f] | "
            + "Cortes [Verde >= %d (%.0f%%), Amarelo >= %d (%.0f%%)] | "
            + "Bloqueio > %d dias | Teto: R$ %.2f",
            id, nome, pesoPontualidade, pesoComprometimento, pesoRelacionamento, pesoCadastroExterno,
            corteVerde, percentualLimiteVerde * 100, corteAmarelo, percentualLimiteAmarelo * 100,
            diasBloqueioAtraso, tetoMaximoAbsoluto);
  }
}
