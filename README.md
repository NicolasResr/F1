# Exercício — F1 Manager 🏎️

## Orientações gerais

1. Utilize tipos wrapper para atributos, parâmetros e retornos numéricos e booleanos.
2. Respeite os nomes, tipos e ordem dos argumentos definidos no enunciado.
3. Utilize encapsulamento, atributos privados, getters e setters.
4. Disponibilize um construtor vazio para os testes unitários, além dos construtores especificados.
5. Utilize Java, Maven, JUnit 5, JDBC e MySQL.
6. Não utilize Spring, Hibernate, JPA ou camada Service.
7. Mantenha as regras de negócio nas classes de domínio e as operações SQL nos DAOs.
8. Inicialize listas vazias e contadores com zero. Não permita contadores negativos.
9. Os identificadores são gerados pelo banco; objetos ainda não persistidos podem ter id nulo.

## Contextualização

Implemente um sistema de gerenciamento de pilotos, escuderias e resultados de corridas de Fórmula 1. O sistema deve calcular pontuações, bonificações, salários e custos das equipes, além de persistir os dados no MySQL.

O projeto possui seis classes de domínio e um enumerador. As regras esportivas e financeiras são simplificadas e fictícias para fins didáticos.

## Classe abstrata `Piloto`

### Atributos privados

| Atributo | Tipo |
|---|---|
| id | Integer |
| nome | String |
| numero | Integer |
| nacionalidade | String |
| dataNascimento | LocalDate |
| salarioBase | Double |

### Construtor

`Piloto(String nome, Integer numero, String nacionalidade, LocalDate dataNascimento, Double salarioBase)`

Lance `PilotoInvalidoException` se nome ou nacionalidade forem nulos ou vazios, número for nulo ou estiver fora de 1 a 99, nascimento for nulo ou futuro, ou salário for nulo, não finito ou negativo. Aplique as mesmas validações nos setters correspondentes.

### Métodos

- `calcularBonificacao(): Double` — método abstrato.
- `calcularSalarioTotal(): Double` — soma do salário base com a bonificação, utilizando polimorfismo.
- `calcularIdade(): Integer` — idade em anos completos na data atual.
- `buscar(String query): Boolean` — retorna verdadeiro se o nome ou nacionalidade contiver a consulta, ignorando maiúsculas e minúsculas. Consulta nula ou vazia retorna falso.

## Classe `PilotoTitular`

Herda de `Piloto`.

### Atributos privados

- `vitorias: Integer`
- `podios: Integer`
- `pontos: Integer`

### Construtor

`PilotoTitular(String nome, Integer numero, String nacionalidade, LocalDate dataNascimento, Double salarioBase)`

Inicialize os três contadores com zero.

### Métodos

`calcularBonificacao(): Double`

| Desempenho | Bonificação (USD) |
|---|---:|
| Vitória | 100.000 |
| Pódio | 25.000 |
| Ponto | 1.000 |

Bonificação = vitórias × 100000 + pódios × 25000 + pontos × 1000.

As bonificações são cumulativas. Uma vitória também conta como pódio. Exemplo: uma vitória com 25 pontos gera USD 150.000 de bônus.

`registrarResultado(ResultadoCorrida resultado): void`

- Rejeite resultado nulo ou pertencente a outro piloto com `ResultadoInvalidoException`.
- Some os pontos do resultado e incremente os contadores de vitória e pódio quando aplicável.
- Este método deve ser chamado uma única vez por resultado aceito, conforme o fluxo de registro descrito adiante.

## Classe `PilotoReserva`

Herda de `Piloto`.

### Atributo privado

- `corridasDisputadas: Integer`

### Construtor

`PilotoReserva(String nome, Integer numero, String nacionalidade, LocalDate dataNascimento, Double salarioBase)`

Inicialize o contador com zero.

### Métodos

- `calcularBonificacao(): Double` — retorna USD 15.000 por corrida disputada.
- `registrarParticipacao(): void` — incrementa o contador em uma unidade. Abandonos e desclassificações também contam como participação neste exercício.

## Enumerador `StatusResultado`

- `FINALIZADO`
- `ABANDONOU`
- `DESCLASSIFICADO`

## Classe `ResultadoCorrida`

### Atributos privados

| Atributo | Tipo |
|---|---|
| id | Integer |
| piloto | Piloto |
| escuderia | Escuderia |
| posicaoLargada | Integer |
| posicaoChegada | Integer |
| status | StatusResultado |

### Construtor

`ResultadoCorrida(Piloto piloto, Escuderia escuderia, Integer posicaoLargada, Integer posicaoChegada, StatusResultado status)`

Lance `ResultadoInvalidoException` se piloto, escuderia, status ou posição de largada forem nulos; se a posição de largada não for positiva; se um resultado FINALIZADO não tiver posição de chegada positiva; ou se um resultado ABANDONOU ou DESCLASSIFICADO tiver posição de chegada não nula. Valide o estado completo antes de registrar um resultado.

### Métodos

