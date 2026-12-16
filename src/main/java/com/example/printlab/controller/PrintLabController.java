package com.example.printlab.controller;

import com.example.printlab.Dao.PedidoMySQLDAO;
import com.example.printlab.Repository.ClienteRepository;
import com.example.printlab.Repository.FilamentoRepository;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.MaterialImpresion;

import java.sql.SQLException;
import java.util.List;

public class PrintLabController {

    private ClienteRepository clienteRepository;
    private FilamentoRepository filamentoRepository;

    public PrintLabController() {
        this.filamentoRepository = new FilamentoRepository(new PedidoMySQLDAO());
    }

    public PrintLabController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
        this.filamentoRepository = new FilamentoRepository(new PedidoMySQLDAO());
    }

    public PrintLabController(ClienteRepository clienteRepository, FilamentoRepository filamentoRepository) {
        this.clienteRepository = clienteRepository;
        this.filamentoRepository = filamentoRepository != null
                ? filamentoRepository
                : new FilamentoRepository(new PedidoMySQLDAO());
    }

    public ClienteRepository getClienteRepository() {
        return clienteRepository;
    }

    public void setClienteRepository(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public FilamentoRepository getFilamentoRepository() {
        return filamentoRepository;
    }

    public void registrarImpresion(MaterialImpresion impresion) throws SQLException {
        if (impresion == null || impresion.getCliente() == null) {
            throw new ValidacionException("La orden de impresión y su cliente son obligatorios.");
        }
        filamentoRepository.registrar(impresion);
    }

    public List<MaterialImpresion> listarPedidos() throws SQLException {
        return filamentoRepository.obtenerTodos();
    }

    public void actualizarEstadoImpresion(String codigoLote, String nuevoEstado) throws SQLException {
        if (nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            throw new ValidacionException("El nuevo estado no puede estar vacío.");
        }
        MaterialImpresion pedido = filamentoRepository.obtenerTodos().stream()
                .filter(p -> p.getCodigoLote().equalsIgnoreCase(codigoLote.trim()))
                .findFirst()
                .orElseThrow(() -> new ValidacionException("No se encontró ninguna impresión con el código de lote: " + codigoLote));

        pedido.setEstadoImpresion(nuevoEstado.trim());
        filamentoRepository.actualizar(pedido);
    }

    public void eliminarImpresion(String codigoLote) throws SQLException {
        if (codigoLote == null || codigoLote.trim().isEmpty()) {
            throw new ValidacionException("El código de lote no puede estar vacío.");
        }
        filamentoRepository.eliminar(codigoLote.trim());
    }
}