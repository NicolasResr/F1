package school.sptech.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import school.sptech.enums.StatusResultado;
import school.sptech.exceptions.*;
import school.sptech.model.PilotoReserva;

import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static school.sptech.enums.StatusResultado.*;

class PilotoReservaTest {
    private PilotoReserva piloto() { return new PilotoReserva("Reserva",99,"Brasil",LocalDate.of(2000,1,1),150000.0); }
    @Test void semParticipacoes() { PilotoReserva p=piloto(); assertEquals(0,p.getCorridasDisputadas()); assertEquals(0.0,p.calcularBonificacao(),0.001); assertEquals(150000.0,p.calcularSalarioTotal(),0.001); }
    @Test void umaParticipacao() { PilotoReserva p=piloto(); p.registrarParticipacao(); assertEquals(1,p.getCorridasDisputadas()); assertEquals(15000.0,p.calcularBonificacao(),0.001); }
    @Test void duasParticipacoes() { PilotoReserva p=piloto(); p.registrarParticipacao(); p.registrarParticipacao(); assertEquals(2,p.getCorridasDisputadas()); assertEquals(30000.0,p.calcularBonificacao(),0.001); assertEquals(180000.0,p.calcularSalarioTotal(),0.001); }

}
