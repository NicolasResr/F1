package school.sptech.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import school.sptech.enums.StatusResultado;
import school.sptech.exceptions.*;
import school.sptech.model.Escuderia;
import school.sptech.model.Piloto;
import school.sptech.model.PilotoTitular;
import school.sptech.model.ResultadoCorrida;

import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static school.sptech.enums.StatusResultado.*;

class ResultadoCorridaTest {
    private final Piloto piloto=new PilotoTitular("Piloto",16,"Brasil",LocalDate.of(2000,1,1),100.0);
    private final Escuderia equipe=new Escuderia("Equipe","Brasil",100000.0);
    private ResultadoCorrida resultado(Integer largada, Integer chegada, StatusResultado status) { return new ResultadoCorrida(piloto,equipe,largada,chegada,status); }
    @ParameterizedTest
    @CsvSource({"1,25","2,18","3,15","4,12","5,10","6,8","7,6","8,4","9,2","10,1","11,0","20,0"})
    void pontuacaoPorPosicao(int posicao,int pontos) { assertEquals(pontos,resultado(5,posicao,FINALIZADO).calcularPontos()); }
    @Test void abandonoSemPontos() { ResultadoCorrida r=resultado(5,null,ABANDONOU); assertEquals(0,r.calcularPontos()); assertEquals(0,r.calcularPosicoesGanhas()); assertFalse(r.verificarPodio()); assertFalse(r.verificarVitoria()); }
    @Test void desclassificacaoSemPontos() { ResultadoCorrida r=resultado(5,null,DESCLASSIFICADO); assertEquals(0,r.calcularPontos()); assertEquals(0,r.calcularPosicoesGanhas()); assertFalse(r.verificarPodio()); assertFalse(r.verificarVitoria()); }
    @Test void posicoesGanhasEPerdidas() { assertEquals(4,resultado(5,1,FINALIZADO).calcularPosicoesGanhas()); assertEquals(-3,resultado(2,5,FINALIZADO).calcularPosicoesGanhas()); assertEquals(0,resultado(5,5,FINALIZADO).calcularPosicoesGanhas()); }
    @Test void podioEVitoria() { for(int i=1;i<=4;i++){ ResultadoCorrida r=resultado(5,i,FINALIZADO); assertEquals(i<=3,r.verificarPodio()); assertEquals(i==1,r.verificarVitoria()); } }
    @Test void rejeitaCamposObrigatoriosNulos() { assertThrows(ResultadoInvalidoException.class,()->new ResultadoCorrida(null,equipe,1,1,FINALIZADO)); assertThrows(ResultadoInvalidoException.class,()->new ResultadoCorrida(piloto,null,1,1,FINALIZADO)); assertThrows(ResultadoInvalidoException.class,()->resultado(null,1,FINALIZADO)); assertThrows(ResultadoInvalidoException.class,()->resultado(1,1,null)); }
    @Test void rejeitaPosicoesInvalidas() { assertThrows(ResultadoInvalidoException.class,()->resultado(0,1,FINALIZADO)); assertThrows(ResultadoInvalidoException.class,()->resultado(1,0,FINALIZADO)); assertThrows(ResultadoInvalidoException.class,()->resultado(1,null,FINALIZADO)); }
    @Test void rejeitaChegadaQuandoNaoFinalizado() { assertThrows(ResultadoInvalidoException.class,()->resultado(1,1,ABANDONOU)); assertThrows(ResultadoInvalidoException.class,()->resultado(1,1,DESCLASSIFICADO)); }

}
