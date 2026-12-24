/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.client;


import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import sharedClasses.Contribution;
/**
 * FXML Controller class
 *
 * @author Shahd
 */
public class ContributionRowController implements Initializable {


    @FXML
    private ImageView giftImage;
    @FXML
    private Label giftLabel;
    @FXML
    private Label recipientLabel;
    @FXML
    private Label amountLabel;
    @FXML
    private Label dateLabel;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // No gift pictures in the database yet
        giftImage.setVisible(false);
        giftImage.setManaged(false);
    }

    public void setContribution(Contribution c) {
        giftLabel.setText(c.getGiftName());
        recipientLabel.setText("For " + c.getRecipientName());
        amountLabel.setText(ProfileController.money(c.getAmount()));
        dateLabel.setText(c.getDate() == null ? ""
                : new SimpleDateFormat("MMM d, yyyy, h:mm a").format(c.getDate()));
    }    
    
}
