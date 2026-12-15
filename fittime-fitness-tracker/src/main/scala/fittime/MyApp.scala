package fittime

import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.Includes._
import javafx.fxml.FXMLLoader
import scalafx.collections.ObservableBuffer
import fittime.model.Activity
import fittime.util.WorkoutDatabase
import fittime.model.User
import javafx.scene.image.Image

object MyApp extends JFXApp3:

  // DATA STORAGE
  val workoutData = new ObservableBuffer[Activity]()
  var currentUser: Option[User] = None

  override def start(): Unit =
    fittime.util.Database.setup()

    stage = new PrimaryStage():
      title = "FitTime"
      icons.add(new Image(getClass.getResourceAsStream("view/icon.png")))
      scene = new Scene(800, 700)
      // Load CSS globally
      scene().getStylesheets.add(getClass.getResource("view/style.css").toExternalForm)

    showLogin()

  // --- NAVIGATION METHODS ---

  def showLogin(): Unit =
    loadPage("/fittime/view/Login.fxml")
    stage.centerOnScreen()

  def showRegister(): Unit =
    loadPage("/fittime/view/Register.fxml")
  
  private def loadPage(fxmlPath: String): Unit =
    val resource = getClass.getResource(fxmlPath)
    val loader = new FXMLLoader(resource)
    val page = loader.load().asInstanceOf[javafx.scene.Parent]

    stage.scene().root = page
    stage.setWidth(800)
    stage.setHeight(700)

  def showMain(): Unit =
    workoutData.clear()
    if (currentUser.isDefined) {
      val userEmail = currentUser.get.email
      val savedWorkouts = WorkoutDatabase.loadWorkoutsForUser(userEmail)
      workoutData ++= savedWorkouts
    }

    // Load the RootLayout (WITH the Menu Bar)
    val rootLoader = new FXMLLoader(getClass.getResource("view/RootLayout.fxml"))
    val rootLayout = rootLoader.load().asInstanceOf[javafx.scene.layout.BorderPane]

    val rootController = rootLoader.getController[fittime.view.RootLayoutController]
    rootController.setMainApp(this)

    // Load the AppMain (The Tabs)
    val appLoader = new FXMLLoader(getClass.getResource("/fittime/view/AppMain.fxml"))
    val appMain = appLoader.load().asInstanceOf[javafx.scene.Node]

    val appController = appLoader.getController[fittime.view.AppMainController]()
    appController.setMainApp(this)

    rootLayout.setCenter(appMain)

    stage.scene().root = rootLayout

    // Resize for Main App
    stage.setWidth(900)
    stage.setHeight(800)
    stage.centerOnScreen()

end MyApp