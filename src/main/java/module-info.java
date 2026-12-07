module cl.duoc.tecnorescate {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.tecnorescate to javafx.fxml;
    opens cl.duoc.tecnorescate.controller to javafx.fxml;
    opens cl.duoc.tecnorescate.model to javafx.base;

    exports cl.duoc.tecnorescate;
    exports cl.duoc.tecnorescate.model;
    exports cl.duoc.tecnorescate.controller;
    //exports cl.duoc.tecnorescate.dao;
    //exports cl.duoc.tecnorescate.repository;
    //exports cl.duoc.tecnorescate.util;
}