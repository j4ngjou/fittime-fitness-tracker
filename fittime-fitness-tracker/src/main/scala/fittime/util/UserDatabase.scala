package fittime.util

import fittime.model.User
import java.time.LocalDate
import scala.collection.mutable.ListBuffer

object UserDatabase:

  // Check login using SQL
  def validateLogin(email: String, pass: String): Boolean =
    val conn = Database.getConnection
    try {
      val query = "SELECT * FROM users WHERE email = ? AND pass = ?"
      val pstmt = conn.prepareStatement(query)
      pstmt.setString(1, email)
      pstmt.setString(2, pass)

      val rs = pstmt.executeQuery()
      rs.next() // Returns true if a row was found
    } finally {
      conn.close()
    }

  // Save new user using SQL
  def registerUser(user: User): Boolean =
    if (userExists(user.email)) return false

    val conn = Database.getConnection
    try {
      val query = "INSERT INTO users (email, pass, birthDate, heightCm, weightKg) VALUES (?, ?, ?, ?, ?)"
      val pstmt = conn.prepareStatement(query)
      pstmt.setString(1, user.email)
      pstmt.setString(2, user.pass)
      pstmt.setString(3, user.birthDate.toString)
      pstmt.setDouble(4, user.heightCm)
      pstmt.setDouble(5, user.weightKg)

      pstmt.executeUpdate()
      true
    } catch {
      case e: Exception =>
        e.printStackTrace()
        false
    } finally {
      conn.close()
    }

  def userExists(email: String): Boolean =
    val conn = Database.getConnection
    try {
      val pstmt = conn.prepareStatement("SELECT 1 FROM users WHERE email = ?")
      pstmt.setString(1, email)
      val rs = pstmt.executeQuery()
      rs.next()
    } finally {
      conn.close()
    }

  def isPasswordValid(pass: String): Boolean = pass.length >= 3

  // Helper to get full user object
  def getUser(email: String): Option[User] =
    val conn = Database.getConnection
    try {
      val pstmt = conn.prepareStatement("SELECT * FROM users WHERE email = ?")
      pstmt.setString(1, email)
      val rs = pstmt.executeQuery()

      if (rs.next()) {
        Some(User(
          rs.getString("email"),
          rs.getString("pass"),
          LocalDate.parse(rs.getString("birthDate")),
          rs.getDouble("heightCm"),
          rs.getDouble("weightKg")
        ))
      } else {
        None
      }
    } finally {
      conn.close()
    }

end UserDatabase