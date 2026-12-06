package com.infinitygym.controller;

/**
 * Contrato ligero para controladores de vistas cacheadas en MainLayoutController.
 * Permite refrescar datos y combos al volver a un módulo sin reconstruir el FXML ni duplicar listeners.
 */
public interface Refrescable {
    void refrescarVista();
}
