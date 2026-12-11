package creditofiado.util;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.Cliente;
import creditofiado.model.PoliticaCredito;
import creditofiado.model.VendaPrazo;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MotorCreditoSad {

  private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

  private MotorCreditoSad() {
  }

  public static class ResultadoAnalise {
    public final double notaPontualidade;
    public final double notaComprometimento;
    public final double notaRelacionamento;
    public final double notaCadastroExterno;
    public final int escoreFinal;
    public final String semaforo;
    public final double limiteSugerido;
    public final double saldoEmAberto;
    public final double limiteDisponivel;
    public final double valorCompra;
    public final int maiorAtrasoAberto;
    public final boolean bloqueadoPorAtraso;
    public final boolean excedeLimite;
    public final String tituloDecisao;
    public final String subtituloDecisao;
    public final List<String> motivos;

    public ResultadoAnalise(double notaPontualidade, double notaComprometimento,
            double notaRelacionamento, double notaCadastroExterno, int escoreFinal,
            String semaforo, double limiteSugerido, double saldoEmAberto,
            double limiteDisponivel, double valorCompra, int maiorAtrasoAberto,
            boolean bloqueadoPorAtraso, boolean excedeLimite, String tituloDecisao,
            String subtituloDecisao, List<String> motivos) {
      this.notaPontualidade = notaPontualidade;
      this.notaComprometimento = notaComprometimento;
      this.notaRelacionamento = notaRelacionamento;
      this.notaCadastroExterno = notaCadastroExterno;
      this.escoreFinal = escoreFinal;
      this.semaforo = semaforo;
      this.limiteSugerido = limiteSugerido;
      this.saldoEmAberto = saldoEmAberto;
      this.limiteDisponivel = limiteDisponivel;
      this.valorCompra = valorCompra;
      this.maiorAtrasoAberto = maiorAtrasoAberto;
      this.bloqueadoPorAtraso = bloqueadoPorAtraso;
      this.excedeLimite = excedeLimite;
      this.tituloDecisao = tituloDecisao;
      this.subtituloDecisao = subtituloDecisao;
      this.motivos = motivos;
    }
  }

  public static ResultadoAnalise analisar(Cliente cliente, PoliticaCredito politica,
          List<VendaPrazo> todasVendas, double valorCompraHoje) {
    Date hoje = new Date();
    double saldoEmAberto = 0.0;
    int totalVendasCliente = 0;
    int pagasEmDia = 0;
    int pagasComAtrasoLeve = 0;
    int pagasComAtrasoGrave = 0;
    int abertasAtrasoLeve = 0;
    int abertasAtrasoGrave = 0;
    int maiorAtrasoAberto = 0;

    for (VendaPrazo v : todasVendas) {
      if (v.getCliente() != null && v.getCliente().getId() == cliente.getId()) {
        totalVendasCliente++;
        int atraso = Math.max(v.getDiasAtraso(), v.calcularDiasAtraso(hoje));
        if (v.getDataQuitacao() != null) {
          if (atraso == 0) {
            pagasEmDia++;
          } else if (atraso <= 15) {
            pagasComAtrasoLeve++;
          } else {
            pagasComAtrasoGrave++;
          }
        } else {
          saldoEmAberto += v.getValor();
          if (atraso > maiorAtrasoAberto) {
            maiorAtrasoAberto = atraso;
          }
          if (atraso > 0 && atraso <= 15) {
            abertasAtrasoLeve++;
          } else if (atraso > 15) {
            abertasAtrasoGrave++;
          }
        }
      }
    }

    double notaPont;
    if (totalVendasCliente == 0) {
      notaPont = 6.0;
    } else {
      notaPont = 9.5;
      if (pagasEmDia == 0 && abertasAtrasoLeve == 0 && abertasAtrasoGrave == 0) {
        notaPont = 7.0;
      }
      notaPont -= pagasComAtrasoLeve * 1.5;
      notaPont -= pagasComAtrasoGrave * 3.0;
      notaPont -= abertasAtrasoLeve * 3.5;
      notaPont -= abertasAtrasoGrave * 6.5;
      notaPont = limitarNota(notaPont);
    }

    double comprometimentoTotal = saldoEmAberto + Math.max(0.0, valorCompraHoje);
    double notaComp;
    double percRenda = (cliente.getRendaDeclarada() > 0)
            ? (comprometimentoTotal / cliente.getRendaDeclarada()) : 1.0;
    if (cliente.getRendaDeclarada() <= 0) {
      notaComp = 1.0;
    } else if (percRenda <= 0.10) {
      notaComp = 9.5;
    } else if (percRenda <= 0.15) {
      notaComp = 8.0;
    } else if (percRenda <= 0.22) {
      notaComp = 6.5;
    } else if (percRenda <= 0.35) {
      notaComp = 4.5;
    } else if (percRenda <= 0.50) {
      notaComp = 2.5;
    } else {
      notaComp = 1.0;
    }

    int mesesLoja = cliente.getTempoRelacionamentoMeses();
    double notaRel;
    if (mesesLoja >= 24) {
      notaRel = 9.0;
    } else if (mesesLoja >= 12) {
      notaRel = 7.5;
    } else if (mesesLoja >= 6) {
      notaRel = 5.5;
    } else if (mesesLoja >= 3) {
      notaRel = 3.5;
    } else {
      notaRel = 2.0;
    }

    double notaExt;
    if (cliente.isRestricaoExterna()) {
      notaExt = 2.0;
    } else {
      String vinc = cliente.getVinculoOcupacional() != null
              ? cliente.getVinculoOcupacional().toLowerCase() : "";
      if (vinc.contains("clt") || vinc.contains("aposent") || vinc.contains("servidor") || vinc.contains("públic")) {
        notaExt = 10.0;
      } else if (vinc.contains("aut") || vinc.contains("empres")) {
        notaExt = 8.0;
      } else {
        notaExt = 7.0;
      }
    }

    boolean bloqueadoPorAtraso = maiorAtrasoAberto > politica.getDiasBloqueioAtraso();

    AvaliacaoCredito av = new AvaliacaoCredito();
    av.setCliente(cliente);
    av.setPolitica(politica);
    av.setNotaPontualidade(notaPont);
    av.setNotaComprometimento(notaComp);
    av.setNotaRelacionamento(notaRel);
    av.setNotaCadastroExterno(notaExt);
    av.calcularEscoreELimite(bloqueadoPorAtraso);

    double limiteSugerido = av.getLimiteSugerido();
    double limiteDisponivel = Math.max(0.0, limiteSugerido - saldoEmAberto);
    boolean excedeLimite = valorCompraHoje > 0 && (saldoEmAberto + valorCompraHoje > limiteSugerido);

    List<String> motivos = new ArrayList<>();
    if (bloqueadoPorAtraso) {
      motivos.add("BLOQUEIO AUTOMÁTICO: tem conta vencida há " + maiorAtrasoAberto
              + " dias (a regra da loja bloqueia acima de " + politica.getDiasBloqueioAtraso() + " dias).");
    } else if (totalVendasCliente == 0) {
      motivos.add("Primeira vez no fiado: ainda não tem histórico de pagamentos na loja.");
    } else if (pagasComAtrasoLeve == 0 && pagasComAtrasoGrave == 0 && abertasAtrasoLeve == 0) {
      motivos.add("Bom histórico interno: sem registro de atrasos na loja (" + pagasEmDia + " conta(s) paga(s) em dia).");
    } else {
      motivos.add("Atenção no histórico: já registrou atraso em compras anteriores.");
    }

    if (cliente.isRestricaoExterna()) {
      motivos.add("Possui restrição ativa no SPC/Serasa.");
    } else {
      motivos.add("Nome limpo (sem restrição no SPC/Serasa) — renda " + cliente.getVinculoOcupacional() + ".");
    }

    if (mesesLoja >= 12) {
      motivos.add("Cliente conhecido da loja (" + mesesLoja + " meses de relacionamento).");
    } else {
      motivos.add("Cliente recente na loja (" + mesesLoja + " meses de relacionamento).");
    }

    if (valorCompraHoje > 0) {
      if (excedeLimite) {
        motivos.add(String.format(PT_BR,
                "Valor da compra (R$ %.2f) + dívida atual (R$ %.2f) ultrapassa o limite seguro de R$ %.2f.",
                valorCompraHoje, saldoEmAberto, limiteSugerido));
      } else {
        motivos.add(String.format(PT_BR,
                "Compra de R$ %.2f cabe no limite livre do cliente (ainda restam R$ %.2f livres após esta compra).",
                valorCompraHoje, Math.max(0.0, limiteDisponivel - valorCompraHoje)));
      }
    }

    String semaforoFinal = av.getSemaforo();
    String tituloDecisao;
    String subtituloDecisao;

    if (AvaliacaoCredito.SEMAFORO_VERMELHO.equals(semaforoFinal)) {
      tituloDecisao = "NÃO RECOMENDADO — VENDER SÓ À VISTA";
      subtituloDecisao = bloqueadoPorAtraso
              ? "Cliente bloqueado por atraso na própria loja. Peça para quitar a conta vencida primeiro."
              : "Risco elevado para fiado. A recomendação do sistema é receber à vista.";
    } else if (excedeLimite) {
      semaforoFinal = AvaliacaoCredito.SEMAFORO_AMARELO;
      tituloDecisao = "ATENÇÃO — VALOR ACIMA DO LIMITE SEGURO";
      subtituloDecisao = String.format(PT_BR,
              "O cliente só tem R$ %.2f de limite livre. Considere pedir uma entrada em dinheiro/Pix ou revisar com o gerente.",
              limiteDisponivel);
    } else if (AvaliacaoCredito.SEMAFORO_AMARELO.equals(semaforoFinal)) {
      tituloDecisao = "ATENÇÃO — APROVAR COM CAUTELA (REVISÃO)";
      subtituloDecisao = String.format(PT_BR,
              "Limite inicial reduzido para R$ %.2f (livre: R$ %.2f). Bom para começar com valor menor.",
              limiteSugerido, limiteDisponivel);
    } else {
      tituloDecisao = "PODE VENDER FIADO COM SEGURANÇA!";
      subtituloDecisao = String.format(PT_BR,
              "Cliente confiável! Limite total de R$ %.2f (disponível agora: R$ %.2f).",
              limiteSugerido, limiteDisponivel);
    }

    return new ResultadoAnalise(
            notaPont, notaComp, notaRel, notaExt, av.getEscoreFinal(),
            semaforoFinal, limiteSugerido, saldoEmAberto, limiteDisponivel,
            valorCompraHoje, maiorAtrasoAberto, bloqueadoPorAtraso, excedeLimite,
            tituloDecisao, subtituloDecisao, motivos);
  }

  private static double limitarNota(double valor) {
    if (valor < 0.0) {
      return 0.0;
    }
    if (valor > 10.0) {
      return 10.0;
    }
    return Math.round(valor * 2.0) / 2.0;
  }
}
