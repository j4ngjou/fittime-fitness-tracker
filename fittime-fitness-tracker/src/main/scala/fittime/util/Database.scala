package fittime.util

import java.sql.{Connection, DriverManager}

object Database {

  // This creates a file named 'fittime.db' in your project folder
  val url = "jdbc:sqlite:fittime.db"

  def getConnection: Connection = {
    DriverManager.getConnection(url)
  }

  def setup(): Unit = {
    val conn = getConnection
    try {
      val statement = conn.createStatement()

      // 1. Create Users Table
      // We use 'email' as the Primary Key (Unique ID)
      val createUsers =
        """
          CREATE TABLE IF NOT EXISTS users (
              email TEXT PRIMARY KEY,
              pass TEXT NOT NULL,
              birthDate TEXT,
              heightCm REAL,
              weightKg REAL
          );
          """.stripMargin

      // 2. Create Workouts Table
      // We use a Foreign Key (user_email) to link to the users table
      val createWorkouts =
        """
          CREATE TABLE IF NOT EXISTS workouts (
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              user_email TEXT,
              type TEXT,
              date TEXT,
              param1 TEXT,
              param2 REAL,
              reps INTEGER,
              FOREIGN KEY(user_email) REFERENCES users(email)
          );
          """.stripMargin

      statement.execute(createUsers)
      statement.execute(createWorkouts)
      println("Database tables initialized.")

    } catch {
      case e: Exception =>
        println("Database setup error: " + e.getMessage)
        e.printStackTrace()
    } finally {
      conn.close()
    }
  }
}