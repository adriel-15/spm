package com.rosan.spm.view_models;

import com.rosan.spm.models.PropertyDisplayModel;
import com.rosan.spm.services.PropertyService;
import com.rosan.spm.views.AddPropertyView;
import com.rosan.spm.views.EditPropertyView;
import com.rosan.spm.views.PaymentView;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

public class HomeViewModel {

    private final PropertyService propertyService;
    private final ObservableList<PropertyDisplayModel> properties;
    private final ObjectProperty<PropertyDisplayModel> selectedProperty;

    public HomeViewModel(PropertyService propertyService){
        this.propertyService = propertyService;
        this.properties = FXCollections.observableArrayList();
        this.selectedProperty = new SimpleObjectProperty<>();
        loadProperties();
    }

    private void loadProperties(){
        List<PropertyDisplayModel> fetchProperties = propertyService.getAll();
        properties.setAll(fetchProperties);
    }

    public ObservableList<PropertyDisplayModel> getProperties() {
        return properties;
    }

    public ObjectProperty<PropertyDisplayModel> selectedProperty(){
        return selectedProperty;
    }

    public PropertyDisplayModel getSelectedProperty(){
        return selectedProperty.get();
    }

    public void onEditPropertyClick(Stage stage){
        EditPropertyViewModel editPropertyViewModel = new EditPropertyViewModel(propertyService,selectedProperty.get().getLeaseId());
        EditPropertyView editPropertyView = new EditPropertyView(editPropertyViewModel);
        editPropertyView.start(stage);
    }

    public void onAddPropertyClick(Stage stage){
        AddPropertyViewModel addPropertyViewModel = new AddPropertyViewModel(propertyService);
        AddPropertyView addPropertyView = new AddPropertyView(addPropertyViewModel);
        addPropertyView.start(stage);
    }

    public void onDeletePropertyClick(Stage stage){
        PropertyDisplayModel selected = getSelectedProperty();
        if (selected == null) {
            return;
        }

        // Show confirmation dialog
        boolean confirmed = showDeleteConfirmation(stage, selected);

        if (confirmed) {
            try {
                // Perform deletion
                propertyService.deleteProperty(selected.getPropertyId());

                // Remove from observable list
                properties.remove(selected);

                // Show success message
                showDeleteSuccess(stage, selected);
            } catch (Exception e) {
                // Show error message if deletion fails
                showDeleteError(stage, e.getMessage());
            }
        }

    }

    public void onDoubleClickItem(Stage stage){
        PaymentViewModel paymentViewModel = new PaymentViewModel(propertyService,selectedProperty.get().getLeaseId());
        PaymentView paymentView = new PaymentView(paymentViewModel);
        paymentView.start(stage);
    }

    private boolean showDeleteConfirmation(Stage ownerStage, PropertyDisplayModel property) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(ownerStage);
        alert.setTitle("Confirmar Eliminación");
        alert.setHeaderText("¿Está seguro de eliminar esta propiedad?");
        alert.setContentText(
                "Propiedad: " + property.getPropertyName() + "\n" +
                        "Inquilino: " + property.getTenantName() + "\n" +
                        "Alquiler: " + property.getPropertyLease() + "\n\n" +
                        "Esta acción no se puede deshacer."
        );

        // Customize buttons
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.YES;
    }

    private void showDeleteSuccess(Stage ownerStage, PropertyDisplayModel property) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(ownerStage);
        alert.setTitle("Eliminación Exitosa");
        alert.setHeaderText("Propiedad eliminada correctamente");
        alert.setContentText("La propiedad \"" + property.getPropertyName() + "\" ha sido eliminada.");
        alert.showAndWait();
    }

    private void showDeleteError(Stage ownerStage, String errorMessage) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(ownerStage);
        alert.setTitle("Error al Eliminar");
        alert.setHeaderText("No se pudo eliminar la propiedad");
        alert.setContentText("Error: " + errorMessage);
        alert.showAndWait();
    }
}
