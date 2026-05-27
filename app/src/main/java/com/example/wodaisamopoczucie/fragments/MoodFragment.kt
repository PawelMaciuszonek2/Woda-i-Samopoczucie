package com.example.wodaisamopoczucie.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wodaisamopoczucie.adapters.MoodAdapter
import com.example.wodaisamopoczucie.databinding.FragmentMoodBinding
import com.example.wodaisamopoczucie.models.MoodEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class MoodFragment : Fragment() {

    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!

    private val prefs by lazy {
        requireContext().getSharedPreferences("mood_prefs", Context.MODE_PRIVATE)
    }

    private val gson = Gson()
    private lateinit var adapter: MoodAdapter
    private val moodList = mutableListOf<MoodEntry>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MoodAdapter(moodList)
        binding.rvMoods.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMoods.adapter = adapter

        loadMoods()

        binding.btnSaveMood.setOnClickListener {
            saveMood()
        }

        // Ustaw domyślne emoji dla nastroju
        setupMoodButtons()
    }

    private fun setupMoodButtons() {
        var selectedMood = "😊"
        binding.tvSelectedMood.text = selectedMood

        val moodButtons = listOf(
            binding.btn1 to "😢",
            binding.btn2 to "😕",
            binding.btn3 to "😐",
            binding.btn4 to "😊",
            binding.btn5 to "😄"
        )

        moodButtons.forEach { (btn, emoji) ->
            btn.text = emoji
            btn.setOnClickListener {
                selectedMood = emoji
                binding.tvSelectedMood.text = emoji
            }
        }

        binding.btnSaveMood.setOnClickListener {
            val note = binding.etNote.text.toString()
            val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            val entry = MoodEntry(
                date = dateFormat.format(Date()),
                mood = selectedMood,
                note = note
            )
            moodList.add(0, entry)
            adapter.notifyItemInserted(0)
            binding.rvMoods.scrollToPosition(0)
            saveMoods()
            binding.etNote.text?.clear()
        }
    }

    private fun saveMood() {
        saveMoods()
    }

    private fun loadMoods() {
        val json = prefs.getString("moods", "[]")
        val type = object : TypeToken<List<MoodEntry>>() {}.type
        val loaded: List<MoodEntry> = gson.fromJson(json, type) ?: emptyList()
        moodList.clear()
        moodList.addAll(loaded)
        adapter.notifyDataSetChanged()
    }

    private fun saveMoods() {
        val json = gson.toJson(moodList)
        prefs.edit().putString("moods", json).apply()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
