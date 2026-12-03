package school.sptech;

import school.sptech.dao.*;
import school.sptech.model.*;
import school.sptech.enums.StatusResultado;

import java.time.LocalDate;
import java.util.*;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final EscuderiaDAO escuderiaDAO =
            new EscuderiaDAO();

    private static final PilotoDAO pilotoDAO =
            new PilotoDAO();

    private static final CorridaDAO corridaDAO =
            new CorridaDAO();

    private static final ResultadoCorridaDAO resultadoDAO =
            new ResultadoCorridaDAO();

    public static void main(String[] args) {

        Integer opcao = -1;

        while (opcao != 0) {

            exibirMenu();

            try {

                opcao = lerInteiro("Selecione uma opção: ");

                switch (opcao) {

                    case 1 -> cadastrarEscuderia();
                    case 2 -> listarEscuderias();
                    case 3 -> consultarEscuderia();

                    case 4 -> cadastrarPiloto();
                    case 5 -> listarPilotos();
                    case 6 -> contratarPiloto();
                    case 7 -> desvincularPiloto();

                    case 8 -> cadastrarCorrida();
                    case 9 -> listarCorridas();
                    case 10 -> registrarResultado();
                    case 11 -> consultarClassificacao();

                    case 12 -> rankingPilotos();
                    case 13 -> relatorioFinanceiro();

                    case 0 -> System.out.println(
                            "Encerrando F1 Manager..."
                    );

                    default -> System.out.println(
                            "Opção inválida!"
                    );
                }

            } catch (Exception e) {

                System.out.println("\nERRO: " + e.getMessage());
            }

            if (opcao != 0) {
                System.out.println("\nPressione ENTER para continuar...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    private static void exibirMenu() {

        System.out.println("""

                ========================================
                              F1 MANAGER
                ========================================

                ESCUDERIAS
                 01 - Cadastrar escuderia
                 02 - Listar escuderias
                 03 - Consultar detalhes da escuderia

                PILOTOS
                 04 - Cadastrar piloto
                 05 - Listar pilotos
                 06 - Contratar piloto
                 07 - Desvincular piloto

                CORRIDAS
                 08 - Cadastrar corrida
                 09 - Listar corridas
                 10 - Registrar resultado
                 11 - Consultar classificação da corrida

                ESTATÍSTICAS
                 12 - Ranking de pilotos
                 13 - Relatório financeiro

                 00 - Sair
                ========================================
                """);
    }

    // ==========================================
    // ESCUDERIAS
    // ==========================================

    private static void cadastrarEscuderia() {

        System.out.println("\n===== CADASTRAR ESCUDERIA =====");

        String nome = lerTexto("Nome: ");
        String pais = lerTexto("País: ");
        Double orcamento = lerDouble("Orçamento: ");

        Escuderia escuderia = new Escuderia(
                nome, pais, orcamento
        );

        escuderiaDAO.cadastrar(escuderia);

        System.out.println("Escuderia cadastrada com sucesso!");
        System.out.println("ID: " + escuderia.getId());
    }

    private static void listarEscuderias() {

        System.out.println("\n===== ESCUDERIAS =====");

        List<Escuderia> escuderias = escuderiaDAO.listar();

        if (escuderias.isEmpty()) {
            System.out.println("Nenhuma escuderia cadastrada.");
            return;
        }

        System.out.printf(
                "%-5s %-25s %-20s %20s%n",
                "ID", "NOME", "PAÍS", "ORÇAMENTO"
        );

        for (Escuderia escuderia : escuderias) {

            System.out.printf(
                    "%-5d %-25s %-20s %20s%n",
                    escuderia.getId(),
                    escuderia.getNome(),
                    escuderia.getPais(),
                    formatarMoeda(escuderia.getOrcamento())
            );
        }
    }

    private static void consultarEscuderia() {

        listarEscuderias();

        Integer id = lerInteiro("\nID da escuderia: ");

        Escuderia escuderia = buscarEscuderia(id);

        System.out.println("\n===== DETALHES DA ESCUDERIA =====");

        System.out.println("Nome: " + escuderia.getNome());
        System.out.println("País: " + escuderia.getPais());

        System.out.println("Orçamento: " +
                formatarMoeda(escuderia.getOrcamento()));

        System.out.println("Folha salarial: " +
                formatarMoeda(escuderia.calcularFolhaSalarial()));

        System.out.println("Orçamento disponível: " +
                formatarMoeda(
                        escuderia.calcularOrcamentoDisponivel()
                ));

        System.out.println("\nPILOTOS TITULARES:");

        for (PilotoTitular piloto : escuderia.buscarTitulares()) {
            System.out.println(
                    "#" + piloto.getNumero() +
                            " - " + piloto.getNome()
            );
        }

        System.out.println("\nPILOTOS RESERVAS:");

        for (PilotoReserva piloto : escuderia.buscarReservas()) {
            System.out.println(
                    "#" + piloto.getNumero() +
                            " - " + piloto.getNome()
            );
        }
    }

    // ==========================================
    // PILOTOS
    // ==========================================

    private static void cadastrarPiloto() {

        System.out.println("\n===== CADASTRAR PILOTO =====");

        String nome = lerTexto("Nome: ");
        Integer numero = lerInteiro("Número: ");
        String nacionalidade = lerTexto("Nacionalidade: ");

        LocalDate dataNascimento = lerData(
                "Data de nascimento (AAAA-MM-DD): "
        );

        Double salarioBase = lerDouble("Salário base: ");

        System.out.println("\n1 - Titular");
        System.out.println("2 - Reserva");

        Integer tipo = lerInteiro("Tipo de piloto: ");

        Piloto piloto;

        switch (tipo) {

            case 1 -> piloto = new PilotoTitular(
                    nome,
                    numero,
                    nacionalidade,
                    dataNascimento,
                    salarioBase
            );

            case 2 -> piloto = new PilotoReserva(
                    nome,
                    numero,
                    nacionalidade,
                    dataNascimento,
                    salarioBase
            );

            default -> throw new IllegalArgumentException(
                    "Tipo de piloto inválido."
            );
        }

        pilotoDAO.cadastrar(piloto);

        System.out.println("Piloto cadastrado com sucesso!");
        System.out.println("ID: " + piloto.getId());
    }

    private static void listarPilotos() {

        System.out.println("\n===== PILOTOS =====");

        List<Piloto> pilotos = pilotoDAO.listar();

        if (pilotos.isEmpty()) {
            System.out.println("Nenhum piloto cadastrado.");
            return;
        }

        System.out.printf(
                "%-5s %-7s %-25s %-12s %20s%n",
                "ID", "NUM", "NOME", "TIPO", "SALÁRIO"
        );

        for (Piloto piloto : pilotos) {

            String tipo = piloto instanceof PilotoTitular
                    ? "TITULAR"
                    : "RESERVA";

            System.out.printf(
                    "%-5d %-7d %-25s %-12s %20s%n",
                    piloto.getId(),
                    piloto.getNumero(),
                    piloto.getNome(),
                    tipo,
                    formatarMoeda(piloto.calcularSalarioTotal())
            );
        }
    }

    private static void contratarPiloto() {

        System.out.println("\n===== CONTRATAR PILOTO =====");

        listarPilotos();

        Integer idPiloto = lerInteiro("\nID do piloto: ");

        Piloto piloto = buscarPiloto(idPiloto);

        Integer escuderiaAtual =
                pilotoDAO.buscarIdEscuderia(idPiloto);

        if (escuderiaAtual != null) {

            throw new IllegalArgumentException(
                    "O piloto já pertence a uma escuderia."
            );
        }

        listarEscuderias();

        Integer idEscuderia = lerInteiro(
                "\nID da escuderia: "
        );

        Escuderia escuderia = buscarEscuderia(idEscuderia);

        // Aplica as regras de negócio do domínio.
        escuderia.adicionarPiloto(piloto);

        // Persiste o vínculo no banco.
        pilotoDAO.vincularEscuderia(idPiloto, idEscuderia);

        System.out.println("\nContratação realizada com sucesso!");

        System.out.println(
                piloto.getNome() + " agora pertence à " +
                        escuderia.getNome()
        );
    }

    private static void desvincularPiloto() {

        System.out.println("\n===== DESVINCULAR PILOTO =====");

        listarPilotos();

        Integer idPiloto = lerInteiro("\nID do piloto: ");

        Piloto piloto = buscarPiloto(idPiloto);

        Integer idEscuderia =
                pilotoDAO.buscarIdEscuderia(idPiloto);

        if (idEscuderia == null) {

            throw new IllegalArgumentException(
                    "O piloto não pertence a nenhuma escuderia."
            );
        }

        Escuderia escuderia = buscarEscuderia(idEscuderia);

        escuderia.removerPiloto(piloto.getNumero());

        pilotoDAO.vincularEscuderia(idPiloto, null);

        System.out.println(
                "Piloto desvinculado com sucesso!"
        );
    }

    // ==========================================
    // CORRIDAS
    // ==========================================

    private static void cadastrarCorrida() {

        System.out.println("\n===== CADASTRAR CORRIDA =====");

        String nome = lerTexto("Nome do GP: ");
        String circuito = lerTexto("Circuito: ");

        LocalDate data = lerData(
                "Data da corrida (AAAA-MM-DD): "
        );

        Integer voltas = lerInteiro(
                "Quantidade de voltas: "
        );

        Corrida corrida = new Corrida(
                nome, circuito, data, voltas
        );

        corridaDAO.cadastrar(corrida);

        System.out.println("Corrida cadastrada com sucesso!");
        System.out.println("ID: " + corrida.getId());
    }

    private static void listarCorridas() {

        System.out.println("\n===== CORRIDAS =====");

        List<Corrida> corridas = corridaDAO.listar();

        if (corridas.isEmpty()) {
            System.out.println("Nenhuma corrida cadastrada.");
            return;
        }

        System.out.printf(
                "%-5s %-25s %-25s %-12s %7s%n",
                "ID", "GP", "CIRCUITO", "DATA", "VOLTAS"
        );

        for (Corrida corrida : corridas) {

            System.out.printf(
                    "%-5d %-25s %-25s %-12s %7d%n",
                    corrida.getId(),
                    corrida.getNome(),
                    corrida.getCircuito(),
                    corrida.getData(),
                    corrida.getQuantidadeVoltas()
            );
        }
    }

    private static void registrarResultado() {

        System.out.println("\n===== REGISTRAR RESULTADO =====");

        listarCorridas();

        Integer idCorrida = lerInteiro("\nID da corrida: ");

        Corrida corrida = buscarCorrida(idCorrida);

        listarPilotos();

        Integer idPiloto = lerInteiro("\nID do piloto: ");

        Piloto piloto = buscarPiloto(idPiloto);

        Integer idEscuderia =
                pilotoDAO.buscarIdEscuderia(idPiloto);

        if (idEscuderia == null) {

            throw new IllegalArgumentException(
                    "O piloto não possui escuderia."
            );
        }

        Escuderia escuderia = buscarEscuderia(idEscuderia);

        Integer largada = lerInteiro(
                "Posição de largada: "
        );

        System.out.println("\n1 - Finalizado");
        System.out.println("2 - Abandonou");
        System.out.println("3 - Desclassificado");

        Integer opcaoStatus = lerInteiro("Status: ");

        StatusResultado status = switch (opcaoStatus) {

            case 1 -> StatusResultado.FINALIZADO;
            case 2 -> StatusResultado.ABANDONOU;
            case 3 -> StatusResultado.DESCLASSIFICADO;

            default -> throw new IllegalArgumentException(
                    "Status inválido."
            );
        };

        Integer chegada = null;

        if (status == StatusResultado.FINALIZADO) {

            chegada = lerInteiro("Posição de chegada: ");
        }

        ResultadoCorrida resultado = new ResultadoCorrida(
                piloto,
                escuderia,
                largada,
                chegada,
                status
        );

        // Valida duplicidades, data e vínculo com a escuderia.
        corrida.adicionarResultado(resultado);

        // Persiste o resultado no banco.
        resultadoDAO.cadastrar(resultado, idCorrida);

        System.out.println("\nResultado registrado com sucesso!");

        System.out.println(
                "Pontos conquistados: " +
                        resultado.calcularPontos()
        );
    }

    private static void consultarClassificacao() {

        listarCorridas();

        Integer id = lerInteiro("\nID da corrida: ");

        Corrida corrida = buscarCorrida(id);

        System.out.println("\n===== " +
                corrida.getNome().toUpperCase() + " =====");

        System.out.println("Circuito: " + corrida.getCircuito());
        System.out.println("Voltas: " + corrida.getQuantidadeVoltas());

        List<ResultadoCorrida> resultados =
                corrida.classificarPilotos();

        if (resultados.isEmpty()) {
            System.out.println("Nenhum resultado registrado.");
            return;
        }

        System.out.printf(
                "%-6s %-25s %-25s %7s%n",
                "POS", "PILOTO", "ESCUDERIA", "PTS"
        );

        for (ResultadoCorrida resultado : resultados) {

            String posicao;

            if (resultado.getStatus() ==
                    StatusResultado.ABANDONOU) {

                posicao = "DNF";

            } else if (resultado.getStatus() ==
                    StatusResultado.DESCLASSIFICADO) {

                posicao = "DSQ";

            } else {

                posicao = resultado.getPosicaoChegada().toString();
            }

            System.out.printf(
                    "%-6s %-25s %-25s %7d%n",
                    posicao,
                    resultado.getPiloto().getNome(),
                    resultado.getEscuderia().getNome(),
                    resultado.calcularPontos()
            );
        }

        System.out.println("\n===== PÓDIO =====");

        for (ResultadoCorrida resultado : resultados) {

            if (resultado.verificarPodio()) {

                System.out.println(
                        resultado.getPosicaoChegada() + "º - " +
                                resultado.getPiloto().getNome()
                );
            }
        }

        Piloto vencedor = corrida.buscarVencedor();

        if (vencedor != null) {
            System.out.println("\nVencedor: " + vencedor.getNome());
        }

        System.out.println(
                "Pontos distribuídos: " +
                        corrida.calcularTotalPontosDistribuidos()
        );
    }

    // ==========================================
    // ESTATÍSTICAS
    // ==========================================

    private static void rankingPilotos() {

        System.out.println("\n===== RANKING DE PILOTOS =====");

        List<Piloto> pilotos = pilotoDAO.listar();

        List<ResultadoCorrida> resultados =
                resultadoDAO.listar();

        Map<Integer, Integer> pontos = new HashMap<>();
        Map<Integer, Integer> vitorias = new HashMap<>();
        Map<Integer, Integer> podios = new HashMap<>();

        for (Piloto piloto : pilotos) {

            pontos.put(piloto.getId(), 0);
            vitorias.put(piloto.getId(), 0);
            podios.put(piloto.getId(), 0);
        }

        for (ResultadoCorrida resultado : resultados) {

            Integer id = resultado.getPiloto().getId();

            pontos.merge(
                    id, resultado.calcularPontos(), Integer::sum
            );

            if (resultado.verificarVitoria()) {
                vitorias.merge(id, 1, Integer::sum);
            }

            if (resultado.verificarPodio()) {
                podios.merge(id, 1, Integer::sum);
            }
        }

        pilotos.sort(
                Comparator.<Piloto>comparingInt(
                                p -> pontos.get(p.getId())
                        ).reversed()

                        .thenComparing(
                                Comparator.<Piloto>comparingInt(
                                        p -> vitorias.get(p.getId())
                                ).reversed()
                        )

                        .thenComparing(
                                Comparator.<Piloto>comparingInt(
                                        p -> podios.get(p.getId())
                                ).reversed()
                        )

                        .thenComparing(Piloto::getNumero)
        );

        System.out.printf(
                "%-5s %-25s %8s %8s %8s%n",
                "POS", "PILOTO", "PTS", "VIT", "PÓDIOS"
        );

        Integer posicao = 1;

        for (Piloto piloto : pilotos) {

            Integer id = piloto.getId();

            System.out.printf(
                    "%-5d %-25s %8d %8d %8d%n",
                    posicao,
                    piloto.getNome(),
                    pontos.get(id),
                    vitorias.get(id),
                    podios.get(id)
            );

            posicao++;
        }
    }

    private static void relatorioFinanceiro() {

        System.out.println("\n===== RELATÓRIO FINANCEIRO =====");

        List<Escuderia> escuderias =
                escuderiaDAO.listar();

        Double totalOrcamento = 0.0;
        Double totalSalarios = 0.0;

        for (Escuderia escuderia : escuderias) {

            Double folha = escuderia.calcularFolhaSalarial();

            System.out.println("\n" + escuderia.getNome());

            System.out.println("Orçamento: " +
                    formatarMoeda(escuderia.getOrcamento()));

            System.out.println("Folha salarial: " +
                    formatarMoeda(folha));

            System.out.println("Disponível: " +
                    formatarMoeda(
                            escuderia.calcularOrcamentoDisponivel()
                    ));

            totalOrcamento += escuderia.getOrcamento();
            totalSalarios += folha;

            System.out.println("--------------------------------");
        }

        System.out.println("\n===== CONSOLIDADO =====");

        System.out.println("Orçamento total: " +
                formatarMoeda(totalOrcamento));

        System.out.println("Folha salarial total: " +
                formatarMoeda(totalSalarios));

        System.out.println("Saldo disponível: " +
                formatarMoeda(totalOrcamento - totalSalarios));
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private static Piloto buscarPiloto(Integer id) {

        Piloto piloto = pilotoDAO.buscarPorId(id);

        if (piloto == null) {
            throw new IllegalArgumentException(
                    "Piloto não encontrado."
            );
        }

        return piloto;
    }

    private static Escuderia buscarEscuderia(Integer id) {

        Escuderia escuderia = escuderiaDAO.buscarPorId(id);

        if (escuderia == null) {
            throw new IllegalArgumentException(
                    "Escuderia não encontrada."
            );
        }

        return escuderia;
    }

    private static Corrida buscarCorrida(Integer id) {

        Corrida corrida = corridaDAO.buscarPorId(id);

        if (corrida == null) {
            throw new IllegalArgumentException(
                    "Corrida não encontrada."
            );
        }

        return corrida;
    }

    private static String lerTexto(String mensagem) {

        System.out.print(mensagem);

        return scanner.nextLine().trim();
    }

    private static Integer lerInteiro(String mensagem) {

        return Integer.parseInt(lerTexto(mensagem));
    }


    private static Double lerDouble(String mensagem) {
        String valor = lerTexto(mensagem).replace(".", "").replace(",", ".");
        return Double.parseDouble(valor);
    }

    private static LocalDate lerData(String mensagem) {

        return LocalDate.parse(lerTexto(mensagem));
    }

    private static String formatarMoeda(Double valor) {

        return String.format(
                Locale.forLanguageTag("pt-BR"),
                "US$ %,.2f",
                valor
        );
    }
}