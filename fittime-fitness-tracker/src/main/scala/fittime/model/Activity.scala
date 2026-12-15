package fittime.model

import scalafx.beans.property.{StringProperty, ObjectProperty}
import java.time.LocalDate

abstract class Activity(date: LocalDate, typeName: String) {
  val dateProperty = ObjectProperty[LocalDate](date)
  val typeProperty = StringProperty(typeName)
  def caloriesBurned: Int
  def description: String
  def caloriesBurnedProperty: ObjectProperty[Int] = ObjectProperty(caloriesBurned)
  def descriptionProperty: StringProperty = StringProperty(description)
}

class Cardio(date: LocalDate, val distanceKm: Double, val durationMin: Int)
  extends Activity(date, "Cardio") {
  override def caloriesBurned: Int = (distanceKm * durationMin * 0.5).toInt
  override def description: String = f"Run: $distanceKm%.1f km in $durationMin min"
}

// UPDATE: Added 'val reps: Int' to the constructor
class Strength(date: LocalDate, val bodyPart: String, val weightKg: Double, val reps: Int)
  extends Activity(date, "Strength") {

  val bodyPartProperty = StringProperty(bodyPart)

  // Adjusted calorie formula to include reps
  override def caloriesBurned: Int = (weightKg * reps * 0.05).toInt

  // UPDATE: Description now shows both Weight and Reps
  override def description: String = f"$bodyPart: ${weightKg}kg x $reps reps"
}