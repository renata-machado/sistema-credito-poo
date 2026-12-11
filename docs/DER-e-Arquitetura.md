# Modelo Entidade-Relacionamento (DER) e Arquitetura POO

## 1. Diagrama Entidade-Relacionamento (DER)

```mermaid
erDiagram
    POLITICA_CREDITO ||--o{ AVALIACAO_CREDITO : "parametriza (1:N)"
    CLIENTE ||--o{ AVALIACAO_CREDITO : "passa por (1:N)"
    CLIENTE ||--o{ VENDA_PRAZO : "realiza (1:N)"
    AVALIACAO_CREDITO ||--o{ VENDA_PRAZO : "fundamenta (1:N)"

    POLITICA_CREDITO {
        int id PK
        string nome
        double peso_pontualidade
        double peso_comprometimento
        double peso_relacionamento
        double peso_cadastro_externo
        int corte_verde
        int corte_amarelo
        double percentual_limite_verde
        double percentual_limite_amarelo
        int dias_bloqueio_atraso
        double teto_maximo_absoluto
    }

    CLIENTE {
        int id PK
        string nome
        string cpf
        string telefone
        string endereco
        int tempo_residencia_meses
        int tempo_relacionamento_meses
        double renda_declarada
        string vinculo_ocupacional
        boolean restricao_externa
    }

    AVALIACAO_CREDITO {
        int id PK
        int cliente_id FK
        int politica_id FK
        date data_avaliacao
        double nota_pontualidade
        double nota_comprometimento
        double nota_relacionamento
        double nota_cadastro_externo
        int escore_final
        string semaforo
        double limite_sugerido
        string decisao_lojista
        string justificativa
    }

    VENDA_PRAZO {
        int id PK
        int cliente_id FK
        int avaliacao_id FK
        date data_compra
        date data_vencimento
        date data_quitacao
        double valor
        string status
        int dias_atraso
        string observacao
    }
```

## 2. Regras de Negócio do SAD Implementadas

### 2.1 Fórmula de Credit Scoring (0 a 1000 pontos)
$$S = \left( N_{\text{pont}} \cdot W_{\text{pont}} + N_{\text{comp}} \cdot W_{\text{comp}} + N_{\text{rel}} \cdot W_{\text{rel}} + N_{\text{ext}} \cdot W_{\text{ext}} \right) \times 100$$

Com os pesos padrão da **Política Padrão Comércio de Bairro**:
- Histórico Interno de Pontualidade: **0,40**
- Comprometimento de Renda: **0,25**
- Tempo de Relacionamento com a Loja: **0,20**
- Situação Cadastral Externa (SPC/Serasa): **0,15**

### 2.2 Semáforo de Decisão e Cálculo de Limite
- **Trava de Bloqueio Automático:** se o cliente tiver venda em aberto com atraso superior a `diasBloqueioAtraso` (padrão: 15 dias), o semáforo é forçado para **VERMELHO** e o limite sugerido é **R$ 0,00**.
- **VERDE (`S >= 700`):** limite sugerido = $\min(\text{renda} \times 20\%,\; \text{tetoMaximoAbsoluto})$.
- **AMARELO (`450 <= S < 700`):** limite sugerido = $\min(\text{renda} \times 10\%,\; \text{tetoMaximoAbsoluto})$ com revisão do gerente.
- **VERMELHO (`S < 450`):** venda à vista recomendada (limite = R$ 0,00).

### 2.3 Perfis Pré-cadastrados em `txt_data/`
Os dados iniciais reproduzem os três perfis da Tabela 2 do estudo do SAD:
1. **Maria Silva (Perfil A):** notas 9,5 / 8,0 / 9,0 / 10,0 → **910 pts (VERDE)** → Limite **R$ 500,00** (renda R$ 2.500).
2. **João Oliveira (Perfil B):** notas 6,0 / 7,0 / 2,0 / 8,0 → **575 pts (AMARELO)** → Limite **R$ 180,00** (renda R$ 1.800).
3. **Carlos Souza (Perfil C):** notas 2,0 / 3,0 / 6,0 / 2,0 → **305 pts (VERMELHO)** → Limite **R$ 0,00** (além de parcela vencida > 15 dias acionando a trava automática).

## 3. Estrutura de Pacotes e Camada DAO

```text
creditofiado
├── SistemaCreditoFiado.java
├── model
│   ├── Entidade.java                    (interface)
│   ├── PoliticaCredito.java             (implements Entidade)
│   ├── Cliente.java                     (implements Entidade)
│   ├── AvaliacaoCredito.java            (implements Entidade)
│   ├── VendaPrazo.java                  (implements Entidade)
│   └── dao
│       ├── DaoFactory.java              (classe abstrata)
│       ├── PoliticaCreditoDao.java      (interface)
│       ├── ClienteDao.java              (interface)
│       ├── AvaliacaoCreditoDao.java     (interface)
│       ├── VendaPrazoDao.java           (interface)
│       └── txtfile
│           ├── TxtFileDaoFactory.java
│           ├── TxtFilePoliticaCreditoDao.java
│           ├── TxtFileClienteDao.java
│           ├── TxtFileAvaliacaoCreditoDao.java
│           └── TxtFileVendaPrazoDao.java
├── util
│   ├── UtilConstantes.java
│   └── UtilArquivoTxt.java
└── view
    ├── ConsoleHelper.java
    └── ConsoleMenuApp.java
```
