package school.sptech.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import school.sptech.enums.StatusResultado;
import school.sptech.exceptions.*;
import school.sptech.model.*;

import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static school.sptech.enums.StatusResultado.*;

class PilotoTitularTest {
    private PilotoTitular piloto() { return new PilotoTitular("Charles Leclerc",16,"Monaco",LocalDate.of(1997,10,16),2000000.0); }
    private ResultadoCorrida resultado(Piloto p, Integer chegada, StatusResultado status) { return new ResultadoCorrida(p,new Escuderia("Ferrari","Italia",10000000.0),5,chegada,status); }
    @Test void iniciaSemResultados() { PilotoTitular p=piloto(); assertEquals(0,p.getVitorias()); assertEquals(0,p.getPodios()); assertEquals(0,p.getPontos()); assertEquals(0.0,p.calcularBonificacao(),0.001); }
    @Test void vitoriaIncluiPodioEPontos() { PilotoTitular p=piloto(); p.registrarResultado(resultado(p,1,FINALIZADO)); assertEquals(1,p.getVitorias()); assertEquals(1,p.getPodios()); assertEquals(25,p.getPontos()); assertEquals(150000.0,p.calcularBonificacao(),0.001); assertEquals(2150000.0,p.calcularSalarioTotal(),0.001); }
    @Test void segundoLugarNaoContaVitoria() { PilotoTitular p=piloto(); p.registrarResultado(resultado(p,2,FINALIZADO)); assertEquals(0,p.getVitorias()); assertEquals(1,p.getPodios()); assertEquals(18,p.getPontos()); assertEquals(43000.0,p.calcularBonificacao(),0.001); }
    @Test void acumulaResultados() { PilotoTitular p=piloto(); p.registrarResultado(resultado(p,1,FINALIZADO)); p.registrarResultado(resultado(p,3,FINALIZADO)); p.registrarResultado(resultado(p,4,FINALIZADO)); assertEquals(1,p.getVitorias()); assertEquals(2,p.getPodios()); assertEquals(52,p.getPontos()); assertEquals(202000.0,p.calcularBonificacao(),0.001); }
    @Test void semPontuacao() { PilotoTitular p=piloto(); p.registrarResultado(resultado(p,11,FINALIZADO)); p.registrarResultado(resultado(p,null,ABANDONOU)); p.registrarResultado(resultado(p,null,DESCLASSIFICADO)); assertEquals(0,p.getPontos()); assertEquals(0,p.getPodios()); assertEquals(0,p.getVitorias()); assertEquals(0.0,p.calcularBonificacao(),0.001); }
    @Test void rejeitaResultadoNuloOuDeOutroPiloto() { PilotoTitular p=piloto(); Piloto outro=new PilotoReserva("Outro",99,"Brasil",LocalDate.of(2000,1,1),100.0); assertThrows(ResultadoInvalidoException.class,()->p.registrarResultado(null)); assertThrows(ResultadoInvalidoException.class,()->p.registrarResultado(resultado(outro,1,FINALIZADO))); assertEquals(0,p.getPontos()); }

}
