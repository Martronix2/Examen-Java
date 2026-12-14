package com.example.printlab.model;

import java.util.List;

public class FilamentoNylon extends MaterialImpresion {
    //Lista con los materiales validos utilizada para verificar despues
    public static final List<String> REFUERZOS_VALIDOS = List.of("Sin refuerzo", "Fibra de carbono", "Fibra de vidrio");

    private Integer resistenciaTermica;
    private String refuerzoFibra;

    //getters y setters
    public Integer getResistenciaTermica() {
        return resistenciaTermica;
    }

    public void setResistenciaTermica(Integer resistenciaTermica) {
        this.resistenciaTermica = resistenciaTermica;
    }

    public String getRefuerzoFibra() {
        return refuerzoFibra;
    }

    public void setRefuerzoFibra(String refuerzoFibra) {
        this.refuerzoFibra = refuerzoFibra;
    }

    //retorna el tipo de impresion
    @Override
    public String getTipoImpresion(){
        return "Nylon";
}
}
