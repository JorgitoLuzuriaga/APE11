package com.kds.consenso;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Nodos del trabajo final y rondas de "Aprobar transacción".
 * El voto honesto es SI: el pedido es válido. Un nodo bizantino
 * cambia el voto según el destinatario.
 */
public final class Escenarios {

    public static final String DECISION = "Aprobar transacción";
    public static final String COORDINADOR = "api-gateway";

    public static final List<String> NODOS = List.of(
            "api-gateway",
            "ms-menu",
            "ms-pedidos",
            "ms-display-cocina");

    private Escenarios() {
    }

    public static List<NodoKds> nodosBase() {
        List<NodoKds> nodos = new ArrayList<>();
        for (String nombre : NODOS) {
            nodos.add(new NodoKds(nombre, nombre.equals(COORDINADOR), Voto.SI));
        }
        return nodos;
    }

    public static List<ResultadoRonda> ejecutarTodo() {
        List<ResultadoRonda> rondas = new ArrayList<>();
        rondas.addAll(sinFallas());
        rondas.addAll(unaFalla());
        rondas.addAll(dosFallas());
        return rondas;
    }

    private static List<ResultadoRonda> sinFallas() {
        List<ResultadoRonda> rondas = new ArrayList<>();
        for (int numero = 1; numero <= 3; numero++) {
            List<NodoKds> nodos = nodosBase();
            rondas.add(ResultadoRonda.de(
                    0,
                    numero,
                    "Todos los nodos honestos votan SI",
                    nodos));
        }
        return rondas;
    }

    private static List<ResultadoRonda> unaFalla() {
        String bizantino = "ms-display-cocina";
        List<Map<String, Voto>> planes = List.of(
                plan(Voto.SI, Voto.SI, Voto.NO, Voto.NO),
                plan(Voto.NO, Voto.SI, Voto.SI, Voto.SI),
                plan(Voto.NO, Voto.NO, Voto.NO, Voto.NO));
        List<String> textos = List.of(
                "Cocina envía SI al gateway y a menú, y NO a pedidos y a sí misma",
                "Cocina envía NO solo al coordinador y SI al resto",
                "Cocina envía NO a los cuatro nodos");
        return rondasCon(1, bizantino, null, planes, textos);
    }

    private static List<ResultadoRonda> dosFallas() {
        List<ResultadoRonda> rondas = new ArrayList<>();
        rondas.add(rondaDos(
                1,
                "Pedidos y cocina envían NO a todos",
                plan(Voto.NO, Voto.NO, Voto.NO, Voto.NO),
                plan(Voto.NO, Voto.NO, Voto.NO, Voto.NO)));
        rondas.add(rondaDos(
                2,
                "Pedidos y cocina envían votos contradictorios al gateway y a menú",
                plan(Voto.NO, Voto.SI, Voto.NO, Voto.SI),
                plan(Voto.NO, Voto.NO, Voto.SI, Voto.NO)));
        rondas.add(rondaDos(
                3,
                "La equivocación no alcanza a separar a los nodos honestos",
                plan(Voto.SI, Voto.SI, Voto.NO, Voto.NO),
                plan(Voto.NO, Voto.SI, Voto.NO, Voto.SI)));
        return rondas;
    }

    private static ResultadoRonda rondaDos(
            int numero,
            String descripcion,
            Map<String, Voto> pedidos,
            Map<String, Voto> cocina) {
        List<NodoKds> nodos = nodosBase();
        nodo(nodos, "ms-pedidos").bizantino(pedidos);
        nodo(nodos, "ms-display-cocina").bizantino(cocina);
        return ResultadoRonda.de(2, numero, descripcion, nodos);
    }

    private static List<ResultadoRonda> rondasCon(
            int fallas,
            String bizantino,
            String bizantinoExtra,
            List<Map<String, Voto>> planes,
            List<String> textos) {
        List<ResultadoRonda> rondas = new ArrayList<>();
        for (int i = 0; i < planes.size(); i++) {
            List<NodoKds> nodos = nodosBase();
            nodo(nodos, bizantino).bizantino(planes.get(i));
            if (bizantinoExtra != null) {
                nodo(nodos, bizantinoExtra).bizantino(planes.get(i));
            }
            rondas.add(ResultadoRonda.de(fallas, i + 1, textos.get(i), nodos));
        }
        return rondas;
    }

    /** Orden de destinatarios: gateway, menú, pedidos, cocina. */
    private static Map<String, Voto> plan(Voto gateway, Voto menu, Voto pedidos, Voto cocina) {
        Map<String, Voto> votos = new LinkedHashMap<>();
        votos.put("api-gateway", gateway);
        votos.put("ms-menu", menu);
        votos.put("ms-pedidos", pedidos);
        votos.put("ms-display-cocina", cocina);
        return votos;
    }

    private static NodoKds nodo(List<NodoKds> nodos, String nombre) {
        return nodos.stream()
                .filter(nodo -> nodo.nombre().equals(nombre))
                .findFirst()
                .orElseThrow();
    }
}
