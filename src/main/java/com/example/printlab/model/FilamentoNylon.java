package com.example.printlab.model;

import com.example.printlab.exception.ValidacionException;

import java.util.List;

public class FilamentoNylon extends MaterialImpresion {
    //Lista con los materiales validos utilizada para verificar despues
    public static final List<String> REFUERZOS_VALIDOS = List.of("Sin refuerzo", "Fibra de carbono", "Fibra de vidrio");

    private Integer resistenciaTermica;

    //tipos de refuerzo utilizado
    private String refuerzoFibra;

    //metodos heredados
    @Override
    public double calcularCostoTotal() {
        //calcula el costo estimado segun reglas de negocio
        double costo = 18000 + (120 * getPesoEstimado());
        //Si refuerzoFibra no es igual a "Sin refuerzo" se agrega 7000 al costo
        if (!refuerzoFibra.equals("Sin refuerzo")) {
            costo += 7000;
        }
        return costo;
    }


    @Override
    public boolean verificarViabilidadModelo() {
        //Cuando la resistencia termica supera los 160 y no tiene ningun refuerzo se activa
        if (resistenciaTermica > 160 && refuerzoFibra.equals("Sin refuerzo")) {
            throw new ValidacionException("Viabilidad Nylon: Resistencia > 160 °C requiere refuerzo de fibra.");
        }
        return true;
    }

    @Override
    public String getTipoFilamento() {
        return "NYL";
    }

    @Override
    //Datos para mostrar en la tabla
    public String getDetalleTecnico() {
        return resistenciaTermica + " °C | " + refuerzoFibra;
    }

    //getters y setters
    public Integer getResistenciaTermica() {
        return resistenciaTermica;
    }

    public void setResistenciaTermica(Integer resistenciaTermica) {
        if (resistenciaTermica < 80 || resistenciaTermica > 180) {
            throw new ValidacionException("La resistencia térmica debe estar entre 80 y 180 °C.");
        }
        this.resistenciaTermica = resistenciaTermica;
    }

    public String getRefuerzoFibra() {
        return refuerzoFibra;
    }

    public void setRefuerzoFibra(String refuerzoFibra) {
        //Comprueba que el refuerzo no sea null y este dentro de los refuerzos permitidos en la lista
        if (refuerzoFibra == null || !REFUERZOS_VALIDOS.contains(refuerzoFibra)) {
            throw new ValidacionException("Refuerzo inválido. Opciones: Sin refuerzo, Fibra de carbono o Fibra de vidrio.");
        }
        this.refuerzoFibra = refuerzoFibra;
    }
    //Constructor


    public FilamentoNylon(String codigoLote, String nombreProyecto, double pesoEstimado, double tiempoHoras, String estadoImpresion, Cliente cliente, Integer resistenciaTermica, String refuerzoFibra) {
        super(codigoLote, nombreProyecto, pesoEstimado, tiempoHoras, estadoImpresion, cliente);
        setResistenciaTermica(resistenciaTermica);
        setRefuerzoFibra(refuerzoFibra);
    }
}
