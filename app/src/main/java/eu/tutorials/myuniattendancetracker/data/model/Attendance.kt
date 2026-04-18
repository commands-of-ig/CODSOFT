package eu.tutorials.myuniattendancetracker.data.model

data class Attendance(
    val studentId: String = "",
    val courseId: String = "",
    val date: String = "",
    val status: String = ""
)