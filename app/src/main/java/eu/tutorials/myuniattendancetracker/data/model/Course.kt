package eu.tutorials.myuniattendancetracker.data.model

data class Course(
    val courseId: String = "",
    val courseName: String = "",
    val instructorId: String = "",
    val students: List<String> = emptyList()
)