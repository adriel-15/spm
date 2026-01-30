package com.rosan.spm.view_models;

import com.rosan.spm.models.EditPropertyModel;
import com.rosan.spm.services.PropertyService;
import com.rosan.spm.views.HomeView;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.stage.Stage;

public class EditPropertyViewModel {

    private final PropertyService propertyService;

    private final EditPropertyModel editPropertyModel;
    private final BooleanProperty formValid = new SimpleBooleanProperty(false);

    public EditPropertyViewModel(PropertyService propertyService,int leaseId){
        this.propertyService = propertyService;
        this.editPropertyModel = propertyService.getById(leaseId);
        setupValidation();
    }

    private void setupValidation() {
        BooleanBinding validBinding = editPropertyModel.propertyName().isNotEmpty()
                .and(editPropertyModel.tenantName().isNotEmpty())
                .and(editPropertyModel.tenantPhone().isNotEmpty())
                .and(editPropertyModel.startDate().isNotNull())
                .and(editPropertyModel.leaseAmount().greaterThan(0));

        formValid.bind(validBinding);
    }

    public BooleanProperty formValidProperty() {
        return formValid;
    }

    public EditPropertyModel getEditPropertyModel() {
        return editPropertyModel;
    }

    public void onEditPropertyClick(Stage stage){
        //add the lease with the service
        propertyService.editProperty(editPropertyModel);

        HomeViewModel homeViewModel = new HomeViewModel(propertyService);
        HomeView homeView = new HomeView(homeViewModel);
        homeView.start(stage);
        //show a success popup
    }

    public void onGoHomeClick(Stage stage){
        HomeViewModel homeViewModel = new HomeViewModel(propertyService);
        HomeView homeView = new HomeView(homeViewModel);
        homeView.start(stage);
    }
}
