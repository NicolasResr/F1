package school.sptech.model;

import school.sptech.exceptions.*;
import java.util.*;


public class Escuderia {
    private Integer id;
    private String nome;
    private String pais;
    private Double orcamento;
    private List<Piloto> pilotos = new ArrayList<>();

    public Escuderia() {
    }

    public Escuderia(String nome, String pais, Double orcamento) {
        setNome(nome);
        setPais(pais);
        setOrcamento(orcamento);
    }

    public void adicionarPiloto(Piloto piloto) {
        if (piloto == null) throw new PilotoInvalidoException("Piloto nulo");
        if (buscarPiloto(piloto.getNumero()) != null) throw new PilotoDuplicadoException("Número duplicado");
        if (piloto instanceof PilotoTitular && buscarTitulares().size() >= 2)
            throw new LimitePilotosException("Limite de titulares atingido");
        if (calcularFolhaSalarial() + piloto.calcularSalarioTotal() > orcamento)
            throw new OrcamentoInsuficienteException("Orçamento insuficiente");
        pilotos.add(piloto);
    }

    public void removerPiloto(Integer numero) {
        Piloto piloto = buscarPiloto(numero);
        if (piloto == null) throw new PilotoNaoEncontradoException("Piloto não encontrado");
        pilotos.remove(piloto);
    }

    public Piloto buscarPiloto(Integer numero) {
        for (Piloto piloto : pilotos) {
            if (Objects.equals(piloto.getNumero(), numero)) return piloto;
        }
        return null;
    }

    public List<PilotoTitular> buscarTitulares() {
        List<PilotoTitular> titulares = new ArrayList<>();
        for (Piloto piloto : pilotos) {
            if (piloto instanceof PilotoTitular titular) titulares.add(titular);
        }
        return titulares;
    }

    public List<PilotoReserva> buscarReservas() {
        List<PilotoReserva> reservas = new ArrayList<>();
        for (Piloto piloto : pilotos) {
            if (piloto instanceof PilotoReserva reserva) reservas.add(reserva);
        }
        return reservas;
    }

    public Double calcularFolhaSalarial() {
        Double total = 0.0;
        for (Piloto piloto : pilotos) total += piloto.calcularSalarioTotal();
        return total;
    }

    public Double calcularOrcamentoDisponivel() {
        return orcamento - calcularFolhaSalarial();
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
            throw new EscuderiaInvalidaException("Valor inválido: nome");
        }
        this.nome = nome;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        if (pais == null || pais.isBlank()) {
            throw new EscuderiaInvalidaException("Valor inválido: pais");
        }
        this.pais = pais;
    }

    public Double getOrcamento() {
        return orcamento;
    }

    public void setOrcamento(Double orcamento) {
        if (orcamento == null || !Double.isFinite(orcamento) || orcamento < 0) {
            throw new EscuderiaInvalidaException("Valor inválido: orcamento");
        }
        this.orcamento = orcamento;
    }

    public List<Piloto> getPilotos() {
        return pilotos;
    }

    public void setPilotos(List<Piloto> pilotos) {
        this.pilotos = pilotos == null ? new ArrayList<>() : new ArrayList<>(pilotos);
    }
}
