package fittime.view

import fittime.MyApp
import fittime.model.Strength
import javafx.fxml.FXML
import javafx.scene.chart.{CategoryAxis, LineChart, XYChart}
import javafx.scene.control.Tooltip
import scalafx.Includes.observableList2ObservableBuffer
import java.time.format.DateTimeFormatter
import scala.jdk.CollectionConverters._

class AnalyticsController:

  @FXML var calorieChart: LineChart[String, Number] = _
  @FXML var xAxis: CategoryAxis = _

  var mainApp: MyApp.type = _

  def setMainApp(app: MyApp.type): Unit =
    mainApp = app
    updateChart()

  @FXML
  def handleRefresh(): Unit =
    updateChart()

  def updateChart(): Unit =
    if (mainApp != null) {
      calorieChart.getData.clear()
      calorieChart.setAnimated(false)

      val series = new XYChart.Series[String, Number]()
      // Updated Label to match the data
      series.setName("Calories Burned (Est.)")

      // Group by Date
      val groupedData = mainApp.workoutData.groupBy(_.dateProperty.value)
      val sortedDates = groupedData.keys.toList.sortWith((d1, d2) => d1.isBefore(d2))

      val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")

      for (date <- sortedDates) {
        val workoutsOnThisDay = groupedData(date)

        // --- RESTORED CALORIE FORMULA ---
        // (Weight * Reps) * 0.1
        val totalCalories = workoutsOnThisDay.map {
          case s: Strength => (s.weightKg * s.reps) * 0.1
          case _ => 0.0
        }.sum

        val dateLabel = date.format(formatter)
        val dataPoint = new XYChart.Data[String, Number](dateLabel, totalCalories)
        series.getData.add(dataPoint)
      }

      calorieChart.getData.add(series)

      // Add Tooltips
      for (data <- series.getData.asScala) {
        val node = data.getNode
        val valNum = data.getYValue

        if (node != null) {
          // Tooltip fix included
          Tooltip.install(node, new Tooltip(f"${valNum.doubleValue()}%.1f"))

          node.setOnMouseEntered(_ => node.setStyle("-fx-scale-x: 1.5; -fx-scale-y: 1.5;"))
          node.setOnMouseExited(_ => node.setStyle(""))
        }
      }
    }

end AnalyticsController