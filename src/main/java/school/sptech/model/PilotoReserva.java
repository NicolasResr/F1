package school.sptech.model;

import school.sptech.exceptions.*;
import java.util.*;

import java.time.LocalDate;

public class PilotoReserva extends Piloto {
    private Integer corridasDisputadas = 0;

    public PilotoReserva() {
    }

    public PilotoReserva(String nome, Integer numero, String nacionalidade, LocalDate dataNascimento, Double salarioBase) {
        super(nome, numero, nacionalidade, dataNascimento, salarioBase);
    }

    @Override
    public Double calcularBonificacao() {
        return corridasDisputadas * 15000.0;
    }

    public void registrarParticipacao() {
        corridasDisputadas++;
    }

    public Integer getCorridasDisputadas() {
        return corridasDisputadas;
    }

    public void setCorridasDisputadas(Integer corridasDisputadas) {
        if (corridasDisputadas == null || corridasDisputadas < 0) {
            throw new PilotoInvalidoException("Valor inválido: corridasDisputadas");
        }
        this.corridasDisputadas = corridasDisputadas;
    }
}
