package com.kds.consenso;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MayoriaTest {

    @Test
    void apruebaSoloConMayoriaEstricta() {
        assertEquals(Voto.SI, Mayoria.decidir(votos(Voto.SI, Voto.SI, Voto.SI, Voto.NO)));
        assertEquals(Voto.NO, Mayoria.decidir(votos(Voto.SI, Voto.SI, Voto.NO, Voto.NO)));
        assertEquals(Voto.NO, Mayoria.decidir(votos(Voto.NO, Voto.NO, Voto.NO, Voto.SI)));
    }

    @Test
    void elUmbralDeBftConCuatroNodosToleraUnaFalla() {
        assertTrue(Mayoria.cumpleUmbral(4, 0));
        assertTrue(Mayoria.cumpleUmbral(4, 1));
        assertFalse(Mayoria.cumpleUmbral(4, 2));
        assertTrue(Mayoria.cumpleUmbral(7, 2));
        assertFalse(Mayoria.cumpleUmbral(7, 3));
    }

    private static Map<String, Voto> votos(Voto a, Voto b, Voto c, Voto d) {
        Map<String, Voto> votos = new LinkedHashMap<>();
        votos.put("a", a);
        votos.put("b", b);
        votos.put("c", c);
        votos.put("d", d);
        return votos;
    }
}