`calcularPontos(): Integer`

| Posição | Pontos |
|---|---:|
| 1 | 25 |
| 2 | 18 |
| 3 | 15 |
| 4 | 12 |
| 5 | 10 |
| 6 | 8 |
| 7 | 6 |
| 8 | 4 |
| 9 | 2 |
| 10 | 1 |
| Demais | 0 |

Resultados que não sejam FINALIZADO recebem zero pontos.

- `calcularPosicoesGanhas(): Integer` — posição de largada menos posição de chegada; retorna zero quando não houver chegada. Valores negativos indicam perda de posições.
- `verificarPodio(): Boolean` — verdadeiro somente para FINALIZADO nas três primeiras posições.
- `verificarVitoria(): Boolean` — verdadeiro somente para FINALIZADO na primeira posição.

## Classe `Escuderia`

### Atributos privados

- `id: Integer`
- `nome: String`
- `pais: String`
- `orcamento: Double`
- `pilotos: List<Piloto>`

### Construtor

`Escuderia(String nome, String pais, Double orcamento)`

Inicialize a lista vazia. Lance `EscuderiaInvalidaException` se nome ou país forem nulos ou vazios, ou se orçamento for nulo, negativo ou não finito.

### Métodos

`adicionarPiloto(Piloto piloto): void`

- Piloto nulo: `PilotoInvalidoException`.
- Número já presente na equipe: `PilotoDuplicadoException`.
- Terceiro titular: `LimitePilotosException`.
- Folha salarial projetada acima do orçamento: `OrcamentoInsuficienteException`.
- Adicione o piloto somente após todas as validações.

`removerPiloto(Integer numero): void`

Remova o piloto pelo número. Se não existir, lance `PilotoNaoEncontradoException`. Não exclua seu histórico de corridas.

`buscarPiloto(Integer numero): Piloto`

Retorne o piloto correspondente ou null caso não exista.

`buscarTitulares(): List<PilotoTitular>` e `buscarReservas(): List<PilotoReserva>`

Retorne listas filtradas pelo tipo concreto. Caso não existam pilotos da categoria, retorne uma lista vazia.

`calcularFolhaSalarial(): Double`

Some o salário total de todos os pilotos utilizando polimorfismo. Uma equipe vazia possui folha igual a zero.

`calcularOrcamentoDisponivel(): Double`

Retorne orçamento menos folha salarial. O resultado pode ficar negativo após novas bonificações; isso impede novas contratações, mas não invalida resultados esportivos.

## Classe `Corrida`

### Atributos privados

- `id: Integer`
- `nome: String`
- `circuito: String`
- `data: LocalDate`
- `quantidadeVoltas: Integer`
- `resultados: List<ResultadoCorrida>`

### Construtor

`Corrida(String nome, String circuito, LocalDate data, Integer quantidadeVoltas)`

Inicialize a lista vazia. Lance `CorridaInvalidaException` se nome ou circuito forem nulos ou vazios, data for nula ou quantidade de voltas for nula ou menor que 1. Corridas futuras podem ser cadastradas.

### Métodos

`adicionarResultado(ResultadoCorrida resultado): void`

- Rejeite resultados nulos ou inválidos com `ResultadoInvalidoException`.
- Rejeite registros de corridas futuras.
- Não permita dois resultados do mesmo piloto (identificado pelo número).
- Não permita posições de largada repetidas nem posições de chegada não nulas repetidas.
- Em novos registros, o piloto deve pertencer à escuderia informada.
- Adicione o resultado somente após todas as validações. Não atualize os contadores aqui: o fluxo de registro é responsável por isso.

`buscarVencedor(): Piloto` — retorna o vencedor ou null.

`buscarPodio(): List<Piloto>` — retorna os pilotos que finalizaram entre as três primeiras posições, em ordem de chegada.

`classificarPilotos(): List<ResultadoCorrida>` — retorna uma nova lista ordenada pela chegada crescente, seguida dos resultados sem chegada, ordenados pela largada crescente. Não altere a lista original.

`calcularTotalPontosDistribuidos(): Integer` — soma os pontos de todos os resultados.

## Exceções personalizadas

Todas devem estender `RuntimeException` e possuir construtor que recebe `String message`.

| Exceção | Finalidade |
|---|---|
| PilotoInvalidoException | Dados inválidos de piloto |
| EscuderiaInvalidaException | Dados inválidos de equipe |
| CorridaInvalidaException | Dados inválidos de corrida |
| ResultadoInvalidoException | Resultado inválido ou duplicado |
| PilotoDuplicadoException | Piloto já presente na equipe |
| LimitePilotosException | Limite de titulares excedido |
| OrcamentoInsuficienteException | Contratação acima do orçamento |
| PilotoNaoEncontradoException | Piloto não localizado |
| PersistenciaException | Falha de acesso ao banco |

## Persistência — JDBC e MySQL

Utilize o banco `f1_manager` já criado, com as tabelas `escuderia`, `piloto`, `corrida` e `resultado_corrida`. Não crie tabelas separadas para as subclasses de Piloto.

### `ConnectionFactory`

`public static Connection getConnection()`

- Utilize `DriverManager` e MySQL Connector/J.
- Leia URL, usuário e senha das variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD`.
- Não versione credenciais.
- Converta falhas SQL em `PersistenciaException`, preservando a causa (adicione um construtor com mensagem e causa nessa exceção).

### DAOs

| Classe | Métodos mínimos |
|---|---|
| PilotoDAO | `cadastrar(Piloto piloto)`, `buscarPorId(Integer id)`, `listar()`, `atualizar(Piloto piloto)`, `excluir(Integer id)`, `vincularEscuderia(Integer idPiloto, Integer idEscuderia)` |
| EscuderiaDAO | `cadastrar(Escuderia escuderia)`, `buscarPorId(Integer id)`, `listar()`, `atualizar(Escuderia escuderia)`, `excluir(Integer id)` |
| CorridaDAO | `cadastrar(Corrida corrida)`, `buscarPorId(Integer id)`, `listar()`, `atualizar(Corrida corrida)`, `excluir(Integer id)` |
| ResultadoCorridaDAO | `cadastrar(ResultadoCorrida resultado, Integer idCorrida)`, `listarPorCorrida(Integer idCorrida)`, `listarPorPiloto(Integer idPiloto)` |

Métodos de cadastro, atualização, exclusão e vínculo retornam void. Métodos de busca retornam a entidade correspondente ou null; métodos de listagem retornam List da entidade correspondente, vazia quando não houver registros. O vínculo aceita idEscuderia nulo para desvincular um piloto.

Requisitos:

- Utilize PreparedStatement, ResultSet e try-with-resources.
- Recupere o ID gerado após cada INSERT e atribua ao objeto.
- Instancie PilotoTitular ou PilotoReserva conforme a coluna `tipo`.
- Mapeie datas para LocalDate e status para StatusResultado.
- Preserve SQL NULL na posição de chegada e na escuderia atual do piloto.
- Reconstrua os contadores dos pilotos a partir dos resultados persistidos, sem criar colunas redundantes.
- Carregue as listas de pilotos da escuderia e resultados da corrida nas consultas completas. Utilize mapeamentos internos simples, sem carregar recursivamente todas as associações.
- Não exclua pilotos ou escuderias referenciados por resultados históricos. A exclusão de corrida remove seus resultados conforme o schema existente.

## Fluxos de integração no Main

### Contratação

Carregue a equipe e o piloto, verifique se o piloto não pertence a outra equipe, execute adicionarPiloto e persista o vínculo. A desvinculação deve atualizar a FK para NULL. Utilize transação e bloqueio adequado se houver operações concorrentes. Se a gravação falhar, descarte ou recarregue o estado em memória.

### Registro de resultado

Carregue a corrida e seus resultados existentes, valide com adicionarResultado e persista o novo resultado. Somente após sucesso da gravação, atualize os contadores em memória uma única vez: registrarResultado para titular ou registrarParticipacao para reserva. Se houver falha, recarregue a corrida. Ao consultar novamente o banco, reconstrua os contadores do zero, sem reaplicar resultados sobre contadores já carregados. A escuderia histórica do resultado não deve mudar quando o piloto for desvinculado.

### Menu mínimo

1. Cadastrar piloto.
2. Cadastrar escuderia.
3. Vincular ou desvincular piloto.
4. Cadastrar corrida.
5. Registrar resultado.
6. Listar classificação de uma corrida.
7. Consultar folha salarial e orçamento disponível.
0. Sair.

## Testes unitários — cenários obrigatórios

| Classe | Cenários |
|---|---|
| Piloto | Dados inválidos, idade, busca sem distinção de maiúsculas |
| PilotoTitular | Sem resultados, vitória cumulativa, pódio, resultado sem pontos |
| PilotoReserva | Zero participações e múltiplas participações |
| ResultadoCorrida | Todas as posições pontuáveis, 11º lugar, abandono, desclassificação, posições ganhas e perdidas |
| Escuderia | Equipe vazia, terceiro titular, número duplicado, orçamento insuficiente, remoção e filtros |
| Corrida | Resultado duplicado, largada e chegada duplicadas, classificação, pódio, corrida sem resultados |

Exemplos de valores esperados: titular com salário base 2.000.000 e uma vitória recebe 2.150.000; reserva com salário base 150.000 e duas participações recebe 180.000; posições 1, 2 e 3 distribuem 58 pontos.

Execute os testes unitários com `mvn test`. Testes de integração devem utilizar um banco separado do banco principal.

## Limites do exercício

Considere uma única janela de apuração: todos os resultados cadastrados. Salário base, orçamento e bônus são comparados nessa mesma janela, sem cálculo mensal ou anual. Não há gestão de temporadas, contratos, sprints ou mudança de categoria do piloto. Os DAOs não contam como classes de domínio. O modelo mantém Double para fins didáticos; aplicações financeiras reais devem preferir BigDecimal.
