package school.sptech.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import school.sptech.enums.StatusResultado;
import school.sptech.exceptions.*;
import school.sptech.model.Escuderia;
import school.sptech.model.PilotoReserva;
import school.sptech.model.PilotoTitular;
import school.sptech.model.ResultadoCorrida;

import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static school.sptech.enums.StatusResultado.*;

class EscuderiaTest {
    private Escuderia equipe(Double orcamento) { return new Escuderia("Ferrari","Italia",orcamento); }
    private PilotoTitular titular(int n) { return new PilotoTitular("Titular "+n,n,"Brasil",LocalDate.of(2000,1,1),100000.0); }
    private PilotoReserva reserva(int n) { return new PilotoReserva("Reserva "+n,n,"Brasil",LocalDate.of(2000,1,1),50000.0); }
    @Test void equipeVazia() { Escuderia e=equipe(500000.0); assertTrue(e.getPilotos().isEmpty()); assertTrue(e.buscarTitulares().isEmpty()); assertTrue(e.buscarReservas().isEmpty()); assertNull(e.buscarPiloto(1)); assertEquals(0.0,e.calcularFolhaSalarial(),0.001); assertEquals(500000.0,e.calcularOrcamentoDisponivel(),0.001); }
    @Test void rejeitaTerceiroTitular() { Escuderia e=equipe(500000.0); e.adicionarPiloto(titular(1)); e.adicionarPiloto(titular(2)); assertThrows(LimitePilotosException.class,()->e.adicionarPiloto(titular(3))); assertEquals(2,e.getPilotos().size()); }
    @Test void rejeitaNumeroDuplicado() { Escuderia e=equipe(500000.0); e.adicionarPiloto(titular(1)); assertThrows(PilotoDuplicadoException.class,()->e.adicionarPiloto(reserva(1))); assertEquals(1,e.getPilotos().size()); }
    @Test void rejeitaPilotoNulo() { Escuderia e=equipe(500000.0); assertThrows(PilotoInvalidoException.class,()->e.adicionarPiloto(null)); assertTrue(e.getPilotos().isEmpty()); }
    @Test void rejeitaOrcamentoInsuficiente() { Escuderia e=equipe(100000.0); e.adicionarPiloto(titular(1)); assertThrows(OrcamentoInsuficienteException.class,()->e.adicionarPiloto(reserva(2))); assertEquals(1,e.getPilotos().size()); }
    @Test void aceitaOrcamentoExato() { Escuderia e=equipe(100000.0); e.adicionarPiloto(titular(1)); assertEquals(0.0,e.calcularOrcamentoDisponivel(),0.001); }
    @Test void buscaFiltraERemove() { Escuderia e=equipe(500000.0); PilotoTitular t=titular(1); PilotoReserva r=reserva(2); e.adicionarPiloto(t); e.adicionarPiloto(r); assertEquals(t,e.buscarPiloto(1)); assertEquals(List.of(t),e.buscarTitulares()); assertEquals(List.of(r),e.buscarReservas()); e.removerPiloto(1); assertNull(e.buscarPiloto(1)); assertThrows(PilotoNaoEncontradoException.class,()->e.removerPiloto(1)); }
    @Test void folhaSalarialPolimorfica() { Escuderia e=equipe(500000.0); PilotoTitular t=titular(1); PilotoReserva r=reserva(2); e.adicionarPiloto(t); e.adicionarPiloto(r); t.registrarResultado(new ResultadoCorrida(t,e,2,1,FINALIZADO)); r.registrarParticipacao(); assertEquals(315000.0,e.calcularFolhaSalarial(),0.001); assertEquals(185000.0,e.calcularOrcamentoDisponivel(),0.001); }
    @Test void orcamentoPodeFicarNegativoAposBonus() { Escuderia e=equipe(100000.0); PilotoTitular t=titular(1); e.adicionarPiloto(t); t.registrarResultado(new ResultadoCorrida(t,e,2,1,FINALIZADO)); assertEquals(-150000.0,e.calcularOrcamentoDisponivel(),0.001); }
    @Test void construtorValidaDados() { assertThrows(EscuderiaInvalidaException.class,()->new Escuderia(null,"Italia",0.0)); assertThrows(EscuderiaInvalidaException.class,()->new Escuderia("Ferrari","",0.0)); for(Double v:new Double[]{null,-1.0,Double.NaN,Double.POSITIVE_INFINITY}) assertThrows(EscuderiaInvalidaException.class,()->equipe(v)); }

}
