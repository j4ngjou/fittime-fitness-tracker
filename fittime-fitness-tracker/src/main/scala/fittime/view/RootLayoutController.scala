package fittime.view

import fittime.MyApp
import javafx.fxml.FXML
import scalafx.application.Platform

class RootLayoutController:

  //Reference to the main application
  var mainApp: MyApp.type = _

  def setMainApp(app: MyApp.type): Unit =
    mainApp = app

  //MENU ACTIONS

  @FXML
  def handleLogout(): Unit =
    //Clear User Session
    MyApp.currentUser = None
    println("User logged out.")

    //Return to Login Screen
    MyApp.showLogin()

  @FXML
  def handleAbout(): Unit =
    val resource = getClass.getResource("/fittime/view/About.fxml")
    val loader = new javafx.fxml.FXMLLoader(resource)
    val page = loader.load().asInstanceOf[javafx.scene.Parent]

    val dialogStage = new javafx.stage.Stage()
    dialogStage.setTitle("About FitTime")
    dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL)
    dialogStage.initOwner(mainApp.stage)
    dialogStage.setScene(new javafx.scene.Scene(page))

    dialogStage.getIcons.add(new javafx.scene.image.Image(getClass.getResourceAsStream("icon.png")))

    val controller = loader.getController[fittime.view.AboutController]
    controller.setDialogStage(dialogStage)

    dialogStage.showAndWait()

  @FXML
  def handleExit(): Unit =
    Platform.exit()

end RootLayoutController