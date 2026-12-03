package school.sptech.model;

import school.sptech.exceptions.*;
import java.util.*;

import java.time.LocalDate;

public abstract class Piloto {
    private Integer id;
    private String nome;
    private Integer numero;
    private String nacionalidade;
    private LocalDate dataNascimento;
    private Double salarioBase;

    public Piloto() {
    }

    public Piloto(String nome, Integer numero, String nacionalidade, LocalDate dataNascimento, Double salarioBase) {
        setNome(nome);
        setNumero(numero);
        setNacionalidade(nacionalidade);
        setDataNascimento(dataNascimento);
        setSalarioBase(salarioBase);
    }

    public abstract Double calcularBonificacao();

    public Double calcularSalarioTotal() {
        return salarioBase + calcularBonificacao();
    }

    public Integer calcularIdade() {
        return java.time.Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    public Boolean buscar(String query) {
        if (query == null || query.isBlank()) return false;
        String termo = query.toLowerCase(Locale.ROOT);
        return (nome != null && nome.toLowerCase(Locale.ROOT).contains(termo))
            || (nacionalidade != null && nacionalidade.toLowerCase(Locale.ROOT).contains(termo));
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
            throw new PilotoInvalidoException("Valor inválido: nome");
        }
        this.nome = nome;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        if (numero == null || numero < 1 || numero > 99) {
            throw new PilotoInvalidoException("Valor inválido: numero");
        }
        this.numero = numero;
    }

    public String getNacionalidade() {
        return nacionalidade;
    }

    public void setNacionalidade(String nacionalidade) {
        if (nacionalidade == null || nacionalidade.isBlank()) {
            throw new PilotoInvalidoException("Valor inválido: nacionalidade");
        }
        this.nacionalidade = nacionalidade;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        if (dataNascimento == null || dataNascimento.isAfter(LocalDate.now())) {
            throw new PilotoInvalidoException("Valor inválido: dataNascimento");
        }
        this.dataNascimento = dataNascimento;
    }

    public Double getSalarioBase() {
        return salarioBase;
    }

    public void setSalarioBase(Double salarioBase) {
        if (salarioBase == null || !Double.isFinite(salarioBase) || salarioBase < 0) {
            throw new PilotoInvalidoException("Valor inválido: salarioBase");
        }
        this.salarioBase = salarioBase;
    }
}
