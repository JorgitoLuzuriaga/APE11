package com.kds.consenso;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Parte práctica del APE11 sobre el KDS ya desplegado.
 * Comprueba el coordinador vivo y ejecuta las rondas de consenso.
 */
public final class ConsensoApplication {

    public static void main(String[] args) throws Exception {
        String base = System.getenv().getOrDefault("KDS_BASE_URL", "http://localhost:8080");
        Path salida = Path.of(System.getenv().getOrDefault("KDS_DIR_RESULTADOS", "resultados"));
        Files.createDirectories(salida);

        String salud = consultar(base + "/actuator/health");
        if (!salud.contains("UP")) {
            throw new IllegalStateException(
                    "El coordinador " + base + " no está activo. Salud: " + salud);
        }

        List<ResultadoRonda> rondas = Escenarios.ejecutarTodo();
        String registro = texto(base, salud, rondas);
        Files.writeString(salida.resolve("registro.txt"), registro, StandardCharsets.UTF_8);
        Files.writeString(salida.resolve("informe.html"), html(base, salud, rondas), StandardCharsets.UTF_8);
        GraficaResultados.guardar(rondas, salida.resolve("comparacion.png"));
        System.out.print(registro);
        System.out.println("Archivos en " + salida.toAbsolutePath());
    }

    static String consultar(String url) throws IOException, InterruptedException {
        HttpClient cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(8))
                .GET()
                .build();
        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        return respuesta.statusCode() + " " + respuesta.body();
    }

    static String texto(String base, String salud, List<ResultadoRonda> rondas) {
        StringBuilder salida = new StringBuilder();
        salida.append("PARTE 1. Recuperación del escenario anterior\n");
        salida.append("Sistema: KDS (trabajo final)\n");
        salida.append("Coordinador activo: ").append(Escenarios.COORDINADOR).append('\n');
        salida.append("URL: ").append(base).append('\n');
        salida.append("Salud: ").append(salud.replace('\n', ' ')).append('\n');
        salida.append("Nodos (").append(Escenarios.NODOS.size()).append("): ")
                .append(String.join(", ", Escenarios.NODOS)).append('\n');
        salida.append("Decisión: ").append(Escenarios.DECISION).append('\n');
        salida.append("Voto honesto: SI, porque el pedido es válido.\n");
        salida.append("Regla: mayoría estricta. Con 4 votos se aprueba solo con 3 o más SI.\n\n");

        for (ResultadoRonda ronda : rondas) {
            salida.append("---- f=").append(ronda.fallasBizantinas())
                    .append(" ronda ").append(ronda.numero()).append(" ----\n");
            salida.append(ronda.descripcion()).append('\n');
            salida.append("Bizantinos: ")
                    .append(ronda.bizantinos().isEmpty() ? "(ninguno)" : String.join(", ", ronda.bizantinos()))
                    .append('\n');
            salida.append("N >= 3f+1: ")
                    .append(Mayoria.cumpleUmbral(Escenarios.NODOS.size(), ronda.fallasBizantinas()) ? "sí" : "no")
                    .append(" (").append(Escenarios.NODOS.size()).append(" >= ")
                    .append(3 * ronda.fallasBizantinas() + 1).append(")\n");
            for (String receptor : Escenarios.NODOS) {
                salida.append("  ").append(receptor).append(" recibe");
                ronda.votosRecibidos().get(receptor).forEach((emisor, voto) ->
                        salida.append(" ").append(corto(emisor)).append("=").append(voto));
                salida.append(" -> ").append(ronda.decisionPorNodo().get(receptor)).append('\n');
            }
            salida.append("Decisión del coordinador: ").append(ronda.decisionCoordinador()).append('\n');
            salida.append("Honestos coinciden: ").append(ronda.honestosCoinciden() ? "sí" : "no").append('\n');
            salida.append("Decisión correcta: ").append(ronda.decisionCorrecta() ? "sí" : "no").append('\n');
            salida.append("Inconsistencia entre nodos: ").append(ronda.inconsistencia() ? "sí" : "no").append("\n\n");
        }
        return salida.toString();
    }

    private static String html(String base, String salud, List<ResultadoRonda> rondas) {
        String momento = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        StringBuilder cuerpo = new StringBuilder();
        cuerpo.append("""
                <!DOCTYPE html>
                <html lang="es">
                <head>
                <meta charset="utf-8">
                <title>Consenso BFT del KDS</title>
                <style>
                html { color-scheme: light; background: #ffffff; }
                body { font-family: Georgia, serif; margin: 32px auto; max-width: 980px; background: #ffffff; color: #1c2430; }
                h1 { font-size: 28px; margin-bottom: 0; }
                h2 { margin-top: 28px; border-bottom: 2px solid #1f6f54; padding-bottom: 4px; }
                table { border-collapse: collapse; width: 100%; margin: 12px 0 20px; }
                th, td { border: 1px solid #c9d0d8; padding: 6px 8px; text-align: left; font-size: 14px; }
                th { background: #eef4f1; }
                .si { color: #1f6f54; font-weight: 700; }
                .no { color: #9b2c2c; font-weight: 700; }
                .aviso { background: #fff6e8; padding: 10px 12px; }
                code { font-family: ui-monospace, monospace; }
                </style>
                </head>
                <body>
                """);
        cuerpo.append("<h1>Consenso y fallas bizantinas en el KDS</h1>");
        cuerpo.append("<p>Registro del ").append(momento).append("</p>");
        cuerpo.append("<h2>Coordinador activo</h2><table>");
        fila(cuerpo, "Sistema", "Trabajo final KDS");
        fila(cuerpo, "Coordinador", Escenarios.COORDINADOR);
        fila(cuerpo, "URL", base);
        fila(cuerpo, "Salud", escapar(salud));
        fila(cuerpo, "Nodos", String.join(", ", Escenarios.NODOS));
        fila(cuerpo, "Decisión", Escenarios.DECISION);
        cuerpo.append("</table>");
        cuerpo.append("<p class=\"aviso\">Cada nodo pide el voto de los otros cuatro componentes. ")
                .append("El voto honesto es SI. Un nodo bizantino puede contestar SI a unos y NO a otros. ")
                .append("Se aprueba solo con mayoría estricta: 3 o más SI.</p>");

        int fallaActual = -1;
        for (ResultadoRonda ronda : rondas) {
            if (ronda.fallasBizantinas() != fallaActual) {
                fallaActual = ronda.fallasBizantinas();
                String tituloFallas = fallaActual == 1 ? "1 nodo bizantino" : fallaActual + " nodos bizantinos";
                cuerpo.append("<h2>").append(tituloFallas).append("</h2>");
                cuerpo.append("<p>N ≥ 3f+1: ")
                        .append(Mayoria.cumpleUmbral(4, fallaActual) ? "se cumple" : "no se cumple")
                        .append(" (4 ≥ ").append(3 * fallaActual + 1).append(").</p>");
            }
            cuerpo.append("<h3>Ronda ").append(ronda.numero()).append(". ")
                    .append(escapar(ronda.descripcion())).append("</h3>");
            cuerpo.append("<table><tr><th>Quien recibe</th>");
            for (String emisor : Escenarios.NODOS) {
                cuerpo.append("<th>").append(escapar(corto(emisor))).append("</th>");
            }
            cuerpo.append("<th>Decisión</th></tr>");
            for (String receptor : Escenarios.NODOS) {
                cuerpo.append("<tr><td>").append(escapar(receptor)).append("</td>");
                for (String emisor : Escenarios.NODOS) {
                    Voto voto = ronda.votosRecibidos().get(receptor).get(emisor);
                    cuerpo.append("<td class=\"").append(voto == Voto.SI ? "si" : "no").append("\">")
                            .append(voto).append("</td>");
                }
                Voto decision = ronda.decisionPorNodo().get(receptor);
                cuerpo.append("<td class=\"").append(decision == Voto.SI ? "si" : "no").append("\">")
                        .append(decision).append("</td></tr>");
            }
            cuerpo.append("</table><p>Coordinador: <strong>")
                    .append(ronda.decisionCoordinador())
                    .append("</strong>. Honestos coinciden: ")
                    .append(ronda.honestosCoinciden() ? "sí" : "no")
                    .append(". Decisión correcta: ")
                    .append(ronda.decisionCorrecta() ? "sí" : "no")
                    .append(". Inconsistencia: ")
                    .append(ronda.inconsistencia() ? "sí" : "no")
                    .append(".</p>");
        }
        cuerpo.append("<h2>Comparación</h2><img src=\"comparacion.png\" alt=\"Comparación de rondas\" width=\"960\">");
        cuerpo.append("</body></html>");
        return cuerpo.toString();
    }

    private static void fila(StringBuilder html, String etiqueta, String valor) {
        html.append("<tr><th>").append(escapar(etiqueta)).append("</th><td>")
                .append(escapar(valor)).append("</td></tr>");
    }

    private static String corto(String nombre) {
        return switch (nombre) {
            case "api-gateway" -> "gateway";
            case "ms-menu" -> "menu";
            case "ms-pedidos" -> "pedidos";
            case "ms-display-cocina" -> "cocina";
            default -> nombre;
        };
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
