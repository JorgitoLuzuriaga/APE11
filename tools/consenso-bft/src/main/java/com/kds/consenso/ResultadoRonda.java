package com.kds.consenso;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Votos que recibió cada nodo y la decisión local de cada uno. */
public record ResultadoRonda(
        int fallasBizantinas,
        int numero,
        String descripcion,
        List<String> bizantinos,
        Map<String, Map<String, Voto>> votosRecibidos,
        Map<String, Voto> decisionPorNodo,
        String coordinador,
        Voto decisionCoordinador,
        boolean honestosCoinciden,
        boolean decisionCorrecta,
        boolean inconsistencia) {

    public static ResultadoRonda de(
            int fallas,
            int numero,
            String descripcion,
            List<NodoKds> nodos) {
        Map<String, Map<String, Voto>> votosRecibidos = new LinkedHashMap<>();
        Map<String, Voto> decisiones = new LinkedHashMap<>();
        String coordinador = null;

        for (NodoKds receptor : nodos) {
            Map<String, Voto> recibidos = new LinkedHashMap<>();
            for (NodoKds emisor : nodos) {
                recibidos.put(emisor.nombre(), emisor.emitir(receptor.nombre()));
            }
            votosRecibidos.put(receptor.nombre(), recibidos);
            decisiones.put(receptor.nombre(), Mayoria.decidir(recibidos));
            if (receptor.coordinador()) {
                coordinador = receptor.nombre();
            }
        }
        if (coordinador == null) {
            throw new IllegalStateException("No hay coordinador en la ronda");
        }

        Voto primeraHonesta = null;
        boolean honestosCoinciden = true;
        boolean hayHonesto = false;
        for (NodoKds nodo : nodos) {
            if (nodo.bizantino()) {
                continue;
            }
            hayHonesto = true;
            Voto decision = decisiones.get(nodo.nombre());
            if (primeraHonesta == null) {
                primeraHonesta = decision;
            } else if (decision != primeraHonesta) {
                honestosCoinciden = false;
            }
        }
        if (!hayHonesto) {
            throw new IllegalStateException("La ronda no tiene nodos honestos");
        }

        boolean todosIguales = decisiones.values().stream().distinct().count() == 1;
        boolean decisionCorrecta = honestosCoinciden && primeraHonesta == Voto.SI;

        return new ResultadoRonda(
                fallas,
                numero,
                descripcion,
                nodos.stream().filter(NodoKds::bizantino).map(NodoKds::nombre).toList(),
                votosRecibidos,
                decisiones,
                coordinador,
                decisiones.get(coordinador),
                honestosCoinciden,
                decisionCorrecta,
                !todosIguales);
    }
}
