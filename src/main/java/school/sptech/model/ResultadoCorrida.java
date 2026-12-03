package school.sptech.model;

import school.sptech.exceptions.*;
import java.util.*;

import school.sptech.enums.StatusResultado;

public class ResultadoCorrida {
    private Integer id;
    private Piloto piloto;
    private Escuderia escuderia;
    private Integer posicaoLargada;
    private Integer posicaoChegada;
    private StatusResultado status;

    public ResultadoCorrida() {
    }

    public ResultadoCorrida(Piloto piloto, Escuderia escuderia, Integer posicaoLargada, Integer posicaoChegada, StatusResultado status) {
        setPiloto(piloto);
        setEscuderia(escuderia);
        setPosicaoLargada(posicaoLargada);
        setPosicaoChegada(posicaoChegada);
        setStatus(status);
        validar();
    }

    public Integer calcularPontos() {
        if (status != StatusResultado.FINALIZADO || posicaoChegada == null
                || posicaoChegada < 1 || posicaoChegada > 10) return 0;
        Integer[] tabela = {25, 18, 15, 12, 10, 8, 6, 4, 2, 1};
        return tabela[posicaoChegada - 1];
    }

    public Integer calcularPosicoesGanhas() {
        return posicaoChegada == null ? 0 : posicaoLargada - posicaoChegada;
    }

    public Boolean verificarPodio() {
        return status == StatusResultado.FINALIZADO && posicaoChegada != null
            && posicaoChegada >= 1 && posicaoChegada <= 3;
    }

    public Boolean verificarVitoria() {
        return status == StatusResultado.FINALIZADO && Objects.equals(posicaoChegada, 1);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Piloto getPiloto() {
        return piloto;
    }

    public void setPiloto(Piloto piloto) {
        if (piloto == null) {
            throw new ResultadoInvalidoException("Valor inválido: piloto");
        }
        this.piloto = piloto;
    }

    public Escuderia getEscuderia() {
        return escuderia;
    }

    public void setEscuderia(Escuderia escuderia) {
        if (escuderia == null) {
            throw new ResultadoInvalidoException("Valor inválido: escuderia");
        }
        this.escuderia = escuderia;
    }

    public Integer getPosicaoLargada() {
        return posicaoLargada;
    }

    public void setPosicaoLargada(Integer posicaoLargada) {
        if (posicaoLargada == null || posicaoLargada < 1) {
            throw new ResultadoInvalidoException("Valor inválido: posicaoLargada");
        }
        this.posicaoLargada = posicaoLargada;
    }

    public Integer getPosicaoChegada() {
        return posicaoChegada;
    }

    public void setPosicaoChegada(Integer posicaoChegada) {
        if (posicaoChegada != null && posicaoChegada < 1) {
            throw new ResultadoInvalidoException("Valor inválido: posicaoChegada");
        }
        this.posicaoChegada = posicaoChegada;
    }

    public StatusResultado getStatus() {
        return status;
    }

    public void setStatus(StatusResultado status) {
        if (status == null) {
            throw new ResultadoInvalidoException("Valor inválido: status");
        }
        this.status = status;
    }

    // Valida o estado completo, inclusive após alterações por setters.
    public void validar() {
        if (piloto == null || escuderia == null || status == null
                || posicaoLargada == null || posicaoLargada < 1
                || (status == StatusResultado.FINALIZADO && (posicaoChegada == null || posicaoChegada < 1))
                || (status != StatusResultado.FINALIZADO && posicaoChegada != null)) {
            throw new ResultadoInvalidoException("Resultado inválido");
        }
    }

}
