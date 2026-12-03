package school.sptech.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import school.sptech.enums.StatusResultado;
import school.sptech.exceptions.*;
import school.sptech.model.Piloto;
import school.sptech.model.PilotoReserva;
import school.sptech.model.PilotoTitular;

import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static school.sptech.enums.StatusResultado.*;

class PilotoTest {
    private Piloto piloto() { return new PilotoTitular("Charles Leclerc", 16, "Monaco", LocalDate.now().minusYears(27), 2000000.0); }
    @Test void idadeEmAnosCompletos() { assertEquals(27, piloto().calcularIdade()); }
    @Test void aniversarioAindaNaoOcorreu() { Piloto p = piloto(); p.setDataNascimento(LocalDate.now().minusYears(27).plusDays(1)); assertEquals(26, p.calcularIdade()); }
    @Test void buscaPorNomeENacionalidade() { Piloto p = piloto(); assertTrue(p.buscar("LECLERC")); assertTrue(p.buscar("monACO")); assertFalse(p.buscar("Brasil")); assertFalse(p.buscar(null)); assertFalse(p.buscar("")); }
    @Test void construtorRejeitaNomeInvalido() { assertThrows(PilotoInvalidoException.class, () -> new PilotoTitular(null, 16, "Monaco", LocalDate.now(), 0.0)); assertThrows(PilotoInvalidoException.class, () -> new PilotoReserva("", 16, "Monaco", LocalDate.now(), 0.0)); }
    @Test void setterValidaNomeENacionalidade() { Piloto p = piloto(); assertThrows(PilotoInvalidoException.class, () -> p.setNome(null)); assertThrows(PilotoInvalidoException.class, () -> p.setNome("")); assertThrows(PilotoInvalidoException.class, () -> p.setNacionalidade(null)); assertThrows(PilotoInvalidoException.class, () -> p.setNacionalidade("")); }
    @Test void setterValidaNumero() { Piloto p = piloto(); assertThrows(PilotoInvalidoException.class, () -> p.setNumero(null)); assertThrows(PilotoInvalidoException.class, () -> p.setNumero(0)); assertThrows(PilotoInvalidoException.class, () -> p.setNumero(100)); }
    @Test void aceitaLimitesDoNumero() { Piloto p = piloto(); p.setNumero(1); assertEquals(1,p.getNumero()); p.setNumero(99); assertEquals(99,p.getNumero()); }
    @Test void setterValidaNascimento() { Piloto p = piloto(); assertThrows(PilotoInvalidoException.class, () -> p.setDataNascimento(null)); assertThrows(PilotoInvalidoException.class, () -> p.setDataNascimento(LocalDate.now().plusDays(1))); }
    @Test void setterValidaSalario() { Piloto p = piloto(); for (Double valor : new Double[]{null,-1.0,Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY}) assertThrows(PilotoInvalidoException.class, () -> p.setSalarioBase(valor)); }
    @Test void aceitaSalarioZero() { Piloto p = piloto(); p.setSalarioBase(0.0); assertEquals(0.0,p.getSalarioBase(),0.001); }
    @Test void construtorValidaDemaisCampos() { LocalDate d=LocalDate.now(); assertThrows(PilotoInvalidoException.class, () -> new PilotoReserva("A",0,"Brasil",d,0.0)); assertThrows(PilotoInvalidoException.class, () -> new PilotoTitular("A",1,null,d,0.0)); assertThrows(PilotoInvalidoException.class, () -> new PilotoTitular("A",1,"Brasil",d.plusDays(1),0.0)); assertThrows(PilotoInvalidoException.class, () -> new PilotoTitular("A",1,"Brasil",d,-1.0)); }

}
