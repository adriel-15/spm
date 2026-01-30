module com.rosan {
    requires javafx.controls;
    requires java.sql;
    requires java.naming;

    exports com.rosan.spm;
    exports com.rosan.spm.models;
    exports com.rosan.spm.view_models;
    exports com.rosan.spm.views;

    opens com.rosan.spm.views to javafx.graphics;
}
