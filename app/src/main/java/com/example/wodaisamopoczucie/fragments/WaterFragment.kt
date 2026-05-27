package com.example.wodaisamopoczucie.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wodaisamopoczucie.databinding.FragmentWaterBinding
import java.text.SimpleDateFormat
import java.util.*

class WaterFragment : Fragment() {

    private var _binding: FragmentWaterBinding? = null
    private val binding get() = _binding!!

    private val prefs by lazy {
        requireContext().getSharedPreferences("water_prefs", Context.MODE_PRIVATE)
    }

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val today get() = dateFormat.format(Date())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWaterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateUI()

        binding.btnAdd250.setOnClickListener { addWater(250) }
        binding.btnAdd500.setOnClickListener { addWater(500) }
        binding.btnAddCustom.setOnClickListener {
            val amount = binding.etCustomAmount.text.toString().toIntOrNull()
            if (amount != null && amount > 0) {
                addWater(amount)
                binding.etCustomAmount.text?.clear()
            } else {
                Toast.makeText(requireContext(), "Podaj poprawną ilość!", Toast.LENGTH_SHORT).show()
            }
        }
        binding.btnReset.setOnClickListener { resetWater() }
    }

    private fun addWater(ml: Int) {
        val current = getTodayWater()
        val newAmount = current + ml
        saveTodayWater(newAmount)
        updateUI()
        Toast.makeText(requireContext(), "Dodano $ml ml!", Toast.LENGTH_SHORT).show()
    }

    private fun resetWater() {
        saveTodayWater(0)
        updateUI()
        Toast.makeText(requireContext(), "Zresetowano licznik", Toast.LENGTH_SHORT).show()
    }

    private fun getTodayWater(): Int {
        return prefs.getInt("water_$today", 0)
    }

    private fun saveTodayWater(amount: Int) {
        prefs.edit().putInt("water_$today", amount).apply()
    }

    private fun updateUI() {
        val current = getTodayWater()
        val goal = 2000 // 2 litry dziennie
        binding.tvCurrentWater.text = "$current ml"
        binding.tvGoal.text = "Cel: $goal ml"
        val progress = ((current.toFloat() / goal) * 100).toInt().coerceAtMost(100)
        binding.progressBar.progress = progress
        binding.tvProgress.text = "$progress%"

        // Pokaż komunikat motywacyjny
        binding.tvMotivation.text = when {
            current == 0 -> "Zacznij pić wodę! 💧"
            current < 500 -> "Dobry początek! Pij więcej! 💪"
            current < 1000 -> "Połowa drogi! Tak trzymaj! 🌊"
            current < 2000 -> "Już blisko celu! Świetna robota! ⭐"
            else -> "Cel osiągnięty! Brawo! 🎉"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
