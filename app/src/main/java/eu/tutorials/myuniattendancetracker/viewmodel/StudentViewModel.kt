package eu.tutorials.myuniattendancetracker.viewmodel

import eu.tutorials.myuniattendancetracker.data.model.Course
import eu.tutorials.myuniattendancetracker.data.repository.StudentRepository

class StudentViewModel {

    private val repo = StudentRepository()

    fun getCourses(callback: (List<Course>) -> Unit) {
        repo.getCourses(callback)
    }

    fun markAttendance(courseId: String, callback: (Boolean) -> Unit) {
        repo.markAttendance(courseId, callback)   // ✅ REAL CALL
    }
}