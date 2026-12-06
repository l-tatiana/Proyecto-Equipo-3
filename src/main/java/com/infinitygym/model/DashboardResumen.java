package com.infinitygym.model;

import java.math.BigDecimal;

/**
 * Contenedor de métricas KPI y puntos de datos para gráficos de línea y barras del Dashboard.
 */
public class DashboardResumen {

    private int miembrosActivos;
    private int miembrosTotal;
    private int nuevosMesActual;
    private int nuevosMesAnterior;
    private BigDecimal ingresosMesActual = BigDecimal.ZERO;
    private BigDecimal ingresosMesAnterior = BigDecimal.ZERO;
    private int checkinsHoy;
    private int membresiasExpirando;
    private int membresiasActivas;
    private int stockBajo;

    public int getMiembrosActivos() { return miembrosActivos; }
    public void setMiembrosActivos(int miembrosActivos) { this.miembrosActivos = miembrosActivos; }

    public int getMiembrosTotal() { return miembrosTotal; }
    public void setMiembrosTotal(int miembrosTotal) { this.miembrosTotal = miembrosTotal; }

    public int getNuevosMesActual() { return nuevosMesActual; }
    public void setNuevosMesActual(int nuevosMesActual) { this.nuevosMesActual = nuevosMesActual; }

    public int getNuevosMesAnterior() { return nuevosMesAnterior; }
    public void setNuevosMesAnterior(int nuevosMesAnterior) { this.nuevosMesAnterior = nuevosMesAnterior; }

    public BigDecimal getIngresosMesActual() { return ingresosMesActual; }
    public void setIngresosMesActual(BigDecimal ingresosMesActual) {
        this.ingresosMesActual = ingresosMesActual != null ? ingresosMesActual : BigDecimal.ZERO;
    }

    public BigDecimal getIngresosMesAnterior() { return ingresosMesAnterior; }
    public void setIngresosMesAnterior(BigDecimal ingresosMesAnterior) {
        this.ingresosMesAnterior = ingresosMesAnterior != null ? ingresosMesAnterior : BigDecimal.ZERO;
    }

    public int getCheckinsHoy() { return checkinsHoy; }
    public void setCheckinsHoy(int checkinsHoy) { this.checkinsHoy = checkinsHoy; }

    public int getMembresiasExpirando() { return membresiasExpirando; }
    public void setMembresiasExpirando(int membresiasExpirando) { this.membresiasExpirando = membresiasExpirando; }

    public int getMembresiasActivas() { return membresiasActivas; }
    public void setMembresiasActivas(int membresiasActivas) { this.membresiasActivas = membresiasActivas; }

    public int getStockBajo() { return stockBajo; }
    public void setStockBajo(int stockBajo) { this.stockBajo = stockBajo; }

    public record PuntoCrecimiento(String mesEtiqueta, int nuevosMiembros, int pagosMembresias) {}

    public record IngresoBarra(String mesEtiqueta, double ingresosMembresias, double ingresosVentas) {}
}
