# Sistema Almoxarifado (Java + Swing + MySQL)

Controle de retirada e devolução de ferramentas do almoxarifado de uma obra.
O gestor registra **quem pegou**, **qual ferramenta** e **em que data**, registra a
**devolução** e consulta **o que está disponível** e **quem está usando** cada ferramenta.

## Como rodar

1. Deixe o **MySQL** rodando (MySQL Server 8 ou mais novo).
2. Abra o arquivo `db.properties` e coloque em `db.senha` a senha do usuário `root` do seu MySQL.
3. Rode o sistema:
   - **VS Code / IntelliJ:** abra a pasta do projeto e execute a classe `com.almoxarifado.Main`.
   - **Terminal:** `mvn compile exec:java`

Não precisa criar o banco: na primeira execução o sistema cria o banco `almoxarifado`
e as tabelas sozinho.
Para ter dados de exemplo, rode o script `banco.sql` no MySQL Workbench.

> O arquivo `db.properties` precisa estar na pasta de onde o programa é executado
> (a raiz do projeto, que é o padrão no VS Code, no IntelliJ e no Maven).

## Telas

| Aba | O que faz |
|---|---|
| **Retirada / Devolução** | Registrar retirada (inclusão), registrar devolução, alterar e excluir empréstimos |
| **Ferramentas** | Incluir, alterar, excluir e listar ferramentas (com total, em uso e disponível) |
| **Funcionários** | Incluir, alterar, excluir e listar funcionários |
| **Consulta** | Ferramentas disponíveis (com filtro por nome) e quem está usando cada ferramenta |

Para alterar, excluir ou devolver: clique na linha da tabela, ajuste os campos e use o botão.

## Organização (packages)

```
com.almoxarifado
├── Main.java                  → inicia o sistema
├── model/                     → objetos do sistema
│   ├── Pessoa.java            (classe ABSTRATA)
│   ├── Funcionario.java       (herda de Pessoa)
│   ├── Ferramenta.java
│   └── Emprestimo.java
├── dao/                       → acesso ao banco de dados
│   ├── CrudDAO.java           (INTERFACE: inserir, alterar, excluir, buscar, listar)
│   ├── Conexao.java
│   ├── FerramentaDAO.java
│   ├── FuncionarioDAO.java
│   └── EmprestimoDAO.java
├── service/                   → regras de negócio (validações)
│   ├── FerramentaService.java
│   ├── FuncionarioService.java
│   └── EmprestimoService.java
├── exception/                 → exceções próprias do sistema
│   ├── DAOException.java
│   ├── RegraNegocioException.java
│   └── FerramentaIndisponivelException.java
├── util/                      → utilitários
│   ├── Datas.java
│   └── Mensagens.java
└── view/                      → telas Swing
    ├── TelaPrincipal.java
    ├── PainelCrud.java        (classe ABSTRATA base das telas de cadastro)
    ├── PainelFerramentas.java
    ├── PainelFuncionarios.java
    ├── PainelEmprestimos.java
    └── PainelConsulta.java
```

## Onde está cada requisito

| Requisito | Onde |
|---|---|
| **final** | Constantes `static final` (SQL em todos os DAOs, `Funcionario.FUNCOES`, `Datas.FORMATO`); classes `final` `Conexao`, `Datas` e `Mensagens`; atributos `final` (services nas telas e DAOs nos services); variáveis locais `final String sql` nos DAOs; métodos `final` `executar` e `adicionarBotao` em `PainelCrud` |
| **static** | `Conexao.getConnection()` e `Conexao.criarTabelas()`; `Datas.converter/formatar/hoje`; `Mensagens.info/aviso/erro/confirmar`; `PainelCrud.adicionarCampo/novoFormulario`; todas as constantes |
| **Collections** | `List`/`ArrayList` em todos os DAOs e services; `Map`/`TreeMap` em `EmprestimoService.emUsoPorFuncionario()` (agrupa as ferramentas em uso por funcionário, em ordem alfabética) e na `PainelConsulta`; `Map.Entry`; `computeIfAbsent` |
| **Tratamento de exceções** | Exceções próprias no package `exception` (verificadas, com herança `FerramentaIndisponivelException` → `RegraNegocioException`); `try/catch` com `try-with-resources` nos DAOs; transação com `commit`/`rollback` no `FuncionarioDAO`; tratamento centralizado nas telas em `PainelCrud.executar()` (aviso para regra de negócio, erro para banco); `DateTimeParseException` convertida em mensagem amigável em `Datas.converter()` |
| **Interface** | `CrudDAO<T>` (implementada pelos 3 DAOs) e `PainelCrud.Acao` (interface funcional usada com lambda nos botões) |
| **Classe abstrata** | `Pessoa` (método abstrato `getPapel()`, herdada por `Funcionario`) e `PainelCrud<T>` (base das telas de cadastro; métodos abstratos implementados por cada tela) |
| **Swing** | package `view`: `JFrame`, `JTabbedPane`, `JTable`, `JComboBox`, `JFormattedTextField` com máscara de data, `JSpinner`, `JOptionPane`, `JSplitPane` |
| **Banco: inclusão / exclusão / alteração / consulta** | `inserir`, `excluir`, `alterar`, `buscarPorId`, `listarTodos` em cada DAO, mais `registrarDevolucao`, `listarEmAberto` e `buscarPorNome` |

## Regras de negócio

- Não é possível retirar uma ferramenta sem unidades disponíveis (`FerramentaIndisponivelException`).
- A data de devolução não pode ser antes da retirada nem no futuro.
- Não é possível devolver duas vezes o mesmo empréstimo.
- Uma ferramenta ou um funcionário que tem empréstimos registrados não pode ser excluído.
- A quantidade total de uma ferramenta não pode ficar menor do que a quantidade em uso.
- A matrícula do funcionário não se repete.
