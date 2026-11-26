
package co.com.bancoomeva.backlog.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.dto.proveedor.ProveedorRequests;
import co.com.bancoomeva.backlog.dto.proveedor.ProveedorResponses;
import co.com.bancoomeva.backlog.model.Proveedor;
import co.com.bancoomeva.backlog.repository.ProveedorRepository;

@Service
public class ProveedorService {

    private final ProveedorRepository proveedores;

    public ProveedorService(ProveedorRepository proveedores) {
        this.proveedores = proveedores;
    }

    @Transactional(readOnly = true)
    public List<ProveedorResponses.Proveedor> listar() {
        return proveedores.findAllByOrderByNombreAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProveedorResponses.Proveedor> listarActivos() {
        return proveedores.findByActivoTrueOrderByNombreAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProveedorResponses.Proveedor obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public ProveedorResponses.Proveedor guardar(
            Long id,
            ProveedorRequests.Proveedor request) {

        if (request == null) {
            throw error(HttpStatus.BAD_REQUEST, "Datos requeridos");
        }

        String nombre = requerido(request.nombre(), "Nombre");
        String nit = requerido(request.nit(), "NIT");
        String tipo = requerido(request.tipo(), "Tipo")
                .toUpperCase(java.util.Locale.ROOT);

        if (!tipo.equals("DESARROLLO")
                && !tipo.equals("CALIDAD")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de proveedor debe ser DESARROLLO o CALIDAD"
            );
        }

        if (request.capacidadSprintReferencia() == null
                || request.capacidadSprintReferencia().signum() < 0) {
            throw error(HttpStatus.BAD_REQUEST,
                    "La capacidad por sprint debe ser mayor o igual a cero");
        }

        if (request.activo() == null) {
            throw error(HttpStatus.BAD_REQUEST, "Estado requerido");
        }

        boolean duplicado = id == null
                ? proveedores.existsByNit(nit)
                : proveedores.existsByNitAndIdNot(nit, id);

        if (duplicado) {
            throw error(HttpStatus.CONFLICT,
                    "Ya existe un proveedor con ese NIT");
        }

        Proveedor proveedor = id == null
                ? new Proveedor()
                : buscar(id);

        proveedor.setNombre(nombre);
        proveedor.setNit(nit);
        proveedor.setTipo(tipo);
        proveedor.setCapacidadSprintReferencia(
                request.capacidadSprintReferencia());
        proveedor.setActivo(request.activo());
        proveedor.setFechaActualizacion(LocalDateTime.now());

        return toResponse(proveedores.save(proveedor));
    }

    @Transactional
    public ProveedorResponses.Proveedor cambiarEstado(
            Long id,
            ProveedorRequests.Estado request) {

        if (request == null || request.activo() == null) {
            throw error(HttpStatus.BAD_REQUEST, "Estado requerido");
        }

        Proveedor proveedor = buscar(id);
        proveedor.setActivo(request.activo());
        proveedor.setFechaActualizacion(LocalDateTime.now());

        return toResponse(proveedores.save(proveedor));
    }

    private Proveedor buscar(Long id) {
        if (id == null) {
            throw error(HttpStatus.BAD_REQUEST, "ID requerido");
        }

        return proveedores.findById(id)
                .orElseThrow(() -> error(
                        HttpStatus.NOT_FOUND,
                        "Proveedor inexistente"));
    }

    private String requerido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw error(HttpStatus.BAD_REQUEST,
                    campo + " es obligatorio");
        }
        return valor.trim();
    }

    private ResponseStatusException error(
            HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }

    private ProveedorResponses.Proveedor toResponse(Proveedor p) {
        return new ProveedorResponses.Proveedor(
                p.getId(),
                p.getNombre(),
                p.getNit(),
                p.getTipo(),
                p.getCapacidadSprintReferencia(),
                p.getActivo(),
                p.getFechaCreacion(),
                p.getFechaActualizacion()
        );
    }
}
