module com.railway.railwaymanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.json;
    requires java.net.http;
    requires itextpdf;

    opens com.railway.railwaymanagementsystem to javafx.fxml;
    opens controller to javafx.fxml;
    opens model to javafx.base;

    exports com.railway.railwaymanagementsystem;
    exports controller;
    exports model;
    exports service;
    exports util;
    exports config;
}