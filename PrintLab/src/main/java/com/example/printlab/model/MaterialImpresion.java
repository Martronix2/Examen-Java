package com.example.printlab.model;

import com.example.printlab.exception.ValidacionException;

public abstract class MaterialImpresion implements IValidable {

    private String codigoLote;
    private String nombreProyecto;
    private Double pesoEstimado;
    private Double tiempoHoras;
    private String estadoImpresion;
    private Cliente cliente;

    public abstract double calcularCostoTotal();
    public abstract String getTipoImpresion();
    public abstract String getDetalleTecnico();

//getters
    public String getCodigoLote(){
        return codigoLote;
    }
    public String getNombreProyecto() {
        return nombreProyecto;
    }

    public Double getPesoEstimado() {
        return pesoEstimado;
    }

    public Double getTiempoHoras() {
        return tiempoHoras;
    }

    public String getEstadoImpresion() {
        return estadoImpresion;
    }

    public Cliente getCliente() {
        return cliente;
    }

    //setters
    public void setNombreProyecto(String nombreProyecto) {
        //comprueba que no sea null ni este vacio
        if (nombreProyecto == null || nombreProyecto.trim().isEmpty()) {
            throw new ValidacionException("El nombre del proyecto es obligatorio.");
        }
        this.nombreProyecto = nombreProyecto;
    }

    public void setPesoEstimado(Double pesoEstimado) {
        //Comprueba que el peso sea entre 10 a 5000 gramos
        if (pesoEstimado < 10 || pesoEstimado > 5000) {
            throw new ValidacionException("El peso estimado debe estar entre 10 y 5.000 gramos.");
        }
        this.pesoEstimado = pesoEstimado;
    }

    public void setTiempoHoras(Double tiempoHoras) {
        //Comprueba que el tiempo sea mayor a 0.1 y menos que 72 horas
        if (tiempoHoras < 0.1 || tiempoHoras > 72.0) {
            throw new ValidacionException("El tiempo de máquina debe estar entre 0,1 y 72 horas.");
        }
        this.tiempoHoras = tiempoHoras;
    }

    public void setEstadoImpresion(String estadoImpresion) {
        this.estadoImpresion = estadoImpresion;
    }

    public void setCodigoLote(String codigoLote) {
        if (codigoLote == null || !codigoLote.trim().matches("^[A-Z]{3}-\\d{4}$")) {
            throw new ValidacionException("Código de lote inválido. Formato esperado: XXX-0000 (ej: FDM-9012).");
        }
        String prefijoEsperado = getTipoImpresion();
        if (!codigoLote.trim().startsWith(prefijoEsperado + "-")) {
            throw new ValidacionException("El código de lote para " + prefijoEsperado
                    + " debe comenzar con '" + prefijoEsperado + "-'.");
        }
        this.codigoLote = codigoLote.trim();
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
    //costructor

}
