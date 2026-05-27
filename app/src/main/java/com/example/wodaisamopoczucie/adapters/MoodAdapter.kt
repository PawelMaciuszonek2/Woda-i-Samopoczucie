package com.example.wodaisamopoczucie.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wodaisamopoczucie.R
import com.example.wodaisamopoczucie.models.MoodEntry

class MoodAdapter(private val moods: List<MoodEntry>) :
    RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDate: TextView = itemView.findViewById(R.id.tv_mood_date)
        val tvMood: TextView = itemView.findViewById(R.id.tv_mood_emoji)
        val tvNote: TextView = itemView.findViewById(R.id.tv_mood_note)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val entry = moods[position]
        holder.tvDate.text = entry.date
        holder.tvMood.text = entry.mood
        holder.tvNote.text = if (entry.note.isNotEmpty()) entry.note else "Brak notatki"
    }

    override fun getItemCount() = moods.size
}
