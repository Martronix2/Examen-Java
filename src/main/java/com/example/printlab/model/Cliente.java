package com.example.printlab.model;

import com.example.printlab.exception.ValidacionException;

public class Cliente {

    //atributos
    private String rut;
    private String nombreCompleto;
    private Integer numeroTelefono;
    private String correo;


    //setters y getters
    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        //Se comprueba que el rut no sea null, no este vacio
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionException("El RUT del cliente es obligatorio");
            //Comprueba que el rut no tenga mas de 11 y menos de 9 caracteres contando - y digito verificador
        }
        if (rut.trim().length() > 11 || rut.trim().length() < 9) {
            throw new ValidacionException("Tiene que ingresar un rut valido");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        //Comprueba que el nombre no este vacio ni sea null
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto;
    }

    public Integer getNumeroTelefono() {
        return numeroTelefono;
    }

    public void setNumeroTelefono(Integer numeroTelefono) {
        //Comprueba que el numero sea de 9 digitos
        if (numeroTelefono.toString().length() != 9) {
            throw new ValidacionException("Tiene que ser un numero de telefono valido");
        }
        this.numeroTelefono = numeroTelefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        //Comprueba que el coreo no sea null y que no supere 120 caracteres
        if (correo == null || correo.isBlank()||  correo.length() > 120) {
            throw new ValidacionException("El correo esta vacio o se supero limite de caracteres para el correo es 120");
        }
        if (!correo.contains("@") || !correo.contains(".")) {
            throw new ValidacionException("El correo no es valido.");
        }
        this.correo = correo;
    }


    public Cliente(String rut, String nombreCompleto, Integer numeroTelefono, String correo) {
        //Se utilizan los setter para pasar por las comprobaciones al crear el objeto
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
        setNumeroTelefono(numeroTelefono);
    }
}
