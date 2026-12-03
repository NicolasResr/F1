package school.sptech.model;

import school.sptech.exceptions.*;
import java.util.*;

import java.time.LocalDate;

public class Corrida {
    private Integer id;
    private String nome;
    private String circuito;
    private LocalDate data;
    private Integer quantidadeVoltas;
    private List<ResultadoCorrida> resultados = new ArrayList<>();

    public Corrida() {
    }

    public Corrida(String nome, String circuito, LocalDate data, Integer quantidadeVoltas) {
        setNome(nome);
        setCircuito(circuito);
        setData(data);
        setQuantidadeVoltas(quantidadeVoltas);
    }

    public void adicionarResultado(ResultadoCorrida resultado) {
        if (resultado == null || data == null || data.isAfter(LocalDate.now()))
            throw new ResultadoInvalidoException("Resultado nulo ou corrida ainda não realizada");
        resultado.validar();
        Piloto piloto = resultado.getPiloto();
        Piloto membro = resultado.getEscuderia().buscarPiloto(piloto.getNumero());
        if (membro == null || (membro != piloto && (piloto.getId() == null
                || !Objects.equals(membro.getId(), piloto.getId()))))
            throw new ResultadoInvalidoException("Piloto não pertence à escuderia");
        for (ResultadoCorrida existente : resultados) {
            if (Objects.equals(existente.getPiloto().getNumero(), piloto.getNumero())
                    || Objects.equals(existente.getPosicaoLargada(), resultado.getPosicaoLargada())
                    || (resultado.getPosicaoChegada() != null && Objects.equals(existente.getPosicaoChegada(), resultado.getPosicaoChegada()))) {
                throw new ResultadoInvalidoException("Resultado ou posição duplicada");
            }
        }
        resultados.add(resultado);
    }

    public Piloto buscarVencedor() {
        for (ResultadoCorrida resultado : resultados) {
            if (resultado.verificarVitoria()) return resultado.getPiloto();
        }
        return null;
    }

    public List<Piloto> buscarPodio() {
        List<Piloto> podio = new ArrayList<>();
        for (ResultadoCorrida resultado : classificarPilotos()) {
            if (resultado.verificarPodio()) podio.add(resultado.getPiloto());
        }
        return podio;
    }

    public List<ResultadoCorrida> classificarPilotos() {
        List<ResultadoCorrida> classificacao = new ArrayList<>(resultados);
        classificacao.sort(Comparator.comparing(ResultadoCorrida::getPosicaoChegada,
                Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ResultadoCorrida::getPosicaoLargada));
        return classificacao;
    }

    public Integer calcularTotalPontosDistribuidos() {
        Integer total = 0;
        for (ResultadoCorrida resultado : resultados) total += resultado.calcularPontos();
        return total;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new CorridaInvalidaException("Valor inválido: nome");
        }
        this.nome = nome;
    }

    public String getCircuito() {
        return circuito;
    }

    public void setCircuito(String circuito) {
        if (circuito == null || circuito.isBlank()) {
            throw new CorridaInvalidaException("Valor inválido: circuito");
        }
        this.circuito = circuito;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        if (data == null) {
            throw new CorridaInvalidaException("Valor inválido: data");
        }
        this.data = data;
    }

    public Integer getQuantidadeVoltas() {
        return quantidadeVoltas;
    }

    public void setQuantidadeVoltas(Integer quantidadeVoltas) {
        if (quantidadeVoltas == null || quantidadeVoltas < 1) {
            throw new CorridaInvalidaException("Valor inválido: quantidadeVoltas");
        }
        this.quantidadeVoltas = quantidadeVoltas;
    }

    public List<ResultadoCorrida> getResultados() {
        return resultados;
    }

    public void setResultados(List<ResultadoCorrida> resultados) {
        this.resultados = resultados == null ? new ArrayList<>() : new ArrayList<>(resultados);
    }
}
