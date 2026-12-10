package com.ejemplo.ProyectoTareas;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TareaServicio {

    @Autowired
    private TareaRepositorio tareaRepositorio;
    //"findAll" crea todas las tareas de base de datos
    public List<Tarea> findAll() {
        return tareaRepositorio.findAll();
    }
    //Save guarda todas las tareas en la base de datos
    public void save(Tarea tarea) {
        tareaRepositorio.save(tarea);
    }
    //Borra las tareas "Clave primaria identifica cualquier elemento en la base de datos"
    public void delete(Long idTarea) {
        tareaRepositorio.deleteById(idTarea);
    }

    // Se encuentra tarea por su id
    //findById permitye localizae registro por identificador, regresa una tarea
    public Tarea findById(Long idTarea) {
        return tareaRepositorio.findById(idTarea)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));
    }

    // Se actualiza una tarea existente
    public void update(Long idTarea, Tarea tareaActualizada) {
        Optional<Tarea> tareaExistente = tareaRepositorio.findById(idTarea);
        if (tareaExistente.isPresent()) {
            tareaExistente.get().setTitulo(tareaActualizada.getTitulo());
            tareaExistente.get().setDescripcion(tareaActualizada.getDescripcion());
            tareaExistente.get().setRealizada(tareaActualizada.getRealizada());
            tareaRepositorio.save(tareaExistente.get());
        }
    }
}

