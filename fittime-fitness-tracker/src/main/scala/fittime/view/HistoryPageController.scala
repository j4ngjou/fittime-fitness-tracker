package fittime.view

import fittime.MyApp
import fittime.model.{Activity, Strength} // Added Strength import
import fittime.util.WorkoutDatabase
import javafx.fxml.FXML
import javafx.scene.control.{TableView, TableColumn, Alert}
import javafx.beans.property.SimpleObjectProperty // Added for custom calculation
import scalafx.stage.FileChooser
import scalafx.stage.FileChooser.ExtensionFilter
import java.io.{File, PrintWriter}
import java.time.LocalDate

class HistoryPageController:

  @FXML var activityTable: TableView[Activity] = _
  @FXML var dateColumn: TableColumn[Activity, LocalDate] = _
  @FXML var descColumn: TableColumn[Activity, String] = _
  @FXML var caloriesColumn: TableColumn[Activity, Int] = _ // Ensure this is Int

  var mainApp: MyApp.type = _

  @FXML
  def initialize(): Unit =
    dateColumn.setCellValueFactory(cellData => cellData.getValue.dateProperty)
    descColumn.setCellValueFactory(cellData => cellData.getValue.descriptionProperty)

    caloriesColumn.setCellValueFactory(cellData => {
      val activity = cellData.getValue
      activity match {
        case s: Strength =>
          val cal = (s.weightKg * s.reps * 0.1).toInt
          new SimpleObjectProperty(cal)
        case _ =>
          new SimpleObjectProperty(activity.caloriesBurned)
      }
    })

  def setMainApp(app: MyApp.type): Unit =
    mainApp = app
    activityTable.setItems(mainApp.workoutData)

  @FXML
  def handleDelete(): Unit =
    val selectedIndex = activityTable.getSelectionModel.getSelectedIndex
    if (selectedIndex >= 0) {
      val selectedWorkout = activityTable.getItems.get(selectedIndex)

      if (MyApp.currentUser.isDefined) {
        WorkoutDatabase.deleteWorkout(MyApp.currentUser.get.email, selectedWorkout)
      }

      activityTable.getItems.remove(selectedIndex)
      mainApp.workoutData.remove(selectedWorkout)

    } else {
      new Alert(Alert.AlertType.WARNING) {
        initOwner(MyApp.stage)
        setTitle("No Selection")
        setHeaderText("No Workout Selected")
        setContentText("Please select a workout in the table to delete.")
      }.showAndWait()
    }

  @FXML
  def handleExport(): Unit =
    val fileChooser = new FileChooser()
    fileChooser.setTitle("Export Workout Data")
    fileChooser.getExtensionFilters.add(new ExtensionFilter("CSV Files", "*.csv"))

    val file = fileChooser.showSaveDialog(MyApp.stage)

    if (file != null) {
      saveDataToFile(file)
    }

  def saveDataToFile(file: File): Unit =
    try {
      val writer = new PrintWriter(file)
      writer.println("Date,Description,Calories")

      val iter = mainApp.workoutData.iterator
      while(iter.hasNext) {
        val w = iter.next()
        val exportCal = w match
          case s: Strength => (s.weightKg * s.reps * 0.1).toInt
          case _ => w.caloriesBurned

        writer.println(s"${w.dateProperty.value},${w.description},$exportCal")
      }
      writer.close()

      new Alert(Alert.AlertType.INFORMATION) {
        initOwner(MyApp.stage)
        setTitle("Success")
        setHeaderText("Export Successful")
        setContentText(s"Data saved to ${file.getName}")
      }.showAndWait()

    } catch {
      case e: Exception =>
        new Alert(Alert.AlertType.ERROR) {
          initOwner(MyApp.stage)
          setTitle("Error")
          setHeaderText("Could not save data")
          setContentText(e.getMessage)
        }.showAndWait()
    }

end HistoryPageController