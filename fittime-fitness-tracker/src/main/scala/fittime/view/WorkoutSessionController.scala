package fittime.view

import fittime.MyApp
import fittime.model.Strength
import fittime.util.WorkoutDatabase
import javafx.fxml.FXML
import javafx.scene.control.{Label, TextField}
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import scalafx.animation.KeyFrame
import scalafx.animation.Timeline
import scalafx.util.Duration
import java.time.LocalDate

class WorkoutSessionController:

  // --- SET TRACKER UI ---
  @FXML var repLabel: Label = _
  @FXML var exerciseNameField: TextField = _
  @FXML var weightField: TextField = _

  var currentReps = 0

  @FXML
  def handleIncreaseRep(): Unit =
    currentReps += 1
    updateRepLabel()

  @FXML
  def handleDecreaseRep(): Unit =
    if currentReps > 0 then
      currentReps -= 1
      updateRepLabel()

  def updateRepLabel(): Unit =
    repLabel.setText(currentReps.toString)

  @FXML
  def handleSaveSet(): Unit =
    val name = exerciseNameField.getText()
    val weightText = weightField.getText()

    if (name == null || name.trim.isEmpty) {
      showAlert("Missing Input", "Please enter an Exercise Name.")
      return
    }

    if (weightText == null || weightText.trim.isEmpty) {
      showAlert("Missing Input", "Please enter the Weight.")
      return
    }

    if (currentReps <= 0) {
      showAlert("Invalid Reps", "Please track at least 1 rep.")
      return
    }

    var weight = 0.0
    try {
      weight = weightText.toDouble
    } catch {
      case e: NumberFormatException =>
        showAlert("Invalid Input", "Weight must be a valid number.")
        return
    }

    if (MyApp.currentUser.isDefined) {
      val email = MyApp.currentUser.get.email

      // Create Strength object
      val workout = new Strength(LocalDate.now(), name, weight, currentReps)

      // Save & Update
      WorkoutDatabase.saveWorkout(email, workout)
      MyApp.workoutData += workout

      println(s"Saved: $name - ${weight}kg - $currentReps reps")

      // Reset UI
      currentReps = 0
      updateRepLabel()
    }

  def showAlert(header: String, content: String): Unit =
    new Alert(AlertType.Warning) {
      initOwner(MyApp.stage)
      headerText = header
      contentText = content
    }.showAndWait()

  // --- REST TIMER UI ---
  @FXML var timerLabel: Label = _

  // NEW: The Custom Time Input Field
  @FXML var customTimeField: TextField = _

  var timeSeconds = 0
  var timeline: Timeline = _

  @FXML
  def handleTimerStart60(): Unit = startTimer(60)
  @FXML
  def handleTimerStart90(): Unit = startTimer(90)
  @FXML
  def handleTimerStart120(): Unit = startTimer(120)

  // NEW: Handle Custom Time Input
  @FXML
  def handleCustomTimer(): Unit =
    val input = customTimeField.getText()
    try {
      val seconds = input.toInt
      if (seconds > 0) {
        startTimer(seconds)
      } else {
        showAlert("Invalid Time", "Please enter a positive number of seconds.")
      }
    } catch {
      case e: NumberFormatException =>
        showAlert("Invalid Input", "Please enter a valid whole number for seconds.")
    }

  def startTimer(seconds: Int): Unit =
    if (timeline != null) timeline.stop()
    timeSeconds = seconds
    updateTimerLabel()
    timeline = new Timeline {
      cycleCount = Timeline.Indefinite
      keyFrames = Seq(
        KeyFrame(Duration(1000), onFinished = _ => {
          if (timeSeconds > 0) {
            timeSeconds -= 1
            updateTimerLabel()
          } else {
            timeline.stop()
          }
        })
      )
    }
    timeline.play()

  @FXML
  def handleTimerStop(): Unit =
    if (timeline != null) timeline.stop()
    timeSeconds = 0
    updateTimerLabel()

  def updateTimerLabel(): Unit =
    val minutes = timeSeconds / 60
    val seconds = timeSeconds % 60
    timerLabel.setText(f"$minutes%02d:$seconds%02d")

end WorkoutSessionController