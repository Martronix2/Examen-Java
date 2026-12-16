package com.example.printlab.Repository;

import com.example.printlab.Dao.IPedidoDAO;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.MaterialImpresion;

import java.sql.SQLException;
import java.util.List;

public class FilamentoRepository {

    //cantidad maxima de pedidos por cliente
    private static final int MAX_ACTIVOS_CLIENTE = 5;
    //cantidad maxima de pedidos de por tipo de filamento
    private static final int MAX_FDM = 10;
    private static final int MAX_SLA = 6;
    private static final int MAX_NYL = 4;

    //lista de los posibles estado de el pedido
    public static final List<String> ESTADOS = List.of(
            "En cola de revisión",
            "Imprimiendo",
            "En curado/limpieza",
            "Control de calidad",
            "Listo",
            "Entregado"
    );

    //Se crea un dao para que maneje lo que es BD
    private final IPedidoDAO iPedidoDAO;

    //se completa la construccion del dao
    public FilamentoRepository(IPedidoDAO iPedidoDAO) {
        this.iPedidoDAO = iPedidoDAO;
    }

    //Obtiene la lista con todos los pedidos
    public List<MaterialImpresion> obtenerTodos() throws SQLException {
        return iPedidoDAO.listarTodos();
    }

    //nose
    private void validarLimitesActivos(MaterialImpresion pedido) throws SQLException {

        //Revisa la cantidad de pedidos activos que tiene el cliente al que se le quiere registrar un nuevo pedido
        int activosCliente = iPedidoDAO.contarActivosPorCliente(pedido.getCliente().getRut());
        if (activosCliente >= MAX_ACTIVOS_CLIENTE) {
            //Si supera los pedidos maximos por cliente se arroja la exception
            throw new ValidacionException("Regla R2: El cliente ya tiene el máximo de " + MAX_ACTIVOS_CLIENTE + " pedidos activos.");
        }

        //Se obtiene el tipo de filamento y se guarda en la variable tipo
        String tipo = pedido.getTipoFilamento();

        //Aca la variable limiteTipo se iguala a el caso dentro de un switch
        int limiteTipo = switch (tipo) {
            case "FDM" -> MAX_FDM;
            case "SLA" -> MAX_SLA;
            case "NYL" -> MAX_NYL;
            default -> 0;
        };

        //Se consulta al dao cuantos pedidos hay sin entregar de el tipo de impresion y la cantidad se guarda en
        //activoTipo para comprobrar si se supero o igualo con la regla del negocio
        int activosTipo = iPedidoDAO.contarSinEntregarPorTipo(tipo);
        if (activosTipo >= limiteTipo) {
            throw new ValidacionException("Regla R3: Límite alcanzado para impresiones "
                    + tipo + " sin entregar (" + limiteTipo + " máximo).");
        }
    }

    //registra un pedido nuevo
    public void registrar(MaterialImpresion pedido) throws SQLException {
        //se valida que el pedido sea viable
        //si es viable el codigo sigue sino tira ValidacionException
        pedido.verificarViabilidadModelo();

        //si el codigo de el pedido es igual a alguno que esta en la BD tira la exception
        if (iPedidoDAO.buscarPorCodigo(pedido.getCodigoLote()).isPresent()) {
            throw new ValidacionException("El código de lote " + pedido.getCodigoLote() + " ya existe.");
        }

        //Comprueba que el pedido este dentro de las reglas de negocio 5 max por cliente activo, etc.
        validarLimitesActivos(pedido);

        //Se inserta el pedido utilizando el dao
        iPedidoDAO.insertar(pedido);
    }

    //actualiza el pedido sin modificar el codigo del lote ni el tipo de filamento
    public void actualizar(MaterialImpresion pedido) throws SQLException {
        //vuelve a verificar que el modelo sea viable
        pedido.verificarViabilidadModelo();
        //se actualiza utilizando el dao
        iPedidoDAO.actualizar(pedido);
    }

    //elimina un pedido donde coincida el codigo de lote
    public void eliminar(String codigoLote) throws SQLException {
        iPedidoDAO.eliminar(codigoLote);
    }

    //Avanca el estado del pedido siguendo la lista de pocibles estados
    public void avanzarEstado(MaterialImpresion pedido) throws SQLException {
        //Obtiene la pocision dentro de la lista para guardarla dentro del inndiceActual
        int indiceActual = ESTADOS.indexOf(pedido.getEstadoImpresion());

        //Si por alguna razon llega a tener un estado que no esta dentro de la lista arroja -1 y se ejecuta el if
        if (indiceActual == -1) {
            throw new ValidacionException("El estado actual '" + pedido.getEstadoImpresion() + "' no es válido.");
        }

        //Si el pedido es igual a el "Entregado" de la lista arroja la exception
        if (pedido.getEstadoImpresion().equals(ESTADOS.get(5))) {
            throw new ValidacionException("El pedido ya se encuentra en estado Entregado.");
        }

        //Se obtiene el ESTADO siguiente al indiceActual para luego actualizar el Objeto y los datos
        //de la BD
        String siguienteEstado = ESTADOS.get(indiceActual + 1);
        iPedidoDAO.actualizarEstado(pedido.getCodigoLote(), siguienteEstado);
        pedido.setEstadoImpresion(siguienteEstado);
    }
}