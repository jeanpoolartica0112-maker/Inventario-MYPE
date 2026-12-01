package pe.edu.utp.mypeinventario.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.utp.mypeinventario.domain.ProveedorMayorista;
import pe.edu.utp.mypeinventario.repository.Repositories;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorMayoristaController extends CrudController<ProveedorMayorista> {
    @org.springframework.web.bind.annotation.PutMapping("/{id}")
    public ProveedorMayorista editar(@org.springframework.web.bind.annotation.PathVariable("id") String id,@org.springframework.web.bind.annotation.RequestBody ProveedorMayorista p){
        var actual=repo.getById(id);if(actual==null)throw new IllegalArgumentException("Proveedor no encontrado");
        pe.edu.utp.mypeinventario.config.DomainValidation.validate(p);actual.setRazonSocial(p.getRazonSocial());actual.setCategoriaAtendida(p.getCategoriaAtendida());actual.setContacto(p.getContacto());return repo.add(id,actual);
    }
    public ProveedorMayoristaController(Repositories repositories) {
        super(repositories.proveedores, "ProveedorMayorista");
    }
}

