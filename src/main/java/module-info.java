module n.game.gameprogresstracker {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires java.sql;
    requires java.prefs;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires okhttp3;
    requires org.controlsfx.controls;
    requires ch.qos.logback.classic;

    opens n.game.gameprogresstracker to javafx.fxml;
    opens n.game.gameprogresstracker.controller to javafx.fxml;
    opens n.game.gameprogresstracker.model to javafx.fxml, com.fasterxml.jackson.databind;
    opens n.game.gameprogresstracker.service to com.fasterxml.jackson.databind;
    
    exports n.game.gameprogresstracker;
    exports n.game.gameprogresstracker.model;
    exports n.game.gameprogresstracker.controller;
    exports n.game.gameprogresstracker.service;
}