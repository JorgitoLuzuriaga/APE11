package com.kds.consenso;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EscenariosTest {

    @Test
    void cuatroNodosYElGatewayEsElCoordinador() {
        List<NodoKds> nodos = Escenarios.nodosBase();
        assertEquals(4, nodos.size());
        assertEquals(Escenarios.COORDINADOR, nodos.get(0).nombre());
        assertTrue(nodos.get(0).coordinador());
    }

    @Test
    void sinBizantinosYConUnoLaMayoriaHonestaAprueba() {
        List<ResultadoRonda> rondas = Escenarios.ejecutarTodo();
        assertEquals(9, rondas.size());
        for (ResultadoRonda ronda : rondas) {
            if (ronda.fallasBizantinas() <= 1) {
                assertTrue(ronda.honestosCoinciden(), ronda.descripcion());
                assertTrue(ronda.decisionCorrecta(), ronda.descripcion());
                assertFalse(ronda.inconsistencia(), ronda.descripcion());
                assertEquals(Voto.SI, ronda.decisionCoordinador());
            }
        }
    }

    @Test
    void dosBizantinosRompenElAcuerdoEnLaRondaContradictoria() {
        List<ResultadoRonda> dos = Escenarios.ejecutarTodo().stream()
                .filter(ronda -> ronda.fallasBizantinas() == 2)
                .toList();
        assertEquals(3, dos.size());

        ResultadoRonda uniforme = dos.get(0);
        assertTrue(uniforme.honestosCoinciden());
        assertFalse(uniforme.decisionCorrecta());
        assertEquals(Voto.NO, uniforme.decisionCoordinador());
        assertFalse(uniforme.inconsistencia());

        ResultadoRonda contradictoria = dos.get(1);
        assertFalse(contradictoria.honestosCoinciden());
        assertTrue(contradictoria.inconsistencia());
        assertEquals(Voto.NO, contradictoria.decisionPorNodo().get("api-gateway"));
        assertEquals(Voto.SI, contradictoria.decisionPorNodo().get("ms-menu"));

        ResultadoRonda noSepara = dos.get(2);
        assertTrue(noSepara.honestosCoinciden());
        assertTrue(noSepara.decisionCorrecta());
        assertEquals(Voto.SI, noSepara.decisionCoordinador());
    }
}
