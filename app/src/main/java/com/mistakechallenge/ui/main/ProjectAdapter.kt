package com.mistakechallenge.ui.main

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mistakechallenge.R
import com.mistakechallenge.databinding.ItemProjectBinding
import com.mistakechallenge.viewmodel.ProjectWithProgress

class ProjectAdapter(
    private val onItemClick: (ProjectWithProgress) -> Unit,
    private val onDeleteClick: (ProjectWithProgress) -> Unit,
    private val onEditClick: (ProjectWithProgress) -> Unit
) : ListAdapter<ProjectWithProgress, ProjectAdapter.ProjectViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val binding = ItemProjectBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProjectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProjectViewHolder(
        private val binding: ItemProjectBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ProjectWithProgress) {
            val project = item.project
            binding.tvProjectName.text = project.name
            binding.tvProjectDescription.text = project.description.ifEmpty { "Нет описания" }
            binding.tvDailyGoal.text = "Цель: ${project.dailyGoal} ошибок/день"
            binding.tvProgress.text = "${item.todayMistakes} / ${project.dailyGoal}"

            val progress = if (project.dailyGoal > 0) {
                ((item.todayMistakes.toFloat() / project.dailyGoal) * 100).toInt().coerceIn(0, 100)
            } else 0
            binding.progressBar.progress = progress

            if (item.isCompleted) {
                binding.tvCompletedBadge.visibility = android.view.View.VISIBLE
                binding.cardRoot.setCardBackgroundColor(
                    Color.parseColor("#E8F5E9")
                )
                binding.progressBar.setIndicatorColor(
                    Color.parseColor("#4CAF50")
                )
            } else {
                binding.tvCompletedBadge.visibility = android.view.View.GONE
                binding.cardRoot.setCardBackgroundColor(Color.WHITE)
                binding.progressBar.setIndicatorColor(
                    Color.parseColor("#6200EE")
                )
            }

            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnDelete.setOnClickListener { onDeleteClick(item) }
            binding.btnEdit.setOnClickListener { onEditClick(item) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ProjectWithProgress>() {
        override fun areItemsTheSame(old: ProjectWithProgress, new: ProjectWithProgress) =
            old.project.id == new.project.id

        override fun areContentsTheSame(old: ProjectWithProgress, new: ProjectWithProgress) =
            old == new
    }
}
