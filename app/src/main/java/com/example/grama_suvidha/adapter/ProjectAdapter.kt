package com.example.grama_suvidha.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.grama_suvidha.data.ProjectEntity
import com.example.grama_suvidha.databinding.ItemProjectBinding

class ProjectAdapter(
    private var projectList: List<ProjectEntity>,
    private val onProjectClick: (String) -> Unit
) : RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder>() {

    inner class ProjectViewHolder(val binding: ItemProjectBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(project: ProjectEntity) {
            // Bind text data to the UI
            binding.tvProjectName.text = project.name
            binding.tvDescription.text = project.description
            binding.tvStatusBadge.text = project.status

            // Set the badge color dynamically based on the status text
            when (project.status) {
                "Completed" -> binding.tvStatusBadge.setBackgroundColor(Color.parseColor("#4CAF50")) // Green
                "In Progress" -> binding.tvStatusBadge.setBackgroundColor(Color.parseColor("#FF9800")) // Orange
                "Delayed" -> binding.tvStatusBadge.setBackgroundColor(Color.parseColor("#F44336")) // Red
                else -> binding.tvStatusBadge.setBackgroundColor(Color.GRAY)
            }

            // Handle clicking on a project card
            binding.root.setOnClickListener {
                onProjectClick(project.id)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val binding = ItemProjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProjectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        holder.bind(projectList[position])
    }

    override fun getItemCount(): Int = projectList.size

    // Method to refresh the list when data changes
    fun updateData(newList: List<ProjectEntity>) {
        projectList = newList
        notifyDataSetChanged()
    }
}