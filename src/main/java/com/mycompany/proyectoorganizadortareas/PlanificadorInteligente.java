package com.mycompany.proyectoorganizadortareas;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class PlanificadorInteligente {

    public static final double UMBRAL_RIESGO = 70;
    public static final double UMBRAL_ATENCION = 40;
    public static final double HORAS_SEMANA_POR_DEFECTO = 15;
    public static final double NOTA_APROBACION_POR_DEFECTO = 70;

    private PlanificadorInteligente() {
    }

    // 1. Urgencia
    /** Un factor del puntaje: nombre y función Tarea -> puntos. */
    public record Factor(String nombre, Function<Tarea, Double> calculo) {
    }

    /** Tarea junto con su puntaje total y el aporte de cada factor. */
    public record TareaPuntuada(Tarea tarea, double puntaje, Map<String, Double> desglose) {
    }

    public enum Nivel { COMPLETADA, RIESGO, ATENCION, NORMAL }

    public static long diasRestantes(Tarea tarea, LocalDate hoy) {
        return ChronoUnit.DAYS.between(hoy, tarea.getFechaEntrega());
    }

    /**
     * Factores del puntaje (máximo aproximado 120 puntos):
     * fecha (hasta 60), prioridad (hasta 20), peso en la nota (hasta 20)
     * y esfuerzo por día disponible (hasta 20).
     */
    public static List<Factor> factores(LocalDate hoy) {
        return List.of(
            new Factor("fecha", t -> {
                long dias = diasRestantes(t, hoy);
                return dias < 0 ? 60.0 : Math.max(0.0, 50.0 - 5.0 * dias);
            }),
            new Factor("prioridad", t -> switch (t.getPrioridad()) {
                case ALTA -> 20.0;
                case MEDIA -> 10.0;
                case BAJA -> 0.0;
            }),
            new Factor("peso", t -> Math.min(20.0, t.getPesoPorcentaje() * 0.4)),
            new Factor("esfuerzo", t -> {
                long diasDisponibles = Math.max(1, diasRestantes(t, hoy) + 1);
                return Math.min(20.0, 5.0 * t.getHorasEstimadas() / diasDisponibles);
            })
        );
    }

    /** Suma los factores aplicando reduce sobre la lista de funciones. */
    public static double puntajeUrgencia(Tarea tarea, LocalDate hoy) {
        return factores(hoy).stream()
                .map(f -> f.calculo().apply(tarea))
                .reduce(0.0, Double::sum);
    }

    public static Nivel nivel(Tarea tarea, LocalDate hoy) {
        if (tarea.getEstado() == EstadoTarea.COMPLETADA) {
            return Nivel.COMPLETADA;
        }
        double puntaje = puntajeUrgencia(tarea, hoy);
        return puntaje >= UMBRAL_RIESGO ? Nivel.RIESGO
                : puntaje >= UMBRAL_ATENCION ? Nivel.ATENCION
                : Nivel.NORMAL;
    }

    public static TareaPuntuada puntuar(Tarea tarea, LocalDate hoy) {
        Map<String, Double> desglose = factores(hoy).stream()
                .collect(Collectors.toMap(
                        Factor::nombre,
                        f -> f.calculo().apply(tarea),
                        Double::sum,
                        java.util.LinkedHashMap::new));
        double total = desglose.values().stream().mapToDouble(Double::doubleValue).sum();
        return new TareaPuntuada(tarea, total, desglose);
    }

    /** Tareas pendientes ordenadas de más a menos urgente. */
    public static List<TareaPuntuada> priorizar(List<Tarea> tareas, LocalDate hoy) {
        return tareas.stream()
                .filter(t -> t.getEstado() == EstadoTarea.PENDIENTE)
                .map(t -> puntuar(t, hoy))
                .sorted(Comparator.comparingDouble(TareaPuntuada::puntaje).reversed()
                        .thenComparing(p -> p.tarea().getFechaEntrega()))
                .toList();
    }

    /**
     * Plan de hoy: recorre las tareas por urgencia y elige las que caben en
     * las horas disponibles. Solo considera tareas que ya piden atención
     * (urgencia de {@link #UMBRAL_ATENCION} o más), para no llenar el día con
     * trabajo lejano. Si ninguna califica o cabe, propone al menos la más urgente.
     */
    public static List<TareaPuntuada> planDeHoy(
            List<Tarea> tareas, LocalDate hoy, double horasDisponibles) {

        List<TareaPuntuada> ordenadas = priorizar(tareas, hoy);
        List<TareaPuntuada> candidatas = ordenadas.stream()
                .filter(p -> p.puntaje() >= UMBRAL_ATENCION)
                .toList();
        List<TareaPuntuada> elegidas = llenar(candidatas, horasDisponibles);
        if (elegidas.isEmpty() && !ordenadas.isEmpty()) {
            return List.of(ordenadas.get(0));
        }
        return elegidas;
    }

    // Recursión pura: toma la tarea si cabe y sigue con las restantes.
    private static List<TareaPuntuada> llenar(List<TareaPuntuada> ordenadas, double restante) {
        if (ordenadas.isEmpty() || restante <= 0) {
            return List.of();
        }
        TareaPuntuada cabeza = ordenadas.get(0);
        List<TareaPuntuada> cola = ordenadas.subList(1, ordenadas.size());
        double horas = cabeza.tarea().getHorasEstimadas();
        if (horas <= restante) {
            return Stream.concat(Stream.of(cabeza), llenar(cola, restante - horas).stream()).toList();
        }
        return llenar(cola, restante);
    }

    // 2. Carga semanal
    // Horas pendientes de una semana (que empieza el lunes).
    public record SemanaCarga(LocalDate inicio, double horas, List<Tarea> tareas) {
        public boolean sobrecargada(double umbral) {
            return horas > umbral;
        }
    }

    public static LocalDate lunesDe(LocalDate fecha) {
        return fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * Agrupa las tareas pendientes por semana con groupingBy y suma sus horas.
     * Las tareas vencidas se cuentan en la semana actual, porque hay que hacerlas ya.
     */
    public static List<SemanaCarga> cargaPorSemana(List<Tarea> tareas, LocalDate hoy) {
        Map<LocalDate, List<Tarea>> porSemana = tareas.stream()
                .filter(t -> t.getEstado() == EstadoTarea.PENDIENTE)
                .collect(Collectors.groupingBy(
                        t -> lunesDe(t.getFechaEntrega().isBefore(hoy) ? hoy : t.getFechaEntrega()),
                        TreeMap::new,
                        Collectors.toList()));

        return porSemana.entrySet().stream()
                .map(e -> new SemanaCarga(
                        e.getKey(),
                        e.getValue().stream().mapToDouble(Tarea::getHorasEstimadas).sum(),
                        e.getValue().stream()
                                .sorted(Comparator.comparing(Tarea::getFechaEntrega))
                                .toList()))
                .toList();
    }

    public static List<SemanaCarga> semanasSobrecargadas(
            List<Tarea> tareas, LocalDate hoy, double umbral) {
        return cargaPorSemana(tareas, hoy).stream()
                .filter(s -> s.sobrecargada(umbral))
                .toList();
    }

    /** Tareas más grandes de la semana que bastan para quedar bajo el umbral si se empiezan antes. */
    public static List<Tarea> tareasParaAdelantar(SemanaCarga semana, double umbral) {
        List<Tarea> porEsfuerzo = semana.tareas().stream()
                .sorted(Comparator.comparingDouble(Tarea::getHorasEstimadas).reversed())
                .toList();
        return cubrir(porEsfuerzo, semana.horas() - umbral);
    }

    private static List<Tarea> cubrir(List<Tarea> ordenadas, double exceso) {
        if (exceso <= 0 || ordenadas.isEmpty()) {
            return List.of();
        }
        Tarea cabeza = ordenadas.get(0);
        return Stream.concat(
                Stream.of(cabeza),
                cubrir(ordenadas.subList(1, ordenadas.size()),
                        exceso - cabeza.getHorasEstimadas()).stream()).toList();
    }

 
    // 3. Nota necesaria
    public enum Veredicto { APROBADO_YA, POSIBLE, IMPOSIBLE, FINALIZADO_APROBADO, FINALIZADO_REPROBADO }

    /**
     * acumulado: puntos ya ganados sobre 100.
     * pesoRestante: porcentaje del curso que todavía no tiene nota.
     * notaNecesaria: promedio (0-100) que se necesita en lo que falta para aprobar.
     */
    public record ResultadoNota(
            double acumulado,
            double pesoEvaluado,
            double pesoRestante,
            Double promedioActual,
            double notaNecesaria,
            Veredicto veredicto) {
    }

    /**
     * Calcula la situación de una materia. Las notas hipotéticas (por id de tarea)
     * reemplazan o completan a las reales, y permiten simular escenarios.
     * Solo cuentan las tareas con peso mayor que cero.
     */
    public static ResultadoNota calcularNota(
            List<Tarea> tareasMateria, double notaAprobacion, Map<Integer, Double> hipoteticas) {

        Function<Tarea, Double> notaEfectiva = t -> hipoteticas.containsKey(t.getId())
                ? hipoteticas.get(t.getId())
                : t.getNotaObtenida();

        List<Tarea> evaluadas = tareasMateria.stream()
                .filter(t -> t.getPesoPorcentaje() > 0 && notaEfectiva.apply(t) != null)
                .toList();

        double pesoEvaluado = evaluadas.stream().mapToDouble(Tarea::getPesoPorcentaje).sum();
        double acumulado = evaluadas.stream()
                .mapToDouble(t -> notaEfectiva.apply(t) * t.getPesoPorcentaje() / 100.0)
                .sum();
        double pesoRestante = Math.max(0.0, 100.0 - pesoEvaluado);
        Double promedio = pesoEvaluado > 0 ? acumulado / pesoEvaluado * 100.0 : null;

        if (pesoRestante < 1e-9) {
            return new ResultadoNota(acumulado, pesoEvaluado, 0.0, promedio, 0.0,
                    acumulado >= notaAprobacion ? Veredicto.FINALIZADO_APROBADO : Veredicto.FINALIZADO_REPROBADO);
        }
        if (acumulado >= notaAprobacion) {
            return new ResultadoNota(acumulado, pesoEvaluado, pesoRestante, promedio, 0.0, Veredicto.APROBADO_YA);
        }
        double necesaria = (notaAprobacion - acumulado) / pesoRestante * 100.0;
        return new ResultadoNota(acumulado, pesoEvaluado, pesoRestante, promedio, necesaria,
                necesaria > 100.0 ? Veredicto.IMPOSIBLE : Veredicto.POSIBLE);
    }
}
