
package co.com.bancoomeva.backlog.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.dto.catalogo.CatalogoRequests;
import co.com.bancoomeva.backlog.model.Catalogo;
import co.com.bancoomeva.backlog.model.CatalogoValor;
import co.com.bancoomeva.backlog.repository.CatalogoRepository;
import co.com.bancoomeva.backlog.repository.CatalogoValorRepository;

@Service
public class CatalogoService {

    private final CatalogoRepository catalogos;
    private final CatalogoValorRepository valores;

    public CatalogoService(
            CatalogoRepository catalogos,
            CatalogoValorRepository valores) {

        this.catalogos = catalogos;
        this.valores = valores;
    }

    @Transactional(readOnly = true)
    public List<Catalogo> listarCatalogos() {
        return catalogos.findAllByOrderByOrdenAsc();
    }

    @Transactional(readOnly = true)
    public List<CatalogoValor> listarValores(String codigo) {
        Catalogo catalogo = buscarCatalogo(codigo);
        return valores.findByCatalogoIdOrderByOrdenAsc(
            catalogo.getId()
        );
    }

    @Transactional
    public CatalogoValor guardarValor(
            String codigo,
            Long id,
            CatalogoRequests.Valor request) {

        Catalogo catalogo = buscarCatalogo(codigo);
        validarAdministrable(catalogo);

        String codigoValor = request.codigo().trim().toUpperCase();
        String nombreValor = request.nombre().trim();

        CatalogoValor valor;

        if (id == null) {
            if (valores.existsByCatalogoIdAndCodigo(
                    catalogo.getId(), codigoValor)) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un valor con ese código"
                );
            }

            valor = new CatalogoValor();
            valor.setCatalogoId(catalogo.getId());

        } else {
            valor = valores.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Valor de catálogo inexistente"
                ));

            if (!valor.getCatalogoId().equals(catalogo.getId())) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El valor no pertenece al catálogo indicado"
                );
            }

            if (valores.existsByCatalogoIdAndCodigoAndIdNot(
                    catalogo.getId(), codigoValor, id)) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otro valor con ese código"
                );
            }
        }

        valor.setCodigo(codigoValor);
        valor.setNombre(nombreValor);
        valor.setOrden(request.orden());
        valor.setActivo(request.activo());
        valor.setFechaActualizacion(LocalDateTime.now());

        return valores.save(valor);
    }

    @Transactional
    public CatalogoValor cambiarEstado(
            String codigo,
            Long id,
            CatalogoRequests.Estado request) {

        Catalogo catalogo = buscarCatalogo(codigo);
        validarAdministrable(catalogo);

        CatalogoValor valor = valores.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Valor de catálogo inexistente"
            ));

        if (!valor.getCatalogoId().equals(catalogo.getId())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El valor no pertenece al catálogo indicado"
            );
        }

        valor.setActivo(request.activo());
        valor.setFechaActualizacion(LocalDateTime.now());

        return valores.save(valor);
    }

    private Catalogo buscarCatalogo(String codigo) {
        return catalogos.findByCodigo(codigo)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Catálogo inexistente: " + codigo
            ));
    }

    private void validarAdministrable(Catalogo catalogo) {
        if (!Boolean.TRUE.equals(catalogo.getAdministrable())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Este catálogo es de sistema y no permite modificaciones"
            );
        }

        if (!Boolean.TRUE.equals(catalogo.getActivo())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El catálogo se encuentra inactivo"
            );
        }
    }
}
