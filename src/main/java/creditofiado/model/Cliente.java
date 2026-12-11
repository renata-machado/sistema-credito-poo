package creditofiado.model;

import java.util.Locale;

public class Cliente implements Entidade {

  private int id;
  private String nome;
  private String cpf;
  private String telefone;
  private String endereco;
  private int tempoResidenciaMeses;
  private int tempoRelacionamentoMeses;
  private double rendaDeclarada;
  private String vinculoOcupacional;
  private boolean restricaoExterna;

  public Cliente() {
    this(-1);
  }

  public Cliente(int id) {
    this.id = id;
    this.nome = "";
    this.cpf = "";
    this.telefone = "";
    this.endereco = "";
    this.tempoResidenciaMeses = 0;
    this.tempoRelacionamentoMeses = 0;
    this.rendaDeclarada = 0.0;
    this.vinculoOcupacional = "";
    this.restricaoExterna = false;
  }

  public Cliente(String nome, String cpf, String telefone, String endereco,
          int tempoResidenciaMeses, int tempoRelacionamentoMeses, double rendaDeclarada,
          String vinculoOcupacional, boolean restricaoExterna) {
    this(-1, nome, cpf, telefone, endereco, tempoResidenciaMeses, tempoRelacionamentoMeses,
            rendaDeclarada, vinculoOcupacional, restricaoExterna);
  }

  public Cliente(int id, String nome, String cpf, String telefone, String endereco,
          int tempoResidenciaMeses, int tempoRelacionamentoMeses, double rendaDeclarada,
          String vinculoOcupacional, boolean restricaoExterna) {
    this.id = id;
    this.nome = nome;
    this.cpf = cpf;
    this.telefone = telefone;
    this.endereco = endereco;
    this.tempoResidenciaMeses = tempoResidenciaMeses;
    this.tempoRelacionamentoMeses = tempoRelacionamentoMeses;
    this.rendaDeclarada = rendaDeclarada;
    this.vinculoOcupacional = vinculoOcupacional;
    this.restricaoExterna = restricaoExterna;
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

  public String getCpf() {
    return cpf;
  }

  public void setCpf(String cpf) {
    this.cpf = cpf;
  }

  public String getTelefone() {
    return telefone;
  }

  public void setTelefone(String telefone) {
    this.telefone = telefone;
  }

  public String getEndereco() {
    return endereco;
  }

  public void setEndereco(String endereco) {
    this.endereco = endereco;
  }

  public int getTempoResidenciaMeses() {
    return tempoResidenciaMeses;
  }

  public void setTempoResidenciaMeses(int tempoResidenciaMeses) {
    this.tempoResidenciaMeses = tempoResidenciaMeses;
  }

  public int getTempoRelacionamentoMeses() {
    return tempoRelacionamentoMeses;
  }

  public void setTempoRelacionamentoMeses(int tempoRelacionamentoMeses) {
    this.tempoRelacionamentoMeses = tempoRelacionamentoMeses;
  }

  public double getRendaDeclarada() {
    return rendaDeclarada;
  }

  public void setRendaDeclarada(double rendaDeclarada) {
    this.rendaDeclarada = rendaDeclarada;
  }

  public String getVinculoOcupacional() {
    return vinculoOcupacional;
  }

  public void setVinculoOcupacional(String vinculoOcupacional) {
    this.vinculoOcupacional = vinculoOcupacional;
  }

  public boolean isRestricaoExterna() {
    return restricaoExterna;
  }

  public void setRestricaoExterna(boolean restricaoExterna) {
    this.restricaoExterna = restricaoExterna;
  }

  @Override
  public String toString() {
    return String.format(Locale.forLanguageTag("pt-BR"),
            "ID: %d | %s | CPF: %s | Tel: %s | Renda: R$ %.2f (%s) | "
            + "Resid.: %d m | Loja: %d m | SPC/Serasa: %s",
            id, nome, cpf, telefone, rendaDeclarada, vinculoOcupacional,
            tempoResidenciaMeses, tempoRelacionamentoMeses,
            restricaoExterna ? "COM RESTRIÇÃO" : "Sem restrição");
  }
}
