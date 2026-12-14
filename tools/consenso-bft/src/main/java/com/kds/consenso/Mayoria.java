package com.kds.consenso;

import java.util.Map;

/** Mayoría estricta: con 4 votos hace falta al menos 3 SI para aprobar. */
public final class Mayoria {

    private Mayoria() {
    }

    public static Voto decidir(Map<String, Voto> recibidos) {
        if (recibidos.isEmpty()) {
            throw new IllegalArgumentException("No hay votos");
        }
        long si = recibidos.values().stream().filter(voto -> voto == Voto.SI).count();
        return si * 2 > recibidos.size() ? Voto.SI : Voto.NO;
    }

    public static boolean cumpleUmbral(int nodos, int bizantinos) {
        return nodos >= 3L * bizantinos + 1;
    }
}
