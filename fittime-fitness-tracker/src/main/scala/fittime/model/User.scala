package fittime.model

import java.time.LocalDate

case class User(
                 email: String,
                 pass: String,
                 birthDate: LocalDate,
                 heightCm: Double,
                 weightKg: Double
               ) {
  // Helper to turn this user into a text line for the file
  def toCSV: String = s"$email,$pass,$birthDate,$heightCm,$weightKg"
}

// Companion object to read from text back to User
object User {
  def fromCSV(line: String): User = {
    val parts = line.split(",")
    User(
      parts(0),
      parts(1),
      LocalDate.parse(parts(2)),
      parts(3).toDouble,
      parts(4).toDouble
    )
  }
}