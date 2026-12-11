# SistemaCreditoFiado — Caderneta Segura (SAD de Crédito / Fiado)

Trabalho desenvolvido para a disciplina de POO (Programação Orientada a Objetos) — Bacharelado em Sistemas de Informação, IFES Campus Cachoeiro de Itapemirim.

## Sobre o Projeto

**Sistema de Apoio à Decisão (SAD)** voltado para pequenos lojistas e comércios de bairro na decisão de conceder ou negar vendas a prazo (**fiado**) e definir limites seguros de compra.

O sistema utiliza **Escoragem de Crédito (*Credit Scoring*)** de 0 a 1000 pontos combinada a regras de negócio configuráveis (semáforo de risco `VERDE` / `AMARELO` / `VERMELHO`, teto máximo absoluto por cliente e trava automática de bloqueio por atraso).

## Funcionalidades

- **Balcão (Posso Vender Fiado?):** fluxo guiado em 3 passos com cálculo automático de escore, semáforo visual, motivos da recomendação e registro direto na caderneta.
- **Caderneta (Contas a Receber):** listagem priorizando contas atrasadas, busca por ID, registro de vendas, alerta de limite excedido e baixa rápida de pagamento.
- **Cadastro de Clientes:** CRUD completo com dados cadastrais, renda declarada, vínculo ocupacional, tempo de residência/relacionamento e indicação de restrição externa (SPC/Serasa).
- **Resumo da Loja (Painel Gerencial SAD):** indicadores de total vendido no fiado, saldo a receber, taxa de inadimplência (> 30 dias), índice de aderência às recomendações do sistema e situação consolidada por cliente.
- **Histórico de Análises:** consulta, criação e edição de avaliações de crédito com simulador interativo de *Credit Scoring*.
- **Regras da Loja (Políticas de Crédito):** configuração dos pesos dos critérios, faixas de corte, percentuais de limite, dias para trava automática por atraso e teto máximo por CPF.

## Tecnologias e Arquitetura

- **Java 17** e **Maven**
- **JavaFX 21 + FXML** (telas editáveis no **Gluon Scene Builder 21**)
- **Padrão DAO + DaoFactory (Baixo Acoplamento):** a camada de interface (`view.fx` e `view.ConsoleMenuApp`) depende apenas da fábrica abstrata `DaoFactory` e das interfaces `model.dao.*Dao`.
- **Persistência em Arquivos de Texto (`.txt`):** implementada em `model.dao.txtfile.*`, salvando os registros em `txt_data/` conforme definido em `conf/configuracao.txt`.

### Modelo Entidade-Relacionamento (DER)

O diagrama visual e a documentação da arquitetura estão disponíveis em:
- [docs/DER-SistemaCreditoFiado.svg](docs/DER-SistemaCreditoFiado.svg)
- [docs/DER-e-Arquitetura.md](docs/DER-e-Arquitetura.md)

**Entidades:** `PoliticaCredito`, `Cliente`, `AvaliacaoCredito` e `VendaPrazo`.

## Estrutura do Projeto

```text
SistemaCreditoFiado/
├── conf/
│   └── configuracao.txt             # Seleção da implementação de DAO (2 = arquivos texto)
├── docs/
│   ├── DER-SistemaCreditoFiado.svg  # Diagrama Entidade-Relacionamento
│   └── DER-e-Arquitetura.md         # Documentação do DER e arquitetura
├── src/
│   └── main/
│       ├── java/creditofiado/
│       │   ├── model/               # Entidades e camada DAO (interfaces + TxtFile*Dao)
│       │   ├── util/                # Motor de crédito SAD e utilitários de arquivo
│       │   └── view/                # Interface JavaFX (controllers) e modo console
│       └── resources/view/
│           ├── *.fxml               # Telas JavaFX (editáveis no Scene Builder)
│           └── styles.css           # Folha de estilos da interface
├── txt_data/                        # Dados persistidos em arquivos de texto
└── pom.xml                          # Configuração Maven e dependências JavaFX
```

## Como Executar

### Pelo NetBeans IDE
1. Acesse **File → Open Project...** e selecione a pasta `SistemaCreditoFiado`.
2. Verifique se `conf/configuracao.txt` contém o código `2`.
3. Clique em **Run Project (`F6`)** para iniciar a interface gráfica JavaFX.

### Via Linha de Comando (Maven)
```bash
mvn clean javafx:run
```

Para executar a versão alternativa em modo console:
```bash
mvn clean compile exec:java -Dexec.args="--console"
```

### Editando as Telas no Scene Builder
1. No NetBeans, configure o Scene Builder em **Tools → Options → Java → JavaFX → Scene Builder Home**.
2. Em **Other Sources → `src/main/resources` → `view`**, dê duplo clique em qualquer arquivo `.fxml` para editá-lo visualmente.
