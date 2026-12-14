#!/usr/bin/env python3
"""Informe Word del APE11 a partir de los resultados del experimento."""

from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.shared import Cm, Inches, Pt, RGBColor

BASE = Path(__file__).resolve().parent
RESULTADOS = BASE / "resultados"
CAPTURAS = RESULTADOS / "capturas"
SALIDA = Path("/home/jorgeluzuriaga/Desktop/Jorge_Luzuriaga_APE11_Informe.docx")
COPIA = Path("/home/jorgeluzuriaga/Desktop/kds-microservicios-trabajo/docs/Jorge_Luzuriaga_APE11_Informe.docx")


def titulo(doc, texto):
    p = doc.add_heading(texto, level=1)
    return p


def sub(doc, texto):
    return doc.add_heading(texto, level=2)


def parrafo(doc, texto):
    p = doc.add_paragraph(texto)
    p.paragraph_format.space_after = Pt(8)
    p.paragraph_format.space_before = Pt(2)
    return p


def viñeta(doc, texto):
    return doc.add_paragraph(texto, style="List Bullet")


def caption(doc, texto):
    p = doc.add_paragraph(texto)
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    for run in p.runs:
        run.italic = True
        run.font.size = Pt(10)
        run.font.color.rgb = RGBColor(0x44, 0x4C, 0x56)
    return p


def imagen(doc, ruta, ancho=6.3):
    doc.add_picture(str(ruta), width=Inches(ancho))
    doc.paragraphs[-1].alignment = WD_ALIGN_PARAGRAPH.CENTER


def tabla(doc, encabezados, filas):
    table = doc.add_table(rows=1, cols=len(encabezados))
    table.style = "Table Grid"
    for i, texto in enumerate(encabezados):
        table.rows[0].cells[i].text = texto
    for fila in filas:
        celdas = table.add_row().cells
        for i, texto in enumerate(fila):
            celdas[i].text = texto
    doc.add_paragraph()
    return table


