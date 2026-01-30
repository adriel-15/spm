package com.rosan.spm.view_models;

import com.rosan.spm.models.AddPropertyModel;
import com.rosan.spm.services.PropertyService;
import com.rosan.spm.views.HomeView;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.stage.Stage;

public class AddPropertyViewModel {

    private final PropertyService propertyService;

    private final AddPropertyModel addPropertyModel;
    private final BooleanProperty formValid = new SimpleBooleanProperty(false);

    public AddPropertyViewModel(PropertyService propertyService){
        this.propertyService = propertyService;
        this.addPropertyModel = new AddPropertyModel();
        setupValidation();
    }

    private void setupValidation() {
        BooleanBinding validBinding = addPropertyModel.propertyName().isNotEmpty()
                .and(addPropertyModel.tenantName().isNotEmpty())
                .and(addPropertyModel.tenantPhone().isNotEmpty())
                .and(addPropertyModel.startDate().isNotNull())
                .and(addPropertyModel.leaseAmount().greaterThan(0));

        formValid.bind(validBinding);
    }

    public BooleanProperty formValidProperty() {
        return formValid;
    }

    public AddPropertyModel getAddPropertyModel() {
        return this.addPropertyModel;
    }

    public void onAddPropertyClick(Stage stage){
        //add the lease with the service
        propertyService.addProperty(addPropertyModel);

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
