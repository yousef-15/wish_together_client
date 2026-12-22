/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Navigate;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

/**
 *
 * @author HP
 */
public class NavigateHelper {
    public static void navigate(Node currentNode, String fxmlPath){

        try {
            Parent root = FXMLLoader.load(
                    NavigateHelper.class.getResource(fxmlPath)
            );
            
            currentNode.getScene().setRoot(root);
        } catch (IOException ex) {
            System.getLogger(NavigateHelper.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
