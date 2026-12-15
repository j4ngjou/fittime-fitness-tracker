package fittime.view

import fittime.MyApp
import fittime.util.UserDatabase
import javafx.fxml.FXML
import javafx.scene.control.{TextField, PasswordField}
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType

class LoginController:

  @FXML var emailField: TextField = _
  @FXML var passwordField: PasswordField = _

  @FXML
  def handleLogin(): Unit =
    val email = emailField.getText()
    val pass = passwordField.getText()

    import fittime.util.UserDatabase

    if UserDatabase.validateLogin(email, pass) then
      val loggedInUser = UserDatabase.getUser(email)

      MyApp.currentUser = loggedInUser

      MyApp.showMain()

    else
      new Alert(AlertType.Error) {
        initOwner(MyApp.stage)
        title = "Login Error"
        headerText = "Invalid Credentials"
        contentText = "Please check your email or password."
      }.showAndWait()

  @FXML
  def handleGoToRegister(): Unit =
    MyApp.showRegister()

end LoginController