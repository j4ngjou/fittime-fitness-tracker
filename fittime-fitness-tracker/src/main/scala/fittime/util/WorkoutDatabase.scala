package fittime.util

import fittime.model.{Activity, Cardio, Strength}
import scala.collection.mutable.ListBuffer
import java.time.LocalDate

object WorkoutDatabase:

  def saveWorkout(userEmail: String, activity: Activity): Unit =
    val conn = Database.getConnection
    try {
      val query = "INSERT INTO workouts (user_email, type, date, param1, param2, reps) VALUES (?, ?, ?, ?, ?, ?)"
      val pstmt = conn.prepareStatement(query)

      pstmt.setString(1, userEmail)
      pstmt.setString(3, activity.dateProperty.value.toString)

      activity match
        case c: Cardio =>
          pstmt.setString(2, "Cardio")
          pstmt.setString(4, c.distanceKm.toString) // param1 = distance
          pstmt.setDouble(5, c.durationMin.toDouble) // param2 = duration
          pstmt.setInt(6, 0) // reps = 0
        case s: Strength =>
          pstmt.setString(2, "Strength")
          pstmt.setString(4, s.bodyPartProperty.value) // param1 = name
          pstmt.setDouble(5, s.weightKg) // param2 = weight
          pstmt.setInt(6, s.reps) // reps

      pstmt.executeUpdate()
    } finally {
      conn.close()
    }

  def loadWorkoutsForUser(userEmail: String): ListBuffer[Activity] =
    val userWorkouts = new ListBuffer[Activity]()
    val conn = Database.getConnection
    try {
      val pstmt = conn.prepareStatement("SELECT * FROM workouts WHERE user_email = ?")
      pstmt.setString(1, userEmail)
      val rs = pstmt.executeQuery()

      while (rs.next()) {
        val typeName = rs.getString("type")
        val date = LocalDate.parse(rs.getString("date"))
        val param1 = rs.getString("param1")
        val param2 = rs.getDouble("param2")
        val reps = rs.getInt("reps")

        if (typeName == "Cardio") {
          userWorkouts += new Cardio(date, param1.toDouble, param2.toInt)
        } else if (typeName == "Strength") {
          userWorkouts += new Strength(date, param1, param2, reps)
        }
      }
    } finally {
      conn.close()
    }
    userWorkouts

  // Delete uses the exact details to find the row (Simplified deletion)
  def deleteWorkout(userEmail: String, activity: Activity): Unit =
    val conn = Database.getConnection
    try {
      // Note: In a real app, we would use the hidden 'id' column to delete safely.
      // Here we match parameters to find the row.
      val query = "DELETE FROM workouts WHERE user_email=? AND type=? AND date=? AND param1=? AND param2=? AND reps=?"
      val pstmt = conn.prepareStatement(query)

      pstmt.setString(1, userEmail)
      pstmt.setString(3, activity.dateProperty.value.toString)

      activity match
        case c: Cardio =>
          pstmt.setString(2, "Cardio")
          pstmt.setString(4, c.distanceKm.toString)
          pstmt.setDouble(5, c.durationMin.toDouble)
          pstmt.setInt(6, 0)
        case s: Strength =>
          pstmt.setString(2, "Strength")
          pstmt.setString(4, s.bodyPartProperty.value)
          pstmt.setDouble(5, s.weightKg)
          pstmt.setInt(6, s.reps)

      pstmt.executeUpdate()
    } finally {
      conn.close()
    }

end WorkoutDatabase