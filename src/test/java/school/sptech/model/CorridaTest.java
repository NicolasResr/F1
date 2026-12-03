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

class CorridaTest {
    private final Escuderia equipe=new Escuderia("Equipe","Brasil",1000000.0);
    private Corrida corrida() { return new Corrida("GP Brasil","Interlagos",LocalDate.now().minusDays(1),71); }
    private ResultadoCorrida resultado(int numero, int largada, Integer chegada, StatusResultado status) { Piloto p=new PilotoReserva("Piloto "+numero,numero,"Brasil",LocalDate.of(2000,1,1),100.0); equipe.adicionarPiloto(p); return new ResultadoCorrida(p,equipe,largada,chegada,status); }
    @Test void corridaVazia() { Corrida c=corrida(); assertTrue(c.getResultados().isEmpty()); assertNull(c.buscarVencedor()); assertTrue(c.buscarPodio().isEmpty()); assertTrue(c.classificarPilotos().isEmpty()); assertEquals(0,c.calcularTotalPontosDistribuidos()); }
    @Test void rejeitaResultadoNulo() { Corrida c=corrida(); assertThrows(ResultadoInvalidoException.class,()->c.adicionarResultado(null)); assertTrue(c.getResultados().isEmpty()); }
    @Test void rejeitaPilotoDuplicado() { Corrida c=corrida(); ResultadoCorrida r=resultado(1,1,1,FINALIZADO); c.adicionarResultado(r); ResultadoCorrida outro=new ResultadoCorrida(r.getPiloto(),equipe,2,2,FINALIZADO); assertThrows(ResultadoInvalidoException.class,()->c.adicionarResultado(outro)); assertEquals(1,c.getResultados().size()); }
    @Test void rejeitaLargadaDuplicada() { Corrida c=corrida(); c.adicionarResultado(resultado(1,1,1,FINALIZADO)); ResultadoCorrida r=resultado(2,1,2,FINALIZADO); assertThrows(ResultadoInvalidoException.class,()->c.adicionarResultado(r)); assertEquals(1,c.getResultados().size()); }
    @Test void rejeitaChegadaDuplicada() { Corrida c=corrida(); c.adicionarResultado(resultado(1,1,1,FINALIZADO)); ResultadoCorrida r=resultado(2,2,1,FINALIZADO); assertThrows(ResultadoInvalidoException.class,()->c.adicionarResultado(r)); assertEquals(1,c.getResultados().size()); }
    @Test void aceitaMultiplosResultadosSemChegada() { Corrida c=corrida(); c.adicionarResultado(resultado(1,1,null,ABANDONOU)); c.adicionarResultado(resultado(2,2,null,DESCLASSIFICADO)); assertEquals(2,c.getResultados().size()); assertEquals(0,c.calcularTotalPontosDistribuidos()); }
    @Test void classificaSemAlterarListaOriginal() { Corrida c=corrida(); ResultadoCorrida a=resultado(1,5,null,ABANDONOU), b=resultado(2,3,3,FINALIZADO), d=resultado(3,2,1,FINALIZADO), e=resultado(4,4,2,FINALIZADO), f=resultado(5,1,null,DESCLASSIFICADO); for(ResultadoCorrida r:List.of(a,b,d,e,f)) c.adicionarResultado(r); List<ResultadoCorrida> original=List.copyOf(c.getResultados()); assertEquals(List.of(d,e,b,f,a),c.classificarPilotos()); assertEquals(original,c.getResultados()); assertNotSame(c.getResultados(),c.classificarPilotos()); assertEquals(d.getPiloto(),c.buscarVencedor()); assertEquals(List.of(d.getPiloto(),e.getPiloto(),b.getPiloto()),c.buscarPodio()); assertEquals(58,c.calcularTotalPontosDistribuidos()); }
    @Test void rejeitaPilotoForaDaEquipe() { Corrida c=corrida(); Piloto p=new PilotoReserva("Outro",1,"Brasil",LocalDate.of(2000,1,1),100.0); ResultadoCorrida r=new ResultadoCorrida(p,equipe,1,1,FINALIZADO); assertThrows(ResultadoInvalidoException.class,()->c.adicionarResultado(r)); }
    @Test void rejeitaRegistroEmCorridaFutura() { Corrida c=new Corrida("GP","Pista",LocalDate.now().plusDays(1),10); ResultadoCorrida r=resultado(1,1,1,FINALIZADO); assertThrows(ResultadoInvalidoException.class,()->c.adicionarResultado(r)); }
    @Test void registroNaoAtualizaContadores() { Corrida c=corrida(); ResultadoCorrida r=resultado(1,1,1,FINALIZADO); c.adicionarResultado(r); assertEquals(0,((PilotoReserva)r.getPiloto()).getCorridasDisputadas()); }
    @Test void construtorValidaCampos() { LocalDate d=LocalDate.now(); assertThrows(CorridaInvalidaException.class,()->new Corrida(null,"Pista",d,1)); assertThrows(CorridaInvalidaException.class,()->new Corrida("GP","",d,1)); assertThrows(CorridaInvalidaException.class,()->new Corrida("GP","Pista",null,1)); assertThrows(CorridaInvalidaException.class,()->new Corrida("GP","Pista",d,0)); assertThrows(CorridaInvalidaException.class,()->new Corrida("GP","Pista",d,null)); }

}
