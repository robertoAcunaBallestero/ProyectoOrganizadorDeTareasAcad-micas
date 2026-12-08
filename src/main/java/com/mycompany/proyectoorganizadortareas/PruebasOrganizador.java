package com.mycompany.proyectoorganizadortareas;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Suite independiente de 66 casos; ejecutar su propio método main. */
public final class PruebasOrganizador {
    private static int total, aprobadas, fallidas;
    private static final LocalDate FECHA = LocalDate.of(2026, 12, 1);

    @FunctionalInterface
    private interface Caso { boolean ejecutar() throws Exception; }

    private static void probar(String nombre, Caso caso) {
        total++;
        try {
            if (!caso.ejecutar()) throw new AssertionError("Resultado inesperado");
            aprobadas++;
            System.out.printf("CP-%02d | OK    | %s%n", total, nombre);
        } catch (Exception | AssertionError e) {
            fallidas++;
            System.out.printf("CP-%02d | FALLO | %s: %s%n", total, nombre, e);
        }
    }

    private static Organizador base() {
        Organizador o = new Organizador();
        o.registrarMateria("Programación");
        o.registrarMateria("Álgebra");
        o.registrarTarea("Proyecto", "Trabajo final", o.buscarMateria(1), Prioridad.MEDIA, FECHA.plusDays(2));
        o.registrarTarea("Ejercicios", "Práctica", o.buscarMateria(2), Prioridad.ALTA, FECHA);
        o.registrarTarea("Lectura", "", o.buscarMateria(1), Prioridad.BAJA, FECHA.plusDays(1));
        o.cambiarEstado(3, EstadoTarea.COMPLETADA);
        return o;
    }

    private static List<Integer> ids(List<Tarea> tareas) {
        return tareas.stream().map(Tarea::getId).toList();
    }

    private static Tarea tarea(int id, Prioridad prioridad, LocalDate fecha, double horas, double peso) {
        Tarea t = new Tarea(id, "T" + id, "", new Materia(1, "M"), prioridad, fecha);
        t.setHorasEstimadas(horas);
        t.setPesoPorcentaje(peso);
        return t;
    }

    private static boolean cerca(double a, double b) {
        return Math.abs(a - b) < 1e-6;
    }

    public static void main(String[] args) throws Exception {
        // Aislar el repositorio antes de inicializar RepositorioDatos.
        String hogarOriginal = System.getProperty("user.home");
        Path temporal = Files.createTempDirectory("academia-pruebas-");
        System.setProperty("user.home", temporal.toString());
        try {
            if (!RepositorioDatos.rutaArchivo().normalize().startsWith(temporal.normalize())) {
                throw new IllegalStateException("La ruta de pruebas no está aislada. No se ejecutará la suite.");
            }
            ejecutar();
        } finally {
            System.setProperty("user.home", hogarOriginal);
            try (var rutas = Files.walk(temporal)) {
                for (Path ruta : rutas.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(ruta);
            }
        }
        System.out.println("----------------------------------------");
        System.out.println("TOTAL: " + total);
        System.out.println("APROBADAS: " + aprobadas);
        System.out.println("FALLIDAS: " + fallidas);
        if (fallidas != 0) throw new AssertionError("Hay pruebas fallidas");
    }

    private static void ejecutar() {
        System.out.println("ACADEMIA 2.0 | PRUEBAS AUTOMATIZADAS");
        probar("Registrar materia válida", () -> { var o = new Organizador(); return o.registrarMateria("Redes") && o.consultarMaterias().size() == 1; });
        probar("Rechazar materia vacía", () -> !new Organizador().registrarMateria(""));
        probar("Rechazar materia con espacios", () -> !new Organizador().registrarMateria("   "));
        probar("Rechazar materia nula", () -> !new Organizador().registrarMateria(null));
        probar("Rechazar materia duplicada", () -> { var o = base(); return !o.registrarMateria("Programación") && o.consultarMaterias().size() == 2; });
        probar("Rechazar duplicado con mayúsculas y espacios", () -> !base().registrarMateria("  PROGRAMACIÓN  "));
        probar("Consultar materias", () -> base().consultarMaterias().size() == 2);
        probar("Buscar materia existente", () -> "Álgebra".equals(base().buscarMateria(2).getNombre()));
        probar("Buscar materia inexistente", () -> base().buscarMateria(999) == null);
        probar("Consultar materias sin exponer la lista interna", () -> { var o = base(); o.consultarMaterias().clear(); return o.consultarMaterias().size() == 2; });
        probar("Registrar tarea válida", () -> { var o = base(); return o.registrarTarea("Informe", "", o.buscarMateria(1), Prioridad.ALTA, FECHA) && o.consultarTareas().size() == 4; });
        probar("Estado inicial pendiente", () -> base().buscarTarea(1).getEstado() == EstadoTarea.PENDIENTE);
        probar("Asociar tarea con materia", () -> { var o = base(); return o.buscarTarea(1).getMateria() == o.buscarMateria(1) && ids(o.buscarMateria(1).getTareas()).equals(List.of(1,3)); });
        probar("Rechazar título vacío", () -> { var o = base(); return !o.registrarTarea(" ", "", o.buscarMateria(1), Prioridad.ALTA, FECHA); });
        probar("Rechazar título nulo", () -> { var o = base(); return !o.registrarTarea(null, "", o.buscarMateria(1), Prioridad.ALTA, FECHA); });
        probar("Rechazar tarea sin materia", () -> !base().registrarTarea("Informe", "", null, Prioridad.ALTA, FECHA));
        probar("Rechazar materia ajena al organizador", () -> !base().registrarTarea("Informe", "", new Materia(1,"Otra"), Prioridad.ALTA, FECHA));
        probar("Rechazar tarea sin prioridad", () -> { var o = base(); return !o.registrarTarea("Informe", "", o.buscarMateria(1), null, FECHA); });
        probar("Rechazar tarea sin fecha", () -> { var o = base(); return !o.registrarTarea("Informe", "", o.buscarMateria(1), Prioridad.ALTA, null); });
        probar("Aceptar descripción opcional", () -> { var o = base(); return o.registrarTarea("Informe", null, o.buscarMateria(1), Prioridad.ALTA, FECHA) && o.buscarTarea(4).getDescripcion().isEmpty(); });
        probar("Consultar y buscar tareas", () -> { var o = base(); return ids(o.consultarTareas()).equals(List.of(1,2,3)) && o.buscarTarea(999) == null; });
        probar("Modificar título, descripción, prioridad y fecha", () -> { var o = base(); var m = o.buscarMateria(1); boolean ok = o.modificarTarea(1,"Nuevo","Detalle",m,Prioridad.ALTA,FECHA); var t = o.buscarTarea(1); return ok && t.getTitulo().equals("Nuevo") && t.getDescripcion().equals("Detalle") && t.getPrioridad()==Prioridad.ALTA && t.getFechaEntrega().equals(FECHA); });
        probar("Reasignar tarea y actualizar ambas materias", () -> { var o = base(); return o.modificarTarea(1,"Proyecto","",o.buscarMateria(2),Prioridad.MEDIA,FECHA) && ids(o.buscarMateria(1).getTareas()).equals(List.of(3)) && ids(o.buscarMateria(2).getTareas()).equals(List.of(2,1)); });
        probar("Rechazar modificación de tarea inexistente", () -> { var o = base(); return !o.modificarTarea(999,"Nuevo","",o.buscarMateria(1),Prioridad.ALTA,FECHA); });
        probar("Rechazar modificación inválida sin cambiar datos", () -> { var o = base(); return !o.modificarTarea(1,"","",o.buscarMateria(2),Prioridad.ALTA,FECHA) && o.buscarTarea(1).getTitulo().equals("Proyecto") && o.buscarTarea(1).getMateria()==o.buscarMateria(1); });
        probar("Eliminar tarea y desvincularla de materia", () -> { var o = base(); return o.eliminarTarea(1) && o.buscarTarea(1)==null && ids(o.buscarMateria(1).getTareas()).equals(List.of(3)); });
        probar("Rechazar eliminación inexistente", () -> !base().eliminarTarea(999));
        probar("Cambiar a completada", () -> { var o = base(); return o.cambiarEstado(1,EstadoTarea.COMPLETADA) && o.buscarTarea(1).getEstado()==EstadoTarea.COMPLETADA; });
        probar("Cambiar de completada a pendiente", () -> { var o = base(); return o.cambiarEstado(3,EstadoTarea.PENDIENTE) && o.buscarTarea(3).getEstado()==EstadoTarea.PENDIENTE; });
        probar("Rechazar estado nulo", () -> !base().cambiarEstado(1,null));
        probar("Rechazar cambio de estado de tarea inexistente", () -> !base().cambiarEstado(999,EstadoTarea.PENDIENTE));
        probar("Filtrar por materia", () -> { var o = base(); return ids(o.filtrarPorMateria(o.buscarMateria(1))).equals(List.of(1,3)); });
        probar("Filtrar tareas pendientes", () -> ids(base().filtrarPorEstado(EstadoTarea.PENDIENTE)).equals(List.of(1,2)));
        probar("Filtrar tareas completadas", () -> ids(base().filtrarPorEstado(EstadoTarea.COMPLETADA)).equals(List.of(3)));
        probar("Filtrar por prioridad", () -> ids(base().filtrarPorPrioridad(Prioridad.ALTA)).equals(List.of(2)));
        probar("Ordenar por fecha ascendente", () -> ids(base().ordenarPorFecha()).equals(List.of(2,3,1)));
        probar("Ordenar prioridad alta, media y baja", () -> ids(base().ordenarPorPrioridad()).equals(List.of(2,1,3)));
        probar("Combinar filtros y ordenamiento", () -> { var o = base(); return ids(o.consultarConFiltros(EstadoTarea.PENDIENTE,o.buscarMateria(2),Prioridad.ALTA,true)).equals(List.of(2)) && ids(o.consultarConFiltros(null,o.buscarMateria(1),null,true)).equals(List.of(3,1)); });
        probar("Consulta sin coincidencias", () -> { var o = base(); return o.consultarConFiltros(EstadoTarea.COMPLETADA,o.buscarMateria(2),Prioridad.ALTA,false).isEmpty(); });
        probar("Filtrar y ordenar sin modificar lista ni atributos originales", () -> { var o = base(); var lista = o.consultarTareas(); var antes = lista.stream().map(Tarea::toString).toList(); OperacionesFuncionales.ordenarPorFecha(lista); OperacionesFuncionales.ordenarPorPrioridad(lista); OperacionesFuncionales.filtrarPorEstado(lista,EstadoTarea.COMPLETADA); return ids(lista).equals(List.of(1,2,3)) && antes.equals(o.consultarTareas().stream().map(Tarea::toString).toList()); });
        probar("Cargar sin archivo devuelve organizador vacío", () -> { Files.deleteIfExists(RepositorioDatos.rutaArchivo()); var o = RepositorioDatos.cargar(); return o.consultarMaterias().isEmpty() && o.consultarTareas().isEmpty(); });
        probar("Guardar y recuperar materias y tareas completas", () -> { var original = base(); RepositorioDatos.guardar(original); var o = RepositorioDatos.cargar(); return Files.exists(RepositorioDatos.rutaArchivo()) && o.consultarMaterias().stream().map(Materia::getNombre).toList().equals(List.of("Programación","Álgebra")) && o.consultarTareas().stream().map(Tarea::toString).toList().equals(original.consultarTareas().stream().map(Tarea::toString).toList()) && ids(o.buscarMateria(1).getTareas()).equals(List.of(1,3)); });
        probar("Conservar consecutivos tras eliminar y recuperar", () -> { var o = base(); o.eliminarTarea(3); RepositorioDatos.guardar(o); var r = RepositorioDatos.cargar(); return r.registrarMateria("Redes") && r.buscarMateria(3)!=null && r.registrarTarea("Informe","",r.buscarMateria(3),Prioridad.ALTA,FECHA) && r.buscarTarea(4)!=null && r.buscarTarea(3)==null; });
        probar("Rechazar archivo de datos inválido", () -> { Files.createDirectories(RepositorioDatos.rutaArchivo().getParent()); Files.writeString(RepositorioDatos.rutaArchivo(),"materias.total=abc\n"); try { RepositorioDatos.cargar(); return false; } catch (IOException esperado) { return true; } });
        // ---- Planificación inteligente ----
        probar("Tarea nueva con horas, peso y nota por defecto", () -> { var t = base().buscarTarea(1); return t.getHorasEstimadas() == 2.0 && t.getPesoPorcentaje() == 0.0 && t.getNotaObtenida() == null; });
        probar("Rechazar horas inválidas al registrar", () -> { var o = base(); var m = o.buscarMateria(1); return !o.registrarTarea("X","",m,Prioridad.ALTA,FECHA,0,10) && !o.registrarTarea("X","",m,Prioridad.ALTA,FECHA,101,10) && !o.registrarTarea("X","",m,Prioridad.ALTA,FECHA,Double.NaN,10) && o.consultarTareas().size() == 3; });
        probar("Rechazar peso inválido al registrar", () -> { var o = base(); var m = o.buscarMateria(1); return !o.registrarTarea("X","",m,Prioridad.ALTA,FECHA,2,-1) && !o.registrarTarea("X","",m,Prioridad.ALTA,FECHA,2,100.5) && o.registrarTarea("X","",m,Prioridad.ALTA,FECHA,3.5,40) && o.buscarTarea(4).getPesoPorcentaje() == 40; });
        probar("Modificar horas, peso y nota", () -> { var o = base(); var t = o.buscarTarea(1); return o.modificarTarea(1,"Proyecto","",t.getMateria(),Prioridad.MEDIA,FECHA,6,30.0,85.5) && t.getHorasEstimadas() == 6 && t.getPesoPorcentaje() == 30 && t.getNotaObtenida() == 85.5; });
        probar("Rechazar nota inválida sin modificar la tarea", () -> { var o = base(); var t = o.buscarTarea(1); return !o.modificarTarea(1,"Cambio","",t.getMateria(),Prioridad.ALTA,FECHA,6,30.0,101.0) && "Proyecto".equals(t.getTitulo()) && t.getHorasEstimadas() == 2.0 && t.getNotaObtenida() == null; });
        probar("Guardar y recuperar horas, peso y nota", () -> { var o = base(); o.modificarTarea(1,"Proyecto","Trabajo final",o.buscarMateria(1),Prioridad.MEDIA,FECHA.plusDays(2),5.5,25.0,90.0); RepositorioDatos.guardar(o); var r = RepositorioDatos.cargar(); var a = r.buscarTarea(1); var b = r.buscarTarea(2); return a.getHorasEstimadas() == 5.5 && a.getPesoPorcentaje() == 25.0 && a.getNotaObtenida() == 90.0 && b.getNotaObtenida() == null && b.getHorasEstimadas() == 2.0; });
        probar("Cargar archivo antiguo sin campos de planificación", () -> { Files.createDirectories(RepositorioDatos.rutaArchivo().getParent()); Files.writeString(RepositorioDatos.rutaArchivo(), "materias.total=1\ntareas.total=1\nmateria.0.id=1\nmateria.0.nombre=Redes\ntarea.0.id=1\ntarea.0.materiaId=1\ntarea.0.titulo=Informe\ntarea.0.prioridad=ALTA\ntarea.0.fecha=2026-12-01\ntarea.0.estado=PENDIENTE\n"); var t = RepositorioDatos.cargar().buscarTarea(1); return t.getHorasEstimadas() == 2.0 && t.getPesoPorcentaje() == 0.0 && t.getNotaObtenida() == null; });
        probar("Urgencia: vencida > mañana > lejana", () -> { double vencida = PlanificadorInteligente.puntajeUrgencia(tarea(1,Prioridad.MEDIA,FECHA.minusDays(1),2,0), FECHA); double manana = PlanificadorInteligente.puntajeUrgencia(tarea(2,Prioridad.MEDIA,FECHA.plusDays(1),2,0), FECHA); double lejana = PlanificadorInteligente.puntajeUrgencia(tarea(3,Prioridad.MEDIA,FECHA.plusDays(20),2,0), FECHA); return vencida > manana && manana > lejana; });
        probar("Urgencia: valor exacto de los cuatro factores", () -> cerca(PlanificadorInteligente.puntajeUrgencia(tarea(1,Prioridad.ALTA,FECHA,2,50), FECHA), 100.0) && cerca(PlanificadorInteligente.puntajeUrgencia(tarea(2,Prioridad.BAJA,FECHA.minusDays(1),1,0), FECHA), 65.0));
        probar("Urgencia: el desglose suma el puntaje total", () -> { var p = PlanificadorInteligente.puntuar(tarea(1,Prioridad.MEDIA,FECHA.plusDays(3),4,15), FECHA); return p.desglose().size() == 4 && cerca(p.desglose().values().stream().mapToDouble(Double::doubleValue).sum(), p.puntaje()) && cerca(p.puntaje(), PlanificadorInteligente.puntajeUrgencia(p.tarea(), FECHA)); });
        probar("Urgencia: más peso o más esfuerzo suben el puntaje", () -> PlanificadorInteligente.puntajeUrgencia(tarea(1,Prioridad.BAJA,FECHA.plusDays(2),2,40), FECHA) > PlanificadorInteligente.puntajeUrgencia(tarea(2,Prioridad.BAJA,FECHA.plusDays(2),2,0), FECHA) && PlanificadorInteligente.puntajeUrgencia(tarea(3,Prioridad.BAJA,FECHA.plusDays(2),9,0), FECHA) > PlanificadorInteligente.puntajeUrgencia(tarea(4,Prioridad.BAJA,FECHA.plusDays(2),1,0), FECHA));
        probar("Nivel de riesgo: riesgo, normal y completada", () -> { var riesgo = tarea(1,Prioridad.ALTA,FECHA,2,50); var normal = tarea(2,Prioridad.BAJA,FECHA.plusDays(20),2,0); var hecha = tarea(3,Prioridad.ALTA,FECHA.minusDays(3),2,50); hecha.actualizarEstado(EstadoTarea.COMPLETADA); return PlanificadorInteligente.nivel(riesgo, FECHA) == PlanificadorInteligente.Nivel.RIESGO && PlanificadorInteligente.nivel(normal, FECHA) == PlanificadorInteligente.Nivel.NORMAL && PlanificadorInteligente.nivel(hecha, FECHA) == PlanificadorInteligente.Nivel.COMPLETADA; });
        probar("Priorizar ordena por urgencia y omite completadas", () -> { var a = tarea(1,Prioridad.BAJA,FECHA.plusDays(10),2,0); var b = tarea(2,Prioridad.ALTA,FECHA,2,30); var c = tarea(3,Prioridad.ALTA,FECHA.minusDays(1),2,30); c.actualizarEstado(EstadoTarea.COMPLETADA); return PlanificadorInteligente.priorizar(List.of(a,b,c), FECHA).stream().map(p -> p.tarea().getId()).toList().equals(List.of(2,1)); });
        probar("Plan de hoy respeta las horas disponibles", () -> { var a = tarea(1,Prioridad.ALTA,FECHA,3,20); var b = tarea(2,Prioridad.MEDIA,FECHA.plusDays(1),2,0); var c = tarea(3,Prioridad.ALTA,FECHA.plusDays(1),5,0); var plan = PlanificadorInteligente.planDeHoy(List.of(a,b,c), FECHA, 5); return plan.stream().map(p -> p.tarea().getId()).toList().equals(List.of(1,2)); });
        probar("Plan de hoy no llena el día con tareas lejanas", () -> { var urgente = tarea(1,Prioridad.ALTA,FECHA,2,30); var lejana = tarea(2,Prioridad.BAJA,FECHA.plusDays(25),1,0); var plan = PlanificadorInteligente.planDeHoy(List.of(urgente,lejana), FECHA, 8); var soloLejana = PlanificadorInteligente.planDeHoy(List.of(lejana), FECHA, 8); return plan.size() == 1 && plan.get(0).tarea().getId() == 1 && soloLejana.size() == 1; });
        probar("Plan de hoy propone la más urgente aunque no quepa", () -> { var a = tarea(1,Prioridad.ALTA,FECHA,6,20); var b = tarea(2,Prioridad.BAJA,FECHA.plusDays(9),2,0); var plan = PlanificadorInteligente.planDeHoy(List.of(a,b), FECHA, 1); return plan.size() == 1 && plan.get(0).tarea().getId() == 1 && PlanificadorInteligente.planDeHoy(List.of(), FECHA, 4).isEmpty(); });
        probar("Carga semanal agrupa por semana y cuenta vencidas en la actual", () -> { var a = tarea(1,Prioridad.ALTA,FECHA,4,0); var b = tarea(2,Prioridad.ALTA,FECHA.minusDays(10),3,0); var c = tarea(3,Prioridad.ALTA,FECHA.plusDays(8),6,0); var d = tarea(4,Prioridad.ALTA,FECHA.plusDays(8),2,0); d.actualizarEstado(EstadoTarea.COMPLETADA); var semanas = PlanificadorInteligente.cargaPorSemana(List.of(a,b,c,d), FECHA); return semanas.size() == 2 && semanas.get(0).inicio().equals(LocalDate.of(2026,11,30)) && cerca(semanas.get(0).horas(), 7) && semanas.get(1).inicio().equals(LocalDate.of(2026,12,7)) && cerca(semanas.get(1).horas(), 6); });
        probar("Detectar semana sobrecargada y sugerir qué adelantar", () -> { var a = tarea(1,Prioridad.ALTA,FECHA,10,0); var b = tarea(2,Prioridad.ALTA,FECHA.plusDays(1),5,0); var c = tarea(3,Prioridad.ALTA,FECHA.plusDays(2),3,0); var todas = List.of(a,b,c); var sobre = PlanificadorInteligente.semanasSobrecargadas(todas, FECHA, 15); return sobre.size() == 1 && cerca(sobre.get(0).horas(), 18) && PlanificadorInteligente.tareasParaAdelantar(sobre.get(0), 15).stream().map(Tarea::getId).toList().equals(List.of(1)) && PlanificadorInteligente.semanasSobrecargadas(todas, FECHA, 18).isEmpty(); });
        probar("Nota necesaria con evaluaciones parciales", () -> { var a = tarea(1,Prioridad.ALTA,FECHA,2,30); a.setNotaObtenida(80.0); var b = tarea(2,Prioridad.ALTA,FECHA,2,20); b.setNotaObtenida(90.0); var r = PlanificadorInteligente.calcularNota(List.of(a,b), 70, java.util.Map.of()); return cerca(r.acumulado(), 42) && cerca(r.pesoRestante(), 50) && cerca(r.promedioActual(), 84) && cerca(r.notaNecesaria(), 56) && r.veredicto() == PlanificadorInteligente.Veredicto.POSIBLE; });
        probar("Nota necesaria imposible y ya aprobado", () -> { var mala = tarea(1,Prioridad.ALTA,FECHA,2,90); mala.setNotaObtenida(0.0); var buena = tarea(2,Prioridad.ALTA,FECHA,2,80); buena.setNotaObtenida(100.0); return PlanificadorInteligente.calcularNota(List.of(mala), 70, java.util.Map.of()).veredicto() == PlanificadorInteligente.Veredicto.IMPOSIBLE && PlanificadorInteligente.calcularNota(List.of(buena), 70, java.util.Map.of()).veredicto() == PlanificadorInteligente.Veredicto.APROBADO_YA; });
        probar("Nota con escenario hipotético sin modificar la tarea", () -> { var a = tarea(1,Prioridad.ALTA,FECHA,2,60); a.setNotaObtenida(60.0); var b = tarea(2,Prioridad.ALTA,FECHA,2,40); var base = PlanificadorInteligente.calcularNota(List.of(a,b), 70, java.util.Map.of()); var esc = PlanificadorInteligente.calcularNota(List.of(a,b), 70, java.util.Map.of(2, 85.0)); return cerca(base.notaNecesaria(), 85) && esc.veredicto() == PlanificadorInteligente.Veredicto.FINALIZADO_APROBADO && cerca(esc.acumulado(), 70) && b.getNotaObtenida() == null; });
        probar("Nota sin pesos registrados deja todo el curso por evaluar", () -> { var r = PlanificadorInteligente.calcularNota(List.of(tarea(1,Prioridad.ALTA,FECHA,2,0)), 70, java.util.Map.of()); return cerca(r.pesoRestante(), 100) && cerca(r.notaNecesaria(), 70) && r.promedioActual() == null; });
    }
}