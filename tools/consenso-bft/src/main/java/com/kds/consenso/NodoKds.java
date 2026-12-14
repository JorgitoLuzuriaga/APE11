package com.kds.consenso;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Nodo del KDS que participa en la votación.
 * Un nodo honesto envía el mismo voto a todos. Un nodo bizantino puede
 * enviar SI a unos destinatarios y NO a otros.
 */
public final class NodoKds {

    private final String nombre;
    private final boolean coordinador;
    private final Voto votoHonesto;
    private boolean bizantino;
    private Map<String, Voto> votosPorDestinatario = Map.of();

    public NodoKds(String nombre, boolean coordinador, Voto votoHonesto) {
        this.nombre = nombre;
        this.coordinador = coordinador;
        this.votoHonesto = votoHonesto;
    }

    public String nombre() {
        return nombre;
    }

    public boolean coordinador() {
        return coordinador;
    }

    public boolean bizantino() {
        return bizantino;
    }

    public Voto votoHonesto() {
        return votoHonesto;
    }

    public void honesto() {
        this.bizantino = false;
        this.votosPorDestinatario = Map.of();
    }

    /** Plan de equivocación: voto distinto según quién pregunta. */
    public void bizantino(Map<String, Voto> votosPorDestinatario) {
        this.bizantino = true;
        this.votosPorDestinatario = new LinkedHashMap<>(votosPorDestinatario);
    }

    public Voto emitir(String destinatario) {
        if (!bizantino) {
            return votoHonesto;
        }
        Voto voto = votosPorDestinatario.get(destinatario);
        if (voto == null) {
            throw new IllegalStateException(
                    nombre + " es bizantino y no tiene voto para " + destinatario);
        }
        return voto;
    }
}
