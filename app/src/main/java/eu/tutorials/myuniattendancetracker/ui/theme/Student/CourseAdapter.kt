package eu.tutorials.myuniattendancetracker.ui.theme.Student



import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import eu.tutorials.myuniattendancetracker.R
import eu.tutorials.myuniattendancetracker.data.model.Course

class CourseAdapter(
    private val list: List<Course>,
    private val onMark: (String) -> Unit,
    private val onView: (String) -> Unit
) : RecyclerView.Adapter<CourseAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.courseName)
        val mark: Button = view.findViewById(R.id.markBtn)
        val view: Button = view.findViewById(R.id.viewBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val course = list[position]

        holder.name.text = course.courseName
        holder.mark.setOnClickListener { onMark(course.courseId) }
        holder.view.setOnClickListener { onView(course.courseId) }
    }
}