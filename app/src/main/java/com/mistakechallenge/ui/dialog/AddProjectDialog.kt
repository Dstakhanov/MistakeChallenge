package com.mistakechallenge.ui.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mistakechallenge.databinding.DialogAddProjectBinding

class AddProjectDialog : DialogFragment() {

    private var _binding: DialogAddProjectBinding? = null
    private val binding get() = _binding!!

    var onProjectAdded: ((name: String, description: String, dailyGoal: Int) -> Unit)? = null
    var existingProject: Triple<String, String, Int>? = null  // name, description, goal

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogAddProjectBinding.inflate(layoutInflater)

        existingProject?.let { (name, desc, goal) ->
            binding.etProjectName.setText(name)
            binding.etProjectDescription.setText(desc)
            binding.etDailyGoal.setText(goal.toString())
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (existingProject != null) "Редактировать проект" else "Новый проект")
            .setView(binding.root)
            .setPositiveButton("Сохранить") { _, _ ->
                val name = binding.etProjectName.text.toString().trim()
                val description = binding.etProjectDescription.text.toString().trim()
                val goalStr = binding.etDailyGoal.text.toString().trim()

                if (name.isEmpty()) {
                    Toast.makeText(context, "Введите название проекта", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val goal = goalStr.toIntOrNull() ?: 1
                if (goal <= 0) {
                    Toast.makeText(context, "Цель должна быть больше 0", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                onProjectAdded?.invoke(name, description, goal)
            }
            .setNegativeButton("Отмена", null)
            .create()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
