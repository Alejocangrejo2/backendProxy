package com.proxy.proxy;

/**
 * Interfaz genérica para proxy de microservicios.
 * Cualquier servicio puede ser envuelto por una implementación de este proxy.
 */
public interface MicroserviceProxy<T> {

    /**
     * Ejecuta una operación en el servicio envuelto.
     *
     * @param operation nombre de la operación a ejecutar
     * @param params    parámetros opcionales de la operación
     * @return resultado de la operación
     */
    T execute(String operation, Object... params);

    /**
     * Devuelve el identificador del servicio envuelto.
     */
    String getServiceId();
}
