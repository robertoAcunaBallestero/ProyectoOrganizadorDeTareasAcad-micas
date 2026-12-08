package com.mycompany.proyectoorganizadortareas;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa una tarea académica con sus datos y estado.
 */
public class Tarea {

    private final int id;
    private String titulo;
    private String descripcion;
    private LocalDate fechaEntrega;
    private Prioridad prioridad;
    private EstadoTarea estado;
    private Materia materia;

    // Datos de planificación inteligente (urgencia, carga semanal y nota).
    public static final double HORAS_POR_DEFECTO = 2.0;
    private double horasEstimadas = HORAS_POR_DEFECTO;
    private double pesoPorcentaje = 0.0;
    private Double notaObtenida; // null = todavía sin calificar

    public Tarea(int id, String titulo, String descripcion,
            Materia materia, Prioridad prioridad,
            LocalDate fechaEntrega) {

        this.id = id;
        setTitulo(titulo);
        setDescripcion(descripcion);
        setMateria(materia);
        setPrioridad(prioridad);
        setFechaEntrega(fechaEntrega);

        // Toda tarea nueva inicia pendiente.
        this.estado = EstadoTarea.PENDIENTE;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public EstadoTarea getEstado() {
        return estado;
    }

    public Materia getMateria() {
        return materia;
    }

    public double getHorasEstimadas() {
        return horasEstimadas;
    }

    public double getPesoPorcentaje() {
        return pesoPorcentaje;
    }

    public Double getNotaObtenida() {
        return notaObtenida;
    }

    public static boolean horasValidas(double horas) {
        return horas > 0 && horas <= 100;
    }

    public static boolean pesoValido(double peso) {
        return peso >= 0 && peso <= 100;
    }

    public static boolean notaValida(Double nota) {
        return nota == null || (nota >= 0 && nota <= 100);
    }

    public void setHorasEstimadas(double horas) {
        if (!horasValidas(horas)) {
            throw new IllegalArgumentException(
                "Las horas estimadas deben ser mayores que 0 y no superar 100.");
        }
        this.horasEstimadas = horas;
    }

    public void setPesoPorcentaje(double peso) {
        if (!pesoValido(peso)) {
            throw new IllegalArgumentException(
                "El peso debe estar entre 0 y 100.");
        }
        this.pesoPorcentaje = peso;
    }

    public void setNotaObtenida(Double nota) {
        if (!notaValida(nota)) {
            throw new IllegalArgumentException(
                "La nota debe estar entre 0 y 100.");
        }
        this.notaObtenida = nota;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException(
                "El título es obligatorio.");
        }
        this.titulo = titulo.trim();
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = Objects.requireNonNullElse(
            descripcion, "").trim();
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = Objects.requireNonNull(
            fechaEntrega, "La fecha es obligatoria.");
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = Objects.requireNonNull(
            prioridad, "La prioridad es obligatoria.");
    }

    public void setMateria(Materia materia) {
        this.materia = Objects.requireNonNull(
            materia, "La materia es obligatoria.");
    }

    // Cambia el estado utilizando únicamente valores válidos.
    public void actualizarEstado(EstadoTarea nuevoEstado) {
        this.estado = Objects.requireNonNull(
            nuevoEstado, "El estado no es válido.");
    }

    @Override
    public String toString() {
        return "ID: " + id
            + "\nTítulo: " + titulo
            + "\nDescripción: " + descripcion
            + "\nMateria: " + materia.getNombre()
            + "\nPrioridad: " + prioridad
            + "\nFecha de entrega: " + fechaEntrega
            + "\nEstado: " + estado;
    }
}