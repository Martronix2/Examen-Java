package com.example.printlab.model;

import com.example.printlab.exception.ValidacionException;

import java.util.List;

public class FilamentoSLA extends MaterialImpresion {
    //Lista de tipo de resinas validas
    //Lista usada para verificar el tipo de resina
    public static final List<String> RESINAS_VALIDAS = List.of("Estándar", "Flexible", "Dental");

    //Representa el grosor de cada capa de resina curada, mientras menos micras tenga mas resolucion
    //y detalle de puede llegar a alcanzar
    private Integer resolucionMicras;
    private String tipoResina;


    //metodos heredados
    @Override
    public double calcularCostoTotal() {
        //calcula el precio
        double costo = 10000 + (80 * getPesoEstimado());
        if ("Dental".equals(tipoResina)) {
            costo += 4000;
        }
        return costo;
    }

    @Override
    public boolean verificarViabilidadModelo() {
    //Si la resolucion es menor a 35 y el peso estimado es mayor a 1500 gramos tira la exception
        if (resolucionMicras < 35 && getPesoEstimado() > 1500) {
            throw new ValidacionException("Viabilidad SLA: Resolución < 35 micras no es viable para piezas mayores a 1.500g.");
        }
        return true;
    }

    //getters y setters
    @Override
    public String getTipoFilamento() { return "SLA"; }

    @Override
    //Utilizado para mostrarse dentro de la tabla
    public String getDetalleTecnico() {
        return tipoResina + " | " + resolucionMicras + " µm";
    }

    public Integer getResolucionMicras() { return resolucionMicras; }

    public void setResolucionMicras(Integer resolucionMicras)
    {
        //Si la resolucion de la impresion es menor a 25 o mayor a 100 arroja la exception}
        if (resolucionMicras < 25 || resolucionMicras > 100) {
            throw new ValidacionException("La resolución de capa debe estar entre 25 y 100 micras.");
        }
        this.resolucionMicras = resolucionMicras;
    }

    public String getTipoResina() { return tipoResina; }


    public void setTipoResina(String tipoResina) {
        //si la resina es null o si no encuentra el tipoResina dentro de la lista arroja la exception
        if (tipoResina == null || !RESINAS_VALIDAS.contains(tipoResina)) {
            throw new ValidacionException("Tipo de resina inválido. Opciones: Estándar, Flexible o Dental.");
        }
        this.tipoResina = tipoResina;
    }

    //constructor

    public FilamentoSLA(String codigoLote, String nombreProyecto, double pesoEstimado, double tiempoHoras, String estadoImpresion, Cliente cliente, Integer resolucionMicras, String tipoResina) {
        super(codigoLote, nombreProyecto, pesoEstimado, tiempoHoras, estadoImpresion, cliente);
        setResolucionMicras(resolucionMicras);
        setTipoResina(tipoResina);
    }
}

