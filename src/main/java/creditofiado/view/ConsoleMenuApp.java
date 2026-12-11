package creditofiado.view;

import creditofiado.model.AvaliacaoCredito;
import creditofiado.model.Cliente;
import creditofiado.model.PoliticaCredito;
import creditofiado.model.VendaPrazo;
import creditofiado.model.dao.AvaliacaoCreditoDao;
import creditofiado.model.dao.ClienteDao;
import creditofiado.model.dao.DaoFactory;
import creditofiado.model.dao.PoliticaCreditoDao;
import creditofiado.model.dao.VendaPrazoDao;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleMenuApp {

  private final ConsoleHelper io;
  private final PoliticaCreditoDao politicaDao;
  private final ClienteDao clienteDao;
  private final AvaliacaoCreditoDao avaliacaoDao;
  private final VendaPrazoDao vendaDao;

  public ConsoleMenuApp(Scanner scanner) {
    this.io = new ConsoleHelper(scanner);
    DaoFactory factory = DaoFactory.getDaoFactoryDeArquivoConfig();
    if (factory == null) {
      throw new IllegalStateException(
              "Não foi possível inicializar a DaoFactory a partir de conf/configuracao.txt.");
    }
    this.politicaDao = factory.getPoliticaCreditoDao();
    this.clienteDao = factory.getClienteDao();
    this.avaliacaoDao = factory.getAvaliacaoCreditoDao();
    this.vendaDao = factory.getVendaPrazoDao();
  }

  public void iniciar() {
    int opcao;
    do {
      io.exibirTitulo("SAD - CONCESSÃO DE CRÉDITO (FIADO) E LIMITE DE COMPRA");
      System.out.println("  1 - Gerenciar Políticas de Crédito (Regras de Negócio)");
      System.out.println("  2 - Gerenciar Clientes");
      System.out.println("  3 - Gerenciar Avaliações de Crédito (Credit Scoring)");
      System.out.println("  4 - Gerenciar Vendas a Prazo (Fiado)");
      System.out.println("  5 - Painel Gerencial do SAD (Indicadores e Situação dos Clientes)");
      System.out.println("  0 - Sair");
      io.exibirLinha();
      opcao = io.lerInteiro("Escolha uma opção: ");

      switch (opcao) {
        case 1:
          menuPoliticaCredito();
          break;
        case 2:
          menuCliente();
          break;
        case 3:
          menuAvaliacaoCredito();
          break;
        case 4:
          menuVendaPrazo();
          break;
        case 5:
          exibirPainelGerencialSad();
          break;
        case 0:
          System.out.println("\nEncerrando o sistema. Todos os dados foram persistidos em txt_data/.");
          break;
        default:
          System.out.println("  [!] Opção inválida.");
      }
    } while (opcao != 0);
  }

  private void menuPoliticaCredito() {
    int opcao;
    do {
      io.exibirTitulo("GERENCIAR POLÍTICAS DE CRÉDITO");
      System.out.println("  1 - Listar todas");
      System.out.println("  2 - Buscar por ID");
      System.out.println("  3 - Inserir nova política");
      System.out.println("  4 - Alterar política existente");
      System.out.println("  5 - Excluir política");
      System.out.println("  0 - Voltar ao menu principal");
      io.exibirLinha();
      opcao = io.lerInteiro("Opção: ");

      switch (opcao) {
        case 1:
          listarPoliticas();
          break;
        case 2:
          buscarPolitica();
          break;
        case 3:
          inserirPolitica();
          break;
        case 4:
          alterarPolitica();
          break;
        case 5:
          excluirPolitica();
          break;
        case 0:
          break;
        default:
          System.out.println("  [!] Opção inválida.");
      }
    } while (opcao != 0);
  }

  private void listarPoliticas() {
    ArrayList<PoliticaCredito> lista = politicaDao.getLista();
    System.out.println("\n--- Políticas de Crédito Cadastradas (" + lista.size() + ") ---");
    if (lista.isEmpty()) {
      System.out.println("  (Nenhum registro encontrado)");
      return;
    }
    for (PoliticaCredito p : lista) {
      System.out.println("  " + p);
    }
  }

  private void buscarPolitica() {
    int id = io.lerInteiro("Informe o ID da política de crédito: ");
    PoliticaCredito encontrada = politicaDao.buscar(new PoliticaCredito(id));
    if (encontrada == null) {
      System.out.println("  [!] Política de crédito com ID " + id + " não encontrada.");
    } else {
      System.out.println("\nRegistro encontrado:");
      System.out.println("  " + encontrada);
    }
  }

  private void inserirPolitica() {
    System.out.println("\n--- Nova Política de Crédito ---");
    String nome = io.lerStringObrigatoria("Nome da política: ");
    double pesoPont = io.lerDouble("Peso Pontualidade (0.00 a 1.00, padrão 0.40): ", 0.0, 1.0);
    double pesoComp = io.lerDouble("Peso Comprometimento de Renda (0.00 a 1.00, padrão 0.25): ", 0.0, 1.0);
    double pesoRel = io.lerDouble("Peso Relacionamento com a Loja (0.00 a 1.00, padrão 0.20): ", 0.0, 1.0);
    double pesoExt = io.lerDouble("Peso Situação Cadastral Externa (0.00 a 1.00, padrão 0.15): ", 0.0, 1.0);
    int corteVerde = io.lerInteiro("Nota de corte Semáforo VERDE (0 a 1000, padrão 700): ");
    int corteAmarelo = io.lerInteiro("Nota de corte Semáforo AMARELO (0 a 1000, padrão 450): ");
    double percVerde = io.lerDouble("Percentual limite sobre renda para VERDE (ex.: 0.20 para 20%): ", 0.0, 1.0);
    double percAmarelo = io.lerDouble("Percentual limite sobre renda para AMARELO (ex.: 0.10 para 10%): ", 0.0, 1.0);
    int diasBloqueio = io.lerInteiro("Dias de atraso para bloqueio automático (padrão 15): ");
    double tetoAbsoluto = io.lerDouble("Teto máximo absoluto por CPF em R$ (ex.: 1000.00): ", 0.0, 1000000.0);

    PoliticaCredito nova = new PoliticaCredito(nome, pesoPont, pesoComp, pesoRel, pesoExt,
            corteVerde, corteAmarelo, percVerde, percAmarelo, diasBloqueio, tetoAbsoluto);
    if (!nova.isSomaPesosValida()) {
      System.out.printf("  [!] Atenção: a soma dos pesos informados é %.2f (o ideal é 1,00).%n",
              nova.getSomaPesos());
    }
    if (politicaDao.inserir(nova)) {
      System.out.println("  [OK] Política de crédito inserida com ID " + nova.getId() + ".");
    } else {
      System.out.println("  [ERRO] Não foi possível salvar a política de crédito.");
    }
  }

  private void alterarPolitica() {
    listarPoliticas();
    int id = io.lerInteiro("\nInforme o ID da política a alterar: ");
    PoliticaCredito atual = politicaDao.buscar(new PoliticaCredito(id));
    if (atual == null) {
      System.out.println("  [!] Política de crédito com ID " + id + " não encontrada.");
      return;
    }
    System.out.println("Pressione Enter para manter o valor atual.");
    atual.setNome(io.lerStringOpcional("Nome", atual.getNome()));
    atual.setPesoPontualidade(io.lerDoubleOpcional("Peso Pontualidade", atual.getPesoPontualidade(), 0.0, 1.0));
    atual.setPesoComprometimento(io.lerDoubleOpcional("Peso Comprometimento", atual.getPesoComprometimento(), 0.0, 1.0));
    atual.setPesoRelacionamento(io.lerDoubleOpcional("Peso Relacionamento", atual.getPesoRelacionamento(), 0.0, 1.0));
    atual.setPesoCadastroExterno(io.lerDoubleOpcional("Peso Cadastro Externo", atual.getPesoCadastroExterno(), 0.0, 1.0));
    atual.setCorteVerde(io.lerInteiroOpcional("Corte VERDE", atual.getCorteVerde()));
    atual.setCorteAmarelo(io.lerInteiroOpcional("Corte AMARELO", atual.getCorteAmarelo()));
    atual.setPercentualLimiteVerde(io.lerDoubleOpcional("Percentual Limite VERDE", atual.getPercentualLimiteVerde(), 0.0, 1.0));
    atual.setPercentualLimiteAmarelo(io.lerDoubleOpcional("Percentual Limite AMARELO", atual.getPercentualLimiteAmarelo(), 0.0, 1.0));
    atual.setDiasBloqueioAtraso(io.lerInteiroOpcional("Dias de bloqueio por atraso", atual.getDiasBloqueioAtraso()));
    atual.setTetoMaximoAbsoluto(io.lerDoubleOpcional("Teto máximo absoluto (R$)", atual.getTetoMaximoAbsoluto(), 0.0, 1000000.0));

    if (politicaDao.alterar(atual)) {
      System.out.println("  [OK] Política de crédito alterada com sucesso.");
    } else {
      System.out.println("  [ERRO] Falha ao alterar política de crédito.");
    }
  }

  private void excluirPolitica() {
    listarPoliticas();
    int id = io.lerInteiro("\nInforme o ID da política a excluir: ");
    for (AvaliacaoCredito av : avaliacaoDao.getLista()) {
      if (av.getPolitica() != null && av.getPolitica().getId() == id) {
        System.out.println("  [!] Não é possível excluir: há avaliações de crédito vinculadas a esta política (ex.: Avaliação ID " + av.getId() + ").");
        return;
      }
    }
    if (politicaDao.excluir(new PoliticaCredito(id))) {
      System.out.println("  [OK] Política de crédito excluída com sucesso.");
    } else {
      System.out.println("  [!] Política de crédito com ID " + id + " não encontrada.");
    }
  }

  private void menuCliente() {
    int opcao;
    do {
      io.exibirTitulo("GERENCIAR CLIENTES");
      System.out.println("  1 - Listar todos");
      System.out.println("  2 - Buscar por ID");
      System.out.println("  3 - Inserir novo cliente");
      System.out.println("  4 - Alterar cliente existente");
      System.out.println("  5 - Excluir cliente");
      System.out.println("  0 - Voltar ao menu principal");
      io.exibirLinha();
      opcao = io.lerInteiro("Opção: ");

      switch (opcao) {
        case 1:
          listarClientes();
          break;
        case 2:
          buscarCliente();
          break;
        case 3:
          inserirCliente();
          break;
        case 4:
          alterarCliente();
          break;
        case 5:
          excluirCliente();
          break;
        case 0:
          break;
        default:
          System.out.println("  [!] Opção inválida.");
      }
    } while (opcao != 0);
  }

  private void listarClientes() {
    ArrayList<Cliente> lista = clienteDao.getLista();
    System.out.println("\n--- Clientes Cadastrados (" + lista.size() + ") ---");
    if (lista.isEmpty()) {
      System.out.println("  (Nenhum registro encontrado)");
      return;
    }
    for (Cliente c : lista) {
      System.out.println("  " + c);
    }
  }

  private void buscarCliente() {
    int id = io.lerInteiro("Informe o ID do cliente: ");
    Cliente encontrado = clienteDao.buscar(new Cliente(id));
    if (encontrado == null) {
      System.out.println("  [!] Cliente com ID " + id + " não encontrado.");
    } else {
      System.out.println("\nRegistro encontrado:");
      System.out.println("  " + encontrado);
      System.out.println("  Endereço: " + encontrado.getEndereco());
    }
  }

  private void inserirCliente() {
    System.out.println("\n--- Novo Cliente ---");
    String nome = io.lerStringObrigatoria("Nome completo: ");
    String cpf = io.lerStringObrigatoria("CPF: ");
    String telefone = io.lerStringObrigatoria("Telefone: ");
    String endereco = io.lerStringObrigatoria("Endereço: ");
    int tempoResidencia = io.lerInteiro("Tempo de residência no bairro (meses): ");
    int tempoRelacionamento = io.lerInteiro("Tempo de relacionamento com a loja (meses): ");
    double renda = io.lerDouble("Renda mensal declarada (R$): ", 0.0, 1000000.0);
    String vinculo = io.lerStringObrigatoria("Vínculo ocupacional (ex.: CLT, Autônomo, Aposentado): ");
    boolean restricao = io.lerBooleano("Possui restrição financeira externa (SPC/Serasa)?");

    Cliente novo = new Cliente(nome, cpf, telefone, endereco, tempoResidencia,
            tempoRelacionamento, renda, vinculo, restricao);
    if (clienteDao.inserir(novo)) {
      System.out.println("  [OK] Cliente inserido com ID " + novo.getId() + ".");
    } else {
      System.out.println("  [ERRO] Não foi possível salvar o cliente.");
    }
  }

  private void alterarCliente() {
    listarClientes();
    int id = io.lerInteiro("\nInforme o ID do cliente a alterar: ");
    Cliente atual = clienteDao.buscar(new Cliente(id));
    if (atual == null) {
      System.out.println("  [!] Cliente com ID " + id + " não encontrado.");
      return;
    }
    System.out.println("Pressione Enter para manter o valor atual.");
    atual.setNome(io.lerStringOpcional("Nome", atual.getNome()));
    atual.setCpf(io.lerStringOpcional("CPF", atual.getCpf()));
    atual.setTelefone(io.lerStringOpcional("Telefone", atual.getTelefone()));
    atual.setEndereco(io.lerStringOpcional("Endereço", atual.getEndereco()));
    atual.setTempoResidenciaMeses(io.lerInteiroOpcional("Tempo de residência (meses)", atual.getTempoResidenciaMeses()));
    atual.setTempoRelacionamentoMeses(io.lerInteiroOpcional("Tempo de relacionamento na loja (meses)", atual.getTempoRelacionamentoMeses()));
    atual.setRendaDeclarada(io.lerDoubleOpcional("Renda declarada (R$)", atual.getRendaDeclarada(), 0.0, 1000000.0));
    atual.setVinculoOcupacional(io.lerStringOpcional("Vínculo ocupacional", atual.getVinculoOcupacional()));
    atual.setRestricaoExterna(io.lerBooleanoOpcional("Restrição externa (SPC/Serasa)", atual.isRestricaoExterna()));

    if (clienteDao.alterar(atual)) {
      System.out.println("  [OK] Cliente alterado com sucesso.");
    } else {
      System.out.println("  [ERRO] Falha ao alterar cliente.");
    }
  }

  private void excluirCliente() {
    listarClientes();
    int id = io.lerInteiro("\nInforme o ID do cliente a excluir: ");
    for (AvaliacaoCredito av : avaliacaoDao.getLista()) {
      if (av.getCliente() != null && av.getCliente().getId() == id) {
        System.out.println("  [!] Não é possível excluir: há avaliações de crédito vinculadas a este cliente (ex.: Avaliação ID " + av.getId() + ").");
        return;
      }
    }
    for (VendaPrazo v : vendaDao.getLista()) {
      if (v.getCliente() != null && v.getCliente().getId() == id) {
        System.out.println("  [!] Não é possível excluir: há vendas a prazo vinculadas a este cliente (ex.: Venda ID " + v.getId() + ").");
        return;
      }
    }
    if (clienteDao.excluir(new Cliente(id))) {
      System.out.println("  [OK] Cliente excluído com sucesso.");
    } else {
      System.out.println("  [!] Cliente com ID " + id + " não encontrado.");
    }
  }

  private void menuAvaliacaoCredito() {
    int opcao;
    do {
      io.exibirTitulo("GERENCIAR AVALIAÇÕES DE CRÉDITO (CREDIT SCORING)");
      System.out.println("  1 - Listar todas");
      System.out.println("  2 - Buscar por ID");
      System.out.println("  3 - Realizar nova avaliação de crédito (com cálculo automático)");
      System.out.println("  4 - Alterar avaliação existente");
      System.out.println("  5 - Excluir avaliação");
      System.out.println("  0 - Voltar ao menu principal");
      io.exibirLinha();
      opcao = io.lerInteiro("Opção: ");

      switch (opcao) {
        case 1:
          listarAvaliacoes();
          break;
        case 2:
          buscarAvaliacao();
          break;
        case 3:
          inserirAvaliacao();
          break;
        case 4:
          alterarAvaliacao();
          break;
        case 5:
          excluirAvaliacao();
          break;
        case 0:
          break;
        default:
          System.out.println("  [!] Opção inválida.");
      }
    } while (opcao != 0);
  }

  private void listarAvaliacoes() {
    ArrayList<AvaliacaoCredito> lista = avaliacaoDao.getLista();
    System.out.println("\n--- Avaliações de Crédito Registradas (" + lista.size() + ") ---");
    if (lista.isEmpty()) {
      System.out.println("  (Nenhum registro encontrado)");
      return;
    }
    for (AvaliacaoCredito a : lista) {
      System.out.println("  " + a);
    }
  }

  private void buscarAvaliacao() {
    int id = io.lerInteiro("Informe o ID da avaliação de crédito: ");
    AvaliacaoCredito encontrada = avaliacaoDao.buscar(new AvaliacaoCredito(id));
    if (encontrada == null) {
      System.out.println("  [!] Avaliação de crédito com ID " + id + " não encontrada.");
    } else {
      System.out.println("\nRegistro encontrado:");
      System.out.println("  " + encontrada);
    }
  }

  private boolean verificarBloqueioPorAtraso(int idCliente, int diasBloqueio) {
    Date hoje = new Date();
    for (VendaPrazo v : vendaDao.getLista()) {
      if (v.getCliente() != null && v.getCliente().getId() == idCliente
              && v.getDataQuitacao() == null) {
        int atraso = Math.max(v.getDiasAtraso(), v.calcularDiasAtraso(hoje));
        if (atraso > diasBloqueio) {
          return true;
        }
      }
    }
    return false;
  }

  private String escolherDecisaoLojista(String semaforo) {
    System.out.println("  Decisão final do lojista:");
    System.out.println("    1 - APROVADO (seguindo recomendação do sistema)");
    System.out.println("    2 - APROVADO_EXCECAO (exceção manual contra recomendação)");
    System.out.println("    3 - NEGADO");
    while (true) {
      int esc = io.lerInteiro("  Escolha (1-3): ");
      if (esc == 1) {
        if (AvaliacaoCredito.SEMAFORO_VERMELHO.equals(semaforo)) {
          System.out.println("  [!] Semáforo VERMELHO recomenda negar; registrando como APROVADO_EXCECAO.");
          return AvaliacaoCredito.DECISAO_APROVADO_EXCECAO;
        }
        return AvaliacaoCredito.DECISAO_APROVADO;
      } else if (esc == 2) {
        return AvaliacaoCredito.DECISAO_APROVADO_EXCECAO;
      } else if (esc == 3) {
        return AvaliacaoCredito.DECISAO_NEGADO;
      }
      System.out.println("  [!] Escolha 1, 2 ou 3.");
    }
  }

  private void exibirDetalhesCalculo(AvaliacaoCredito av, boolean bloqueioAtraso) {
    PoliticaCredito p = av.getPolitica();
    System.out.println("\n  >>> RESULTADO DA ESCORAGEM DE CRÉDITO (CREDIT SCORING) <<<");
    System.out.printf(Locale.forLanguageTag("pt-BR"),
            "  Pontualidade (peso %.2f): nota %.1f -> %.0f pts%n",
            p.getPesoPontualidade(), av.getNotaPontualidade(),
            av.getNotaPontualidade() * p.getPesoPontualidade() * 100.0);
    System.out.printf(Locale.forLanguageTag("pt-BR"),
            "  Comprometimento de Renda (peso %.2f): nota %.1f -> %.0f pts%n",
            p.getPesoComprometimento(), av.getNotaComprometimento(),
            av.getNotaComprometimento() * p.getPesoComprometimento() * 100.0);
    System.out.printf(Locale.forLanguageTag("pt-BR"),
            "  Relacionamento com a Loja (peso %.2f): nota %.1f -> %.0f pts%n",
            p.getPesoRelacionamento(), av.getNotaRelacionamento(),
            av.getNotaRelacionamento() * p.getPesoRelacionamento() * 100.0);
    System.out.printf(Locale.forLanguageTag("pt-BR"),
            "  Situação Cadastral Externa (peso %.2f): nota %.1f -> %.0f pts%n",
            p.getPesoCadastroExterno(), av.getNotaCadastroExterno(),
            av.getNotaCadastroExterno() * p.getPesoCadastroExterno() * 100.0);
    System.out.printf(Locale.forLanguageTag("pt-BR"),
            "  ESCORE FINAL: %d / 1000 pts%n", av.getEscoreFinal());
    if (bloqueioAtraso) {
      System.out.println("  [TRAVA AUTOMÁTICA] Cliente possui venda em aberto vencida há mais de "
              + p.getDiasBloqueioAtraso() + " dias! Semáforo forçado para VERMELHO.");
    }
    System.out.printf(Locale.forLanguageTag("pt-BR"),
            "  SEMÁFORO: %s | RECOMENDAÇÃO: %s | LIMITE SUGERIDO: R$ %.2f%n%n",
            av.getSemaforo(), av.getRecomendacaoTexto(), av.getLimiteSugerido());
  }

  private void inserirAvaliacao() {
    System.out.println("\n--- Nova Avaliação de Crédito ---");
    listarClientes();
    int idCliente = io.lerInteiro("Informe o ID do cliente: ");
    Cliente cliente = clienteDao.buscar(new Cliente(idCliente));
    if (cliente == null) {
      System.out.println("  [!] Cliente não encontrado.");
      return;
    }

    listarPoliticas();
    int idPolitica = io.lerInteiro("Informe o ID da política de crédito: ");
    PoliticaCredito politica = politicaDao.buscar(new PoliticaCredito(idPolitica));
    if (politica == null) {
      System.out.println("  [!] Política de crédito não encontrada.");
      return;
    }

    Date dataAvaliacao = io.lerData("Data da avaliação", true);
    if (dataAvaliacao == null) {
      dataAvaliacao = new Date();
    }
    double notaPont = io.lerDouble("Nota Histórico Interno de Pontualidade (0 a 10): ", 0.0, 10.0);
    double notaComp = io.lerDouble("Nota Comprometimento de Renda (0 a 10): ", 0.0, 10.0);
    double notaRel = io.lerDouble("Nota Tempo de Relacionamento com a Loja (0 a 10): ", 0.0, 10.0);
    double notaExt = io.lerDouble("Nota Situação Cadastral Externa (0 a 10): ", 0.0, 10.0);

    boolean bloqueioAtraso = verificarBloqueioPorAtraso(cliente.getId(), politica.getDiasBloqueioAtraso());

    AvaliacaoCredito nova = new AvaliacaoCredito();
    nova.setCliente(cliente);
    nova.setPolitica(politica);
    nova.setDataAvaliacao(dataAvaliacao);
    nova.setNotaPontualidade(notaPont);
    nova.setNotaComprometimento(notaComp);
    nova.setNotaRelacionamento(notaRel);
    nova.setNotaCadastroExterno(notaExt);
    nova.calcularEscoreELimite(bloqueioAtraso);

    exibirDetalhesCalculo(nova, bloqueioAtraso);

    String decisao = escolherDecisaoLojista(nova.getSemaforo());
    String justificativa = io.lerStringObrigatoria("Justificativa / observação do lojista: ");
    nova.setDecisaoLojista(decisao);
    nova.setJustificativa(justificativa);

    if (avaliacaoDao.inserir(nova)) {
      System.out.println("  [OK] Avaliação de crédito salva com ID " + nova.getId() + ".");
    } else {
      System.out.println("  [ERRO] Falha ao salvar avaliação de crédito.");
    }
  }

  private void alterarAvaliacao() {
    listarAvaliacoes();
    int id = io.lerInteiro("\nInforme o ID da avaliação a alterar: ");
    AvaliacaoCredito atual = avaliacaoDao.buscar(new AvaliacaoCredito(id));
    if (atual == null) {
      System.out.println("  [!] Avaliação de crédito com ID " + id + " não encontrada.");
      return;
    }

    System.out.println("Pressione Enter para manter o valor atual.");
    atual.setDataAvaliacao(io.lerDataOpcional("Data da avaliação", atual.getDataAvaliacao(), false));
    atual.setNotaPontualidade(io.lerDoubleOpcional("Nota Pontualidade (0-10)", atual.getNotaPontualidade(), 0.0, 10.0));
    atual.setNotaComprometimento(io.lerDoubleOpcional("Nota Comprometimento (0-10)", atual.getNotaComprometimento(), 0.0, 10.0));
    atual.setNotaRelacionamento(io.lerDoubleOpcional("Nota Relacionamento (0-10)", atual.getNotaRelacionamento(), 0.0, 10.0));
    atual.setNotaCadastroExterno(io.lerDoubleOpcional("Nota Cadastro Externo (0-10)", atual.getNotaCadastroExterno(), 0.0, 10.0));

    boolean bloqueioAtraso = atual.getCliente() != null && atual.getPolitica() != null
            && verificarBloqueioPorAtraso(atual.getCliente().getId(), atual.getPolitica().getDiasBloqueioAtraso());
    atual.calcularEscoreELimite(bloqueioAtraso);
    exibirDetalhesCalculo(atual, bloqueioAtraso);

    if (io.lerBooleano("Deseja alterar a decisão do lojista (atual: " + atual.getDecisaoLojista() + ")?")) {
      atual.setDecisaoLojista(escolherDecisaoLojista(atual.getSemaforo()));
    }
    atual.setJustificativa(io.lerStringOpcional("Justificativa", atual.getJustificativa()));

    if (avaliacaoDao.alterar(atual)) {
      System.out.println("  [OK] Avaliação de crédito alterada com sucesso.");
    } else {
      System.out.println("  [ERRO] Falha ao alterar avaliação de crédito.");
    }
  }

  private void excluirAvaliacao() {
    listarAvaliacoes();
    int id = io.lerInteiro("\nInforme o ID da avaliação a excluir: ");
    for (VendaPrazo v : vendaDao.getLista()) {
      if (v.getAvaliacao() != null && v.getAvaliacao().getId() == id) {
        System.out.println("  [!] Não é possível excluir: há vendas a prazo vinculadas a esta avaliação (ex.: Venda ID " + v.getId() + ").");
        return;
      }
    }
    if (avaliacaoDao.excluir(new AvaliacaoCredito(id))) {
      System.out.println("  [OK] Avaliação de crédito excluída com sucesso.");
    } else {
      System.out.println("  [!] Avaliação de crédito com ID " + id + " não encontrada.");
    }
  }

  private void menuVendaPrazo() {
    int opcao;
    do {
      io.exibirTitulo("GERENCIAR VENDAS A PRAZO (FIADO)");
      System.out.println("  1 - Listar todas");
      System.out.println("  2 - Buscar por ID");
      System.out.println("  3 - Registrar nova venda a prazo");
      System.out.println("  4 - Alterar venda / Registrar quitação (baixa de pagamento)");
      System.out.println("  5 - Excluir venda");
      System.out.println("  0 - Voltar ao menu principal");
      io.exibirLinha();
      opcao = io.lerInteiro("Opção: ");

      switch (opcao) {
        case 1:
          listarVendas();
          break;
        case 2:
          buscarVenda();
          break;
        case 3:
          inserirVenda();
          break;
        case 4:
          alterarVenda();
          break;
        case 5:
          excluirVenda();
          break;
        case 0:
          break;
        default:
          System.out.println("  [!] Opção inválida.");
      }
    } while (opcao != 0);
  }

  private void listarVendas() {
    ArrayList<VendaPrazo> lista = vendaDao.getLista();
    System.out.println("\n--- Vendas a Prazo Registradas (" + lista.size() + ") ---");
    if (lista.isEmpty()) {
      System.out.println("  (Nenhum registro encontrado)");
      return;
    }
    for (VendaPrazo v : lista) {
      System.out.println("  " + v);
    }
  }

  private void buscarVenda() {
    int id = io.lerInteiro("Informe o ID da venda a prazo: ");
    VendaPrazo encontrada = vendaDao.buscar(new VendaPrazo(id));
    if (encontrada == null) {
      System.out.println("  [!] Venda a prazo com ID " + id + " não encontrada.");
    } else {
      System.out.println("\nRegistro encontrado:");
      System.out.println("  " + encontrada);
    }
  }

  private double calcularSaldoEmAbertoCliente(int idCliente) {
    double total = 0.0;
    for (VendaPrazo v : vendaDao.getLista()) {
      if (v.getCliente() != null && v.getCliente().getId() == idCliente
              && v.getDataQuitacao() == null) {
        total += v.getValor();
      }
    }
    return total;
  }

  private void inserirVenda() {
    System.out.println("\n--- Nova Venda a Prazo (Fiado) ---");
    listarClientes();
    int idCliente = io.lerInteiro("Informe o ID do cliente: ");
    Cliente cliente = clienteDao.buscar(new Cliente(idCliente));
    if (cliente == null) {
      System.out.println("  [!] Cliente não encontrado.");
      return;
    }

    ArrayList<AvaliacaoCredito> todasAvaliacoes = avaliacaoDao.getLista();
    System.out.println("\nAvaliações disponíveis para o cliente " + cliente.getNome() + ":");
    boolean encontrouAvaliacao = false;
    for (AvaliacaoCredito av : todasAvaliacoes) {
      if (av.getCliente() != null && av.getCliente().getId() == cliente.getId()) {
        System.out.println("  " + av);
        encontrouAvaliacao = true;
      }
    }
    if (!encontrouAvaliacao) {
      System.out.println("  [!] Este cliente ainda não possui avaliação de crédito. Realize uma avaliação primeiro.");
      return;
    }

    int idAvaliacao = io.lerInteiro("Informe o ID da avaliação de crédito vinculada: ");
    AvaliacaoCredito avaliacao = avaliacaoDao.buscar(new AvaliacaoCredito(idAvaliacao));
    if (avaliacao == null || avaliacao.getCliente() == null
            || avaliacao.getCliente().getId() != cliente.getId()) {
      System.out.println("  [!] Avaliação inválida ou não pertence a este cliente.");
      return;
    }

    double saldoAberto = calcularSaldoEmAbertoCliente(cliente.getId());
    double valor = io.lerDouble("Valor da compra (R$): ", 0.01, 1000000.0);

    if (saldoAberto + valor > avaliacao.getLimiteSugerido()) {
      System.out.printf(Locale.forLanguageTag("pt-BR"),
              "  [ALERTA SAD] Saldo em aberto (R$ %.2f) + Nova compra (R$ %.2f) = R$ %.2f "
              + "excede o limite sugerido (R$ %.2f).%n",
              saldoAberto, valor, saldoAberto + valor, avaliacao.getLimiteSugerido());
      if (!io.lerBooleano("Deseja prosseguir mesmo assim (exceção do lojista)?")) {
        System.out.println("  Venda cancelada pelo lojista.");
        return;
      }
    }

    Date dataCompra = io.lerData("Data da compra", true);
    if (dataCompra == null) {
      dataCompra = new Date();
    }
    Date dataVencimento = io.lerData("Data de vencimento", false);
    Date dataQuitacao = io.lerData("Data de quitação", true);
    String obs = io.lerStringObrigatoria("Observação da venda: ");

    VendaPrazo nova = new VendaPrazo();
    nova.setCliente(cliente);
    nova.setAvaliacao(avaliacao);
    nova.setDataCompra(dataCompra);
    nova.setDataVencimento(dataVencimento);
    nova.setDataQuitacao(dataQuitacao);
    nova.setValor(valor);
    nova.setObservacao(obs);
    nova.atualizarStatusEAtraso(new Date());

    if (vendaDao.inserir(nova)) {
      System.out.println("  [OK] Venda a prazo registrada com ID " + nova.getId()
              + " | Status: " + nova.getStatus() + ".");
    } else {
      System.out.println("  [ERRO] Falha ao salvar venda a prazo.");
    }
  }

  private void alterarVenda() {
    listarVendas();
    int id = io.lerInteiro("\nInforme o ID da venda a alterar/quitar: ");
    VendaPrazo atual = vendaDao.buscar(new VendaPrazo(id));
    if (atual == null) {
      System.out.println("  [!] Venda a prazo com ID " + id + " não encontrada.");
      return;
    }

    System.out.println("Pressione Enter para manter o valor atual.");
    atual.setDataCompra(io.lerDataOpcional("Data da compra", atual.getDataCompra(), false));
    atual.setDataVencimento(io.lerDataOpcional("Data de vencimento", atual.getDataVencimento(), false));
    atual.setDataQuitacao(io.lerDataOpcional("Data de quitação (para baixa de pagamento)", atual.getDataQuitacao(), true));
    atual.setValor(io.lerDoubleOpcional("Valor (R$)", atual.getValor(), 0.01, 1000000.0));
    atual.setObservacao(io.lerStringOpcional("Observação", atual.getObservacao()));
    atual.atualizarStatusEAtraso(new Date());

    if (vendaDao.alterar(atual)) {
      System.out.println("  [OK] Venda alterada com sucesso | Status atual: "
              + atual.getStatus() + " | Atraso: " + atual.getDiasAtraso() + " dia(s).");
    } else {
      System.out.println("  [ERRO] Falha ao alterar venda a prazo.");
    }
  }

  private void excluirVenda() {
    listarVendas();
    int id = io.lerInteiro("\nInforme o ID da venda a excluir: ");
    if (vendaDao.excluir(new VendaPrazo(id))) {
      System.out.println("  [OK] Venda a prazo excluída com sucesso.");
    } else {
      System.out.println("  [!] Venda a prazo com ID " + id + " não encontrada.");
    }
  }

  private void exibirPainelGerencialSad() {
    io.exibirTitulo("PAINEL GERENCIAL DO SAD - INDICADORES DE EFICÁCIA");

    ArrayList<VendaPrazo> vendas = vendaDao.getLista();
    ArrayList<AvaliacaoCredito> avaliacoes = avaliacaoDao.getLista();
    ArrayList<Cliente> clientes = clienteDao.getLista();

    double totalVendido = 0.0;
    double totalPago = 0.0;
    double totalAberto = 0.0;
    double totalInadimplente30d = 0.0;
    Date hoje = new Date();

    for (VendaPrazo v : vendas) {
      totalVendido += v.getValor();
      if (v.getDataQuitacao() != null) {
        totalPago += v.getValor();
      } else {
        totalAberto += v.getValor();
        int atraso = Math.max(v.getDiasAtraso(), v.calcularDiasAtraso(hoje));
        if (atraso > 30) {
          totalInadimplente30d += v.getValor();
        }
      }
    }

    double taxaInadimplencia = (totalVendido > 0) ? (totalInadimplente30d / totalVendido) * 100.0 : 0.0;

    int totalAvaliacoes = avaliacoes.size();
    int aderentes = 0;
    int excecoes = 0;
    for (AvaliacaoCredito av : avaliacoes) {
      if (AvaliacaoCredito.DECISAO_APROVADO_EXCECAO.equals(av.getDecisaoLojista())) {
        excecoes++;
      } else {
        aderentes++;
      }
    }
    double indiceAderencia = (totalAvaliacoes > 0) ? (aderentes * 100.0 / totalAvaliacoes) : 0.0;

    Locale ptBr = Locale.forLanguageTag("pt-BR");
    System.out.printf(ptBr, "  Total vendido a prazo............: R$ %.2f (%d vendas)%n", totalVendido, vendas.size());
    System.out.printf(ptBr, "  Total quitado....................: R$ %.2f%n", totalPago);
    System.out.printf(ptBr, "  Saldo total em aberto............: R$ %.2f%n", totalAberto);
    System.out.printf(ptBr, "  Valor vencido (> 30 dias)........: R$ %.2f%n", totalInadimplente30d);
    System.out.printf(ptBr, "  Taxa de Inadimplência (> 30d)....: %.2f%% (Meta SAD: <= 7,00%%)%n", taxaInadimplencia);
    System.out.printf(ptBr, "  Índice de Aderência do Decisor...: %.2f%% (%d aderentes / %d exceções manuais)%n",
            indiceAderencia, aderentes, excecoes);

    io.exibirLinha();
    System.out.println("  SITUAÇÃO CONSOLIDADA POR CLIENTE:");
    for (Cliente c : clientes) {
      double saldoCliente = calcularSaldoEmAbertoCliente(c.getId());
      AvaliacaoCredito ultima = null;
      for (AvaliacaoCredito av : avaliacoes) {
        if (av.getCliente() != null && av.getCliente().getId() == c.getId()) {
          ultima = av;
        }
      }
      String resumoAval = (ultima != null)
              ? String.format(ptBr, "Escore: %d (%s) | Limite: R$ %.2f",
                      ultima.getEscoreFinal(), ultima.getSemaforo(), ultima.getLimiteSugerido())
              : "Sem avaliação";
      System.out.printf(ptBr, "  - [%d] %-42s | Em aberto: R$ %7.2f | %s%n",
              c.getId(), c.getNome(), saldoCliente, resumoAval);
    }
  }
}
