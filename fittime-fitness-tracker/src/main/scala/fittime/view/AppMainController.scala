package fittime.view

import fittime.MyApp
import javafx.fxml.FXML

class AppMainController:

  // Injections for the tabs
  @FXML var historyPageController: HistoryPageController = _
  @FXML var workoutSessionPageController: WorkoutSessionController = _
  @FXML var analyticsPageController: AnalyticsController = _

  def setMainApp(mainApp: MyApp.type): Unit =
    // Pass mainApp to the sub-controllers so they can access data
    if (historyPageController != null) historyPageController.setMainApp(mainApp)
    if (analyticsPageController != null) analyticsPageController.setMainApp(mainApp)
  // if (workoutSessionPageController != null) ...

  @FXML
  def handleLogout(): Unit =
    MyApp.currentUser = None

    MyApp.showLogin()
    println("Logged out.")

end AppMainController