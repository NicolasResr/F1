package school.sptech.model;

import school.sptech.exceptions.*;
import java.util.*;

import java.time.LocalDate;

public class PilotoTitular extends Piloto {
    private Integer vitorias = 0;
    private Integer podios = 0;
    private Integer pontos = 0;

    public PilotoTitular() {
    }

    public PilotoTitular(String nome, Integer numero, String nacionalidade, LocalDate dataNascimento, Double salarioBase) {
        super(nome, numero, nacionalidade, dataNascimento, salarioBase);
    }

    @Override
    public Double calcularBonificacao() {
        return vitorias * 100000.0 + podios * 25000.0 + pontos * 1000.0;
    }

    public void registrarResultado(ResultadoCorrida resultado) {
        if (resultado == null || resultado.getPiloto() == null
                || getNumero() == null || !Objects.equals(getNumero(), resultado.getPiloto().getNumero())) {
            throw new ResultadoInvalidoException("Resultado não pertence ao piloto");
        }
        resultado.validar();
        pontos += resultado.calcularPontos();
        if (resultado.verificarVitoria()) vitorias++;
        if (resultado.verificarPodio()) podios++;
    }

    public Integer getVitorias() {
        return vitorias;
    }

    public void setVitorias(Integer vitorias) {
        if (vitorias == null || vitorias < 0) {
            throw new PilotoInvalidoException("Valor inválido: vitorias");
        }
        this.vitorias = vitorias;
    }

    public Integer getPodios() {
        return podios;
    }

    public void setPodios(Integer podios) {
        if (podios == null || podios < 0) {
            throw new PilotoInvalidoException("Valor inválido: podios");
        }
        this.podios = podios;
    }

    public Integer getPontos() {
        return pontos;
    }

    public void setPontos(Integer pontos) {
        if (pontos == null || pontos < 0) {
            throw new PilotoInvalidoException("Valor inválido: pontos");
        }
        this.pontos = pontos;
    }
}
