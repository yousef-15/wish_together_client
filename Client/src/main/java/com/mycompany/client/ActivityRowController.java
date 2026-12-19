/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.client;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;
/**
 * FXML Controller class
 *
 * @author HP
 */
public class ActivityRowController implements Initializable {


    @FXML
    private HBox activityRow;
    @FXML
    private StackPane iconPane;
    @FXML
    private SVGPath svgIcon;
    @FXML
    private Label titleLabel;
    @FXML
    private Label detailLabel;
    @FXML
    private Label timeLabel;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
