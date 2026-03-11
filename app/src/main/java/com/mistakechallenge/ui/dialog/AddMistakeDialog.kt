package com.mistakechallenge.ui.dialog

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mistakechallenge.databinding.DialogAddMistakeBinding

class AddMistakeDialog : DialogFragment() {

    private var _binding: DialogAddMistakeBinding? = null
    private val binding get() = _binding!!

    var onMistakeAdded: ((description: String) -> Unit)? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogAddMistakeBinding.inflate(layoutInflater)

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle("Зафиксировать ошибку")
            .setView(binding.root)
            .setPositiveButton("Добавить") { _, _ ->
                val description = binding.etMistakeDescription.text.toString().trim()
                if (description.isEmpty()) {
                    Toast.makeText(context, "Опишите ошибку", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                onMistakeAdded?.invoke(description)
            }
            .setNegativeButton("Отмена", null)
            .create()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
