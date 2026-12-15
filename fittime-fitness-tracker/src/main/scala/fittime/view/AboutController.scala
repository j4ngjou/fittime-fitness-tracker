package fittime.view

import javafx.fxml.FXML
import javafx.stage.Stage
import javafx.scene.control.Button

class AboutController:

  // This variable captures the button from the FXML
  @FXML var closeButton: Button = _

  var dialogStage: Stage = _

  def setDialogStage(stage: Stage): Unit =
    dialogStage = stage

  @FXML
  def handleClose(): Unit =
    if (dialogStage != null) dialogStage.close()
    // Fallback: if dialogStage isn't set, try to get the stage from the button itself
    else if (closeButton != null) {
      val stage = closeButton.getScene.getWindow.asInstanceOf[Stage]
      stage.close()
    }

end AboutController