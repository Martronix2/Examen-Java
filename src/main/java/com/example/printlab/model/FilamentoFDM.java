package com.example.printlab.model;

import com.example.printlab.exception.ValidacionException;

import java.util.List;

public class FilamentoFDM extends MaterialImpresion {
    //Se crea una lista con los materiales validos para el tipo de material
    public static final List<String> MATERIALES_VALIDOS = List.of("PLA", "ABS", "PETG");

    private String tipoMaterial;
    private Double porcentajeRelleno;

    //getters y setters
    public String getTipoMaterial() {
        return tipoMaterial;
    }

    public void setTipoMaterial(String tipoMaterial) {
        //Comprueba que el material no sea null y que este dentro de los tipos permitidos dentro de la lista
        if (tipoMaterial == null || !MATERIALES_VALIDOS.contains(tipoMaterial)){
            throw new ValidacionException("Material FDM inválido. Opciones: PLA, ABS o PETG.");
        }
        this.tipoMaterial = tipoMaterial;
    }

    public Double getPorcentajeRelleno() {
        return porcentajeRelleno;
    }

    public void setPorcentajeRelleno(Double porcentajeRelleno) {
        //Comprueba que el porcentaje de relleno este entre 10 y 100
        if (porcentajeRelleno < 10 || porcentajeRelleno > 100) {
            throw new ValidacionException("El porcentaje de relleno debe estar entre 10% y 100%.");
        }
        this.porcentajeRelleno = porcentajeRelleno;
    }

    //metodos
    @Override
    public double calcularCostoTotal() {
        //$5.000 base, más $30 por gramo y $1.500 adicionales si el relleno supera el 50%
        double costo = 5000 + (30 * getPesoEstimado());
        if (porcentajeRelleno > 50) {
            //agrega 1500 si el relleno supera 50%
            costo += 1500;
        }
        return costo;
    }


    //Viabilidad inventada
    @Override
    public boolean verificarViabilidadModelo() {
        if ("ABS".equals(tipoMaterial) && getPesoEstimado() > 3000 && porcentajeRelleno > 80) {
            throw new ValidacionException("Viabilidad FDM: Piezas ABS > 3000g con relleno > 80% presentan riesgo alto de warping.");
        }
        return true;
    }

    //sirve para consultar el tipo de filamento
    @Override
    public String getTipoFilamento() { return "FDM"; }

    //devuelve el material y el porcentaje de relleno para mostrarlo en la tabla
    @Override
    public String getDetalleTecnico() {
        return tipoMaterial + " | Relleno " + porcentajeRelleno + "%";
    }

    //Costructor

    public FilamentoFDM(String codigoLote, String nombreProyecto, double pesoEstimado, double tiempoHoras, String estadoImpresion, Cliente cliente, String tipoMaterial, Double porcentajeRelleno) {
        super(codigoLote, nombreProyecto, pesoEstimado, tiempoHoras, estadoImpresion, cliente);
        setTipoMaterial(tipoMaterial);
        setPorcentajeRelleno(porcentajeRelleno);
    }
}
