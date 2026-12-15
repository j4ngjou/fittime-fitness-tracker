package fittime.view

import fittime.MyApp
import fittime.model.User
import fittime.util.UserDatabase
import javafx.fxml.FXML
import javafx.scene.control.{TextField, PasswordField, DatePicker, CheckBox, DateCell}
import javafx.util.Callback
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import java.time.{LocalDate, Period}

class RegisterController:

  @FXML var regEmailField: TextField = _
  @FXML var regPasswordField: PasswordField = _
  @FXML var regPasswordFieldVisible: TextField = _
  @FXML var regDobField: DatePicker = _
  @FXML var regHeightField: TextField = _
  @FXML var regWeightField: TextField = _
  @FXML var ageCheckBox: CheckBox = _

  @FXML
  def initialize(): Unit = {
    if (regPasswordField != null && regPasswordFieldVisible != null) {
      regPasswordFieldVisible.textProperty().bindBidirectional(regPasswordField.textProperty())
    }

    regDobField.setDayCellFactory(new Callback[DatePicker, DateCell] {
      override def call(param: DatePicker): DateCell = new DateCell {
        override def updateItem(item: LocalDate, empty: Boolean): Unit = {
          super.updateItem(item, empty)

          // If the date is in the future, disable it
          if (item != null && item.isAfter(LocalDate.now())) {
            setDisable(true)
            setStyle("-fx-background-color: #ffcccc;") // Optional: Turn future dates light red
          }
        }
      }
    })
  }

  @FXML
  def handlePeekPressed(): Unit = {
    regPasswordFieldVisible.setVisible(true)
    regPasswordField.setVisible(false)
  }

  @FXML
  def handlePeekReleased(): Unit = {
    regPasswordFieldVisible.setVisible(false)
    regPasswordField.setVisible(true)
  }

  @FXML
  def handleRegister(): Unit =
    if (!ageCheckBox.isSelected) {
      showAlert("Age Verification Required", "You must check the box to confirm you are at least 13 years old.")
      return
    }

    if (regDobField.getValue == null) {
      showAlert("Invalid Date", "Please select your birth date.")
      return
    }

    val dob = regDobField.getValue
    val today = LocalDate.now()
    val age = Period.between(dob, today).getYears

    if (age < 13) {
      showAlert("Age Restriction", s"You are currently $age years old. You must be at least 13 years old to use FitTime.")
      return
    }

    val email = regEmailField.getText()
    val pass = regPasswordField.getText()

    if (email.isEmpty || pass.isEmpty) {
      showAlert("Error", "Fields cannot be empty")
      return
    }

    if (!UserDatabase.isPasswordValid(pass)) {
      showAlert("Weak Password", "Password must have 1 Upper, 1 Lower, and 1 Special Character.")
      return
    }

    try
      val height = regHeightField.getText().toDouble
      val weight = regWeightField.getText().toDouble

      val newUser = User(email, pass, dob, height, weight)

      if (UserDatabase.registerUser(newUser)) {
        new Alert(AlertType.Information) {
          initOwner(MyApp.stage)
          headerText = "Success"
          contentText = "Account created! Please login."
        }.showAndWait()

        MyApp.showLogin()
      } else {
        showAlert("Error", "Email already exists.")
      }

    catch
      case e: NumberFormatException =>
        showAlert("Input Error", "Height and Weight must be numbers.")

  @FXML
  def handleCancel(): Unit =
    MyApp.showLogin()

  def showAlert(header: String, content: String): Unit =
    new Alert(AlertType.Error) {
      initOwner(MyApp.stage)
      headerText = header
      contentText = content
    }.showAndWait()

end RegisterController