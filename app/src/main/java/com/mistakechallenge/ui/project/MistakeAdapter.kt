package com.mistakechallenge.ui.project

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mistakechallenge.data.db.entity.Mistake
import com.mistakechallenge.databinding.ItemMistakeBinding
import java.text.SimpleDateFormat
import java.util.*

class MistakeAdapter(
    private val onDeleteClick: (Mistake) -> Unit
) : ListAdapter<Mistake, MistakeAdapter.MistakeViewHolder>(DiffCallback()) {

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MistakeViewHolder {
        val binding = ItemMistakeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MistakeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MistakeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MistakeViewHolder(
        private val binding: ItemMistakeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(mistake: Mistake) {
            binding.tvMistakeNumber.text = "#${itemCount - adapterPosition}"
            binding.tvMistakeDescription.text = mistake.description
            val date = Date(mistake.timestamp)
            binding.tvMistakeTime.text = dateTimeFormat.format(date)
            binding.btnDeleteMistake.setOnClickListener { onDeleteClick(mistake) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Mistake>() {
        override fun areItemsTheSame(old: Mistake, new: Mistake) = old.id == new.id
        override fun areContentsTheSame(old: Mistake, new: Mistake) = old == new
    }
}