def main():
    doc = Document()
    seccion = doc.sections[0]
    seccion.top_margin = Cm(1.8)
    seccion.bottom_margin = Cm(1.8)
    seccion.left_margin = Cm(2.0)
    seccion.right_margin = Cm(2.0)
    normal = doc.styles["Normal"]
    normal.font.name = "Calibri"
    normal.font.size = Pt(11)

    portada = doc.add_paragraph("FEIRNNR — Carrera de Computación")
    portada.alignment = WD_ALIGN_PARAGRAPH.CENTER
    titulo_doc = doc.add_heading("Reporte técnico de actividades práctico-experimentales Nro. 11", level=0)
    titulo_doc.alignment = WD_ALIGN_PARAGRAPH.CENTER

    titulo(doc, "1. Datos de identificación del estudiante y la práctica")
    tabla(doc, ["Campo", "Dato"], [
        ["Estudiante", "Jorge Luis Luzuriaga Betancourt"],
        ["Asignatura", "Desarrollo Basado en Plataformas"],
        ["Ciclo", "6A"],
        ["Unidad", "Dos"],
        ["Resultado de aprendizaje", "R3. Explica por qué los sistemas distribuidos no pueden ser simultáneamente consistentes, disponibles y tolerantes a particiones."],
        ["Práctica", "11"],
        ["Título", "Tolerancia a fallas bizantinas (Byzantine Fault Tolerance)"],
        ["Docente", "José O. Guamán Q."],
        ["Fechas", "8 y 11 de diciembre de 2026"],
        ["Horario", "Martes 10h30–11h30 y viernes 07h30–09h30"],
        ["Lugar", "Aula"],
        ["Tiempo planificado", "3 horas"],
    ])

    titulo(doc, "2. Objetivos de la práctica")
    parrafo(doc, "Analizar el comportamiento del KDS, el trabajo final de la asignatura, ante fallas bizantinas y observar un mecanismo simple de consenso por votación.")
    viñeta(doc, "Recuperar el sistema distribuido ya implementado y comprobar que el coordinador está activo.")
    viñeta(doc, "Hacer que los cuatro componentes del KDS voten la decisión «Aprobar transacción».")
    viñeta(doc, "Introducir nodos que envían SI a unos destinatarios y NO a otros.")
    viñeta(doc, "Comparar 0, 1 y 2 nodos bizantinos con el límite N ≥ 3f+1.")

    titulo(doc, "3. Materiales, equipos y herramientas")
    viñeta(doc, "Código del trabajo final KDS, en esta carpeta: api-gateway, ms-menu, ms-pedidos y ms-display-cocina, con sus frontends, PostgreSQL y RabbitMQ.")
    viñeta(doc, "Computador personal con Linux, Docker Compose y Java 21.")
    viñeta(doc, "Herramienta tools/consenso-bft, escrita en Java sobre el propio proyecto. Genera el registro, el informe HTML y la gráfica con JFreeChart 1.5.6.")
    viñeta(doc, "Navegador para las capturas del sistema en ejecución y de las rondas.")

    titulo(doc, "4. Procedimiento ejecutado")
    sub(doc, "Parte 1. Recuperación del escenario anterior")
    parrafo(doc, "Se levantó el trabajo final con docker compose -f compose.integration.yaml up -d. El API Gateway quedó en estado healthy. La consulta GET http://localhost:8080/actuator/health respondió 200 y status UP. Los tres frontends respondieron en los puertos 5174 (menú), 5175 (cocina) y 5176 (pedidos). El coordinador activo del escenario es api-gateway: es el único punto de entrada y los frontends no arrancan hasta que ese servicio está sano. Los cuatro nodos del experimento son api-gateway, ms-menu, ms-pedidos y ms-display-cocina.")
    sub(doc, "Parte 2. Consenso simple")
    parrafo(doc, "La decisión puesta a votación fue «Aprobar transacción»: aceptar un pedido válido del KDS. El voto honesto de cada nodo es SI. Cada nodo pide el voto de los cuatro componentes, incluido el propio. El coordinador api-gateway reúne los votos de su vista y anuncia SI solo si hay mayoría estricta, es decir 3 o más SI de 4. Un empate 2 a 2 se resuelve como NO: no se aprueba la transacción sin mayoría.")
    sub(doc, "Parte 3. Fallas bizantinas")
    parrafo(doc, "Se eligieron dos nodos del flujo del pedido, ms-pedidos y ms-display-cocina, como bizantinos. Un nodo bizantino no se cae: contesta, pero el voto depende de quién pregunta. Puede enviar SI al gateway y NO a menú en la misma ronda. Se ejecutaron tres rondas con esos dos nodos y se registraron los votos recibidos por cada componente, la decisión del coordinador y si las decisiones coincidían.")
    sub(doc, "Parte 4. Tolerancia")
    parrafo(doc, "Las mismas tres rondas se repitieron con 0 nodos bizantinos y con un solo nodo bizantino (ms-display-cocina). En cada caso se contrastó el resultado con N ≥ 3f+1. Con N = 4 el sistema tolera f = 1, porque 4 ≥ 3(1)+1. No tolera f = 2, porque harían falta 7 nodos.")

    titulo(doc, "5. Resultados")
    sub(doc, "Sistema recuperado y coordinador")
    imagen(doc, CAPTURAS / "03-menu.png", 6.2)
    caption(doc, "Figura 1. Frontend de menú del KDS en http://localhost:5174. El sistema del trabajo final está en marcha.")
    imagen(doc, CAPTURAS / "04-cocina.png", 6.2)
    caption(doc, "Figura 2. Frontend de cocina en http://localhost:5175.")
    imagen(doc, CAPTURAS / "05-pedidos.png", 6.2)
    caption(doc, "Figura 3. Frontend de pedidos en http://localhost:5176.")
    imagen(doc, CAPTURAS / "02-registro-coordinador.png", 6.2)
    caption(doc, "Figura 4. Registro del coordinador activo: api-gateway, salud UP, y primera ronda sin fallas.")

    parrafo(doc, "Coordinador registrado: api-gateway, contenedor kds-microservicios-trabajo-api-gateway-1, http://localhost:8080, estado UP.")

    sub(doc, "Comparación de 0, 1 y 2 nodos bizantinos")
    tabla(doc, ["f", "N ≥ 3f+1", "Rondas", "Honestos de acuerdo", "Decisión correcta (SI)", "Inconsistencia"], [
        ["0", "Sí (4 ≥ 1)", "3", "3 de 3", "3 de 3", "No"],
        ["1", "Sí (4 ≥ 4)", "3", "3 de 3", "3 de 3", "No"],
        ["2", "No (4 ≥ 7)", "3", "2 de 3", "1 de 3", "Sí, rondas 2 y 3"],
    ])
    imagen(doc, RESULTADOS / "comparacion.png", 6.2)
    caption(doc, "Figura 5. Rondas en las que los nodos honestos acordaron y en las que la decisión fue la correcta (SI). JFreeChart.")

    sub(doc, "Cero nodos bizantinos")
    parrafo(doc, "En las tres rondas los cuatro nodos enviaron SI a todos. Cada vista fue gateway=SI, menu=SI, pedidos=SI, cocina=SI. El coordinador decidió SI. No hubo inconsistencias. La transacción se aprueba.")

    sub(doc, "Un nodo bizantino: ms-display-cocina")
    parrafo(doc, "Cocina cambió el voto según el destinatario. En la ronda 1 envió SI al gateway y a menú, y NO a pedidos y a sí misma. En la ronda 2 envió NO solo al coordinador. En la ronda 3 envió NO a los cuatro. En los tres casos cada nodo honesto siguió viendo al menos tres SI, así que la mayoría estricta se mantuvo. El coordinador decidió SI en las tres rondas. Un solo mentiroso no alcanza para cambiar el resultado cuando N = 4.")

    sub(doc, "Dos nodos bizantinos: ms-pedidos y ms-display-cocina")
    parrafo(doc, "Ronda 1. Los dos nodos enviaron NO a todos. El gateway y menú, que son honestos, votaron SI. Cada receptor vio 2 SI y 2 NO. El empate se resuelve como NO. Los cuatro nodos anunciaron la misma decisión, pero esa decisión no es la de los nodos honestos: la transacción válida se rechazó. Hay acuerdo y, al mismo tiempo, falla la validez.")
    parrafo(doc, "Ronda 2. Pedidos envió NO al gateway y SI a menú. Cocina envió NO al gateway y NO a menú. El gateway recibió SI, SI, NO, NO y decidió NO. Menú recibió SI, SI, SI, NO y decidió SI. Los dos nodos honestos no coinciden. El coordinador anuncia un rechazo que menú no comparte. Esta es la inconsistencia que produce un mensaje contradictorio cuando se supera el límite.")
    parrafo(doc, "Ronda 3. La equivocación no separó a los honestos: gateway y menú decidieron SI. Pedidos, que es bizantino, armó una vista 2 a 2 y decidió NO. El sistema muestra dos decisiones distintas aunque la pareja honesta esté de acuerdo. Por eso una ronda que «sale bien» no demuestra que dos fallas sean tolerables.")
    imagen(doc, CAPTURAS / "06-ronda-contradictoria.png", 6.2)
    caption(doc, "Figura 6. Tres rondas con pedidos y cocina bizantinos. En la ronda 2 el gateway decide NO y menú decide SI.")

    sub(doc, "Lectura del límite N ≥ 3f+1")
    parrafo(doc, "Con 4 nodos el límite se cumple para f = 0 y f = 1, y los resultados lo confirman: la mayoría honesta aprobó la transacción en las seis rondas. Para f = 2 el límite exige 7 nodos. Con 4, las rondas muestran las dos roturas esperadas: ponerse de acuerdo en un valor que ningún honesto propuso, o no ponerse de acuerdo.")

    titulo(doc, "6. Preguntas de control")
    sub(doc, "¿Qué es una falla bizantina?")
    parrafo(doc, "Es una falla arbitraria. El nodo puede detenerse, tardar, alterar datos o, como en este experimento, enviar SI a unos componentes y NO a otros en la misma ronda. No basta con suponer que quien falla se queda callado.")

    sub(doc, "¿Por qué son más complejas que las fallas por caída?")
    parrafo(doc, "En una caída el nodo deja de responder y los demás pueden detectarlo por tiempo de espera. Un nodo bizantino sigue respondiendo. Cada receptor puede tener una historia distinta y ninguna de las dos está vacía, así que un tiempo de espera no delata la falla. Hace falta redundancia suficiente para que la mayoría honesta imponga una sola decisión.")

    sub(doc, "¿Qué representa la expresión N ≥ 3f+1?")
    parrafo(doc, "Es el número mínimo de nodos para tolerar f fallas bizantinas con mensajes orales, sin firmas. Hacen falta más de dos tercios de nodos honestos: los f mentirosos no deben poder igualar ni superar a los honestos aunque cuenten historias distintas. De ahí el 3f y el nodo adicional.")

    sub(doc, "¿Cuántos nodos bizantinos puede tolerar un sistema de 7 nodos?")
    parrafo(doc, "Dos. Con N = 7, 3f+1 ≤ 7 implica f ≤ 2. Un tercer nodo bizantino ya exigiría 10 nodos.")

    sub(doc, "¿Qué papel cumple el coordinador?")
    parrafo(doc, "En el algoritmo Bully el coordinador es el proceso activo de mayor identificador: los demás lo reconocen y deja de haber dos jefes. En un consenso simple ese jefe recoge los votos y anuncia la decisión. En este trabajo final ese papel lo cumple el API Gateway, verificado en la parte 1. Recoge la vista de votos de la transacción y anuncia SI o NO. La ronda 2 con dos bizantinos muestra el límite de ese papel: el anuncio del coordinador puede no coincidir con lo que decidió otro nodo honesto.")

    sub(doc, "¿Cómo afectan los mensajes contradictorios al consenso?")
    parrafo(doc, "Hacen que dos nodos honestos armen totales distintos. En la ronda 2, pedidos dijo NO al gateway y SI a menú, y cocina dijo NO a los dos. El gateway sumó 2 SI y menú sumó 3 SI. Uno rechaza la transacción y el otro la aprueba. Sin una sola decisión, el pedido no puede pasar de caja a cocina de forma coherente.")

    sub(doc, "¿Qué diferencias hay entre el consenso tradicional y el consenso BFT?")
    parrafo(doc, "El consenso tradicional, por ejemplo Raft o Paxos, asume fallas de caída: un nodo se detiene o se retrasa, pero no miente. Suele bastar una mayoría simple, N ≥ 2f+1. El consenso bizantino asume mensajes arbitrarios. Exige más nodos, N ≥ 3f+1, más intercambio de mensajes y, en las versiones prácticas como PBFT, varias fases para que la mayoría honesta descarte las historias contradictorias.")

    sub(doc, "¿Qué aplicaciones reales usan tolerancia a fallas bizantinas?")
    parrafo(doc, "Las cadenas de bloques con permiso y los protocolos de réplica como PBFT, Tendermint y HotStuff. También sistemas en los que un componente puede estar comprometido o defectuoso de forma arbitraria, no solo apagado: réplica de bases críticas y algunos sistemas de control en los que un sensor puede informar un valor falso.")

    sub(doc, "¿Qué ocurre cuando el número de nodos bizantinos supera el límite?")
    parrafo(doc, "El acuerdo deja de estar garantizado. En el KDS, con 2 bizantinos y 4 nodos, una ronda rechazó una transacción válida porque el empate se resolvió como NO, y otra ronda produjo dos decisiones a la vez. A partir de ese punto no se puede confiar en que la mayoría honesta imponga un único resultado correcto.")

    sub(doc, "¿Cuál es la relación entre disponibilidad, consistencia y tolerancia a fallas?")
    parrafo(doc, "Un sistema distribuido, ante una partición, no puede ofrecer al mismo tiempo consistencia fuerte y disponibilidad total. La tolerancia a fallas bizantinas añade otra restricción: parte de los mensajes pueden ser mentira, no solo ausencia. Para conservar una decisión consistente hace falta la holgura N ≥ 3f+1, y eso cuesta más nodos y más mensajes, es decir latencia y menos disponibilidad ante caídas. En el KDS el gateway concentra la decisión y mejora la simplicidad, pero es un único punto: si el coordinador no está, las estaciones no entran. El experimento muestra que, además, con dos mentirosos ese coordinador ya no garantiza una decisión única.")

    titulo(doc, "7. Conclusiones")
    viñeta(doc, "El escenario del trabajo final se recuperó con el API Gateway como coordinador activo y con menú, pedidos y cocina en ejecución.")
    viñeta(doc, "Con 0 y con 1 nodo bizantino, los cuatro componentes aprobaron la transacción en todas las rondas. La mayoría honesta alcanzó consenso dentro del límite N ≥ 3f+1.")
    viñeta(doc, "Con 2 nodos bizantinos el límite no se cumple. Los mensajes contradictorios hicieron que el gateway y menú decidieran distinto, y una mentira uniforme hizo que todos rechazaran una transacción que los honestos querían aprobar.")
    viñeta(doc, "El coordinador ordena la recolección de votos, pero no corrige por sí solo una falla bizantina. Si los receptores no ven los mismos mensajes, el anuncio del coordinador es solo una de las vistas.")

    titulo(doc, "8. Recomendaciones")
    viñeta(doc, "Para tolerar los dos nodos que en este experimento pueden mentir, el KDS necesitaría al menos 7 réplicas votantes, no 4 componentes.")
    viñeta(doc, "Conviene no dejar la aprobación de un pedido en un único anuncio del gateway si se sospecha de mensajes alterados. Una comprobación entre réplicas honestas, o mensajes firmados, permitiría detectar que pedidos y cocina no contaron la misma historia.")
    viñeta(doc, "En una práctica siguiente se puede pasar de esta votación de una ronda a un protocolo por fases, del estilo de PBFT, y medir cuántos mensajes cuesta recuperar la decisión única.")

    titulo(doc, "9. Declaración de uso de IA")
    parrafo(doc, "En el avance del martes 8 de diciembre la actividad se limitó a recuperar el trabajo final. Para la práctica completa del viernes 11 de diciembre se utilizó asistencia de inteligencia artificial en la implementación del experimento, su ejecución y la redacción de este informe. Los resultados numéricos salen de esa ejecución y de las pruebas automáticas del módulo. El estudiante debe revisar el informe antes de entregarlo.")

    titulo(doc, "10. Bibliografía")
    parrafo(doc, "[1] J. O. Guamán Q., «Guía de actividades práctico-experimentales Nro. 11: Tolerancia a fallas bizantinas», Carrera de Computación, Universidad Nacional de Loja, Loja, Ecuador, 2026.")
    parrafo(doc, "[2] L. Lamport, R. Shostak y M. Pease, «The Byzantine generals problem», ACM Trans. Program. Lang. Syst., vol. 4, n.º 3, pp. 382-401, jul. 1982.")
    parrafo(doc, "[3] M. Castro y B. Liskov, «Practical Byzantine fault tolerance», en Proc. 3rd Symp. Operating Systems Design and Implementation (OSDI), New Orleans, LA, EE. UU., 1999, pp. 173-186.")
    parrafo(doc, "[4] S. Gilbert y N. Lynch, «Brewer's conjecture and the feasibility of consistent, available, partition-tolerant web services», ACM SIGACT News, vol. 33, n.º 2, pp. 51-59, jun. 2002.")
    parrafo(doc, "[5] A. S. Tanenbaum y M. van Steen, Sistemas distribuidos: principios y paradigmas, 2.ª ed. México: Pearson Educación, 2008.")
    parrafo(doc, "[6] G. Coulouris, J. Dollimore, T. Kindberg y G. Blair, Distributed Systems: Concepts and Design, 5.ª ed. Boston, MA, EE. UU.: Addison-Wesley, 2011.")

    titulo(doc, "11. Anexos")
    parrafo(doc, "El experimento vive en el trabajo final, carpeta tools/consenso-bft. Para repetirlo, con el stack ya levantado:")
    parrafo(doc, "docker compose -f compose.integration.yaml up -d")
    parrafo(doc, "cd tools/consenso-bft && ./run.sh")
    parrafo(doc, "La salida queda en tools/consenso-bft/resultados: registro.txt, informe.html y comparacion.png. Las pruebas MayoriaTest y EscenariosTest fijan la regla de mayoría estricta y los resultados de las nueve rondas.")
    parrafo(doc, "Nodos y voto honesto: api-gateway (coordinador), ms-menu, ms-pedidos y ms-display-cocina. Todos votan SI si son honestos, porque el pedido de prueba es válido. La decisión local es SI solo cuando los SI recibidos son más de la mitad.")
    imagen(doc, CAPTURAS / "07-grafica.png", 6.2)
    caption(doc, "Figura 7. Captura de la gráfica al final del registro de rondas, junto con la ronda en la que la equivocación no separa a los nodos honestos.")

    COPIA.parent.mkdir(parents=True, exist_ok=True)
    doc.save(SALIDA)
    doc.save(COPIA)
    print(SALIDA)
    print(COPIA)


if __name__ == "__main__":
    main()
