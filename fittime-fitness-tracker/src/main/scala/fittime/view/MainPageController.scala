package fittime.view

import fittime.MyApp
import fittime.model.Activity
import javafx.fxml.FXML
import javafx.scene.control.{TableView, TableColumn}
import java.time.LocalDate

class MainPageController:

  @FXML var activityTable: TableView[Activity] = _
  @FXML var dateColumn: TableColumn[Activity, LocalDate] = _
  @FXML var typeColumn: TableColumn[Activity, String] = _
  @FXML var caloriesColumn: TableColumn[Activity, Int] = _

  // Reference to Main App
  var mainApp: MyApp.type = _

  @FXML
  def initialize(): Unit =
    dateColumn.setCellValueFactory(cellData => cellData.getValue.dateProperty)
    typeColumn.setCellValueFactory(cellData => cellData.getValue.typeProperty)
    caloriesColumn.setCellValueFactory(cellData => cellData.getValue.caloriesBurnedProperty)

  def setMainApp(app: MyApp.type): Unit =
    mainApp = app
    activityTable.setItems(mainApp.workoutData)

end MainPageController