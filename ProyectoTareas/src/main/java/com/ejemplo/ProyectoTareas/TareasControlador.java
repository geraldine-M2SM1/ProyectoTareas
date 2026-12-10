package com.ejemplo.ProyectoTareas;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TareasControlador {

    @Autowired
    private TareaServicio tareaServicio;

    @FXML
    public ListView<Tarea> lstVwListaDeTareas;
    @FXML
    public TextField txtFldTitulo;
    @FXML
    public TextArea txtArDescripcion;
    @FXML
    public CheckBox chkBxRealizada;
    @FXML
    public Button btnNuevaTarea;
    @FXML
    public Button btnModificar;
    @FXML
    public Button btnEliminar;
    @FXML
    public Button btnGuardar;
    @FXML
    public Button btnSalir;

    ObservableList<Tarea> observableList;

    @FXML
    public void OnActionbtnNuevatarea(ActionEvent actionEvent) {
        Tarea nuevaTarea = new Tarea("Nueva tarea", "Descripción de la nueva tarea", false);
        observableList.add(nuevaTarea);
        lstVwListaDeTareas.getSelectionModel().select(nuevaTarea);
        lstVwListaDeTareas.scrollTo(nuevaTarea);
        txtFldTitulo.setDisable(false);
        txtArDescripcion.setDisable(false);
        chkBxRealizada.setDisable(false);
        txtFldTitulo.requestFocus();
        btnNuevaTarea.setDisable(true);
        btnModificar.setDisable(true);
        btnEliminar.setDisable(true);
        btnGuardar.setDisable(false);
    }

    @FXML
    public void OnActionbtnModificar(ActionEvent actionEvent) {
        txtFldTitulo.setDisable(false);
        txtArDescripcion.setDisable(false);
        chkBxRealizada.setDisable(false);
        txtFldTitulo.requestFocus();
        btnNuevaTarea.setDisable(true);
        btnModificar.setDisable(true);
        btnGuardar.setDisable(false);
        btnEliminar.setDisable(true);
    }

    @FXML
    public void OnActionbtnEliminar(ActionEvent actionEvent) {
        Tarea tareaSeleccionada = lstVwListaDeTareas.getSelectionModel().getSelectedItem();
        if (confirmarAccion("Eliminar tarea " + tareaSeleccionada.getTitulo()))
            observableList.remove(tareaSeleccionada);
    }

    @FXML
    public void OnActionbtnGuardar(ActionEvent actionEvent) {
        Tarea tareaSeleccionada = lstVwListaDeTareas.getSelectionModel().getSelectedItem();
        tareaSeleccionada.setTitulo(txtFldTitulo.getText());
        tareaSeleccionada.setDescripcion(txtArDescripcion.getText());
        tareaSeleccionada.setRealizada(chkBxRealizada.isSelected());
        // Encontramos el indice del elemento
        int index = observableList.indexOf(tareaSeleccionada);
        // Se notifica a nuestra lista que elemento fue encontrado
        // Forzando notificacion
        if (index != -1) {
            observableList.set(index, tareaSeleccionada);
            // set con el mismo objeto en el mismo índice dispara el evento de actualización
            btnGuardar.setDisable(true); // Se desabilita el boton de guardar
            reseleccionar(); // Se fuerza la actualizacion
        }
    }

    @FXML
    public void OnActionbtnSalir(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        WindowEvent closeEvent = new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST);
        stage.fireEvent(closeEvent);
    }

    /**
     * initialize es un método del controlador que es invocado
     * automáticamente inmediatamente después de haberse creado
     * la ventana del formulario y cargado la vista del formulario fxml
     * de JavaFx
     */
    public void initialize() {
        //  Inicializa la ObservableList
        observableList = FXCollections.observableArrayList();
        // Vinculamos la observableList con el ListView
        lstVwListaDeTareas.setItems(observableList);
        // Cargamos los datos iniciales (opcional, pero recomendado)
        List<Tarea> tareasIniciales = tareaServicio.findAll(); // Cargamos todas las tareas al observableList
        observableList.addAll(tareasIniciales);
        // Añadimos un escuchador ListChangeListener al observableList para detectar cambios en la lista
        observableList.addListener((ListChangeListener<Tarea>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    // Iterar sobre todos los elementos agregados en este cambio
                    for (Tarea tareaAgregada : change.getAddedSubList()) {
                        // Llamamos al servicio para guardar en la BD
                        tareaServicio.save(tareaAgregada);
                        System.out.println("Tarea guardada automáticamente en la BD: " + tareaAgregada.getTitulo());
                    }
                } else if (change.wasRemoved()) {
                    // Lógica de eliminación, si es necesario (ej. cuando el usuario presiona "Eliminar")
                    for (Tarea tareaRemovida : change.getRemoved()) {
                        tareaServicio.delete(tareaRemovida.getId());
                        lstVwListaDeTareas.getSelectionModel().clearSelection();
                    }
                } else if (change.wasUpdated()) {
                    System.out.println("--- Detección de Actualización de Tarea ---");
                    // change.getFrom() y change.getTo() definen el rango de índices actualizados
                    // Itera sobre el rango actualizado (generalmente será un solo índice)
                    for (int i = change.getFrom(); i < change.getTo(); i++) {
                        // Obtenemos el elemento que fue modificado
                        Tarea tareaModificada = observableList.get(i);
                        // Lógica de Persistencia
                        // Se guarda el cambio en la base de datos
                        tareaServicio.update(tareaModificada.getId(), tareaModificada);
                        System.out.println("Tarea con índice " + i +
                                " actualizada en la BD: " + tareaModificada.getTitulo());
                        // Es opcional forzar el refresco de la celda específica en el ListView
                        // Esto es redundante si se llama a listView.refresh() en el controlador,
                        // pero asegura la actualización si solo se confía en el Listener.
                        lstVwListaDeTareas.refresh();
                    } // Puede agregarse más lógica para change.wasReplaced(), aquí no es necesario
                }
            }
        });

        // Añadir un escuchador de evento que será notificado cuando haya cambios en la selección
        // del control de lista lstVwListaDeTareas
        lstVwListaDeTareas.getSelectionModel().selectedItemProperty().addListener(
                (observableValue, oldValue, newValue) -> {
                    if (newValue != null) {
                        txtFldTitulo.setText(newValue.getTitulo()); // Mostrar el título de la tarea seleccionada en el TextField
                        txtArDescripcion.setText(newValue.getDescripcion()); // Mostrar el título de la tarea seleccionada en el TextField
                        chkBxRealizada.setIndeterminate(false);
                        chkBxRealizada.setIndeterminate(false);
                        chkBxRealizada.setSelected(newValue.isRealizada()); // Mostrar el estado de realizada de la tarea
                        txtFldTitulo.setDisable(true); // Deshabilitar el control del título
                        txtArDescripcion.setDisable(true); // Deshabilitar el control de la descripción
                        chkBxRealizada.setDisable(true); // Deshabilitar el control de realizada
                        btnNuevaTarea.setDisable(false); // Habilitar el botón de nueva tarea
                        btnModificar.setDisable(false); // Habilitar el botón de modificar
                        btnEliminar.setDisable(false); // Habilitar el botón de eliminar
                        btnGuardar.setDisable(true); // Deshabilitar el botón de guardar
                    } else {
                        // Si no hay selección
                        txtFldTitulo.setText("");
                        txtArDescripcion.setText("");
                        chkBxRealizada.setIndeterminate(true);
                        chkBxRealizada.setIndeterminate(true);
                        btnNuevaTarea.setDisable(false); // Habilitar el botón de nueva tarea
                        btnModificar.setDisable(true); // Deshabilitar el botón de modificar
                        btnEliminar.setDisable(true); // Deshabilitar el botón de eliminar
                        btnGuardar.setDisable(true); // Deshabilitar el botón de guardar
                    }
                }
        );
    }

    // Métodos auxiliares llamados en Eliminar y Guardar
    private boolean confirmarAccion(String pregunta) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar acción");
        alert.setHeaderText(pregunta);
        alert.setContentText("¿Estás seguro?");
        Optional<ButtonType> resp = alert.showAndWait();
        return resp.isPresent() && resp.get() == ButtonType.OK;
    }

    private void reseleccionar() {
        int index = lstVwListaDeTareas.getSelectionModel().getSelectedIndex();
        lstVwListaDeTareas.getSelectionModel().clearSelection();
        lstVwListaDeTareas.getSelectionModel().select(index);
    }
}
