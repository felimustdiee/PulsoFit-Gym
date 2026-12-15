module cl.duoc.pulsofit {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.pulsofit to javafx.fxml;
    opens cl.duoc.pulsofit.controller to javafx.fxml;
    opens cl.duoc.pulsofit.model to javafx.base;

    exports cl.duoc.pulsofit;
    exports cl.duoc.pulsofit.controller;
    exports cl.duoc.pulsofit.model;
    exports cl.duoc.pulsofit.dao;
    exports cl.duoc.pulsofit.repository;
    exports cl.duoc.pulsofit.conexion;
}
