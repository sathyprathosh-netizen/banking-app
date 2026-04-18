package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.myapplication.databinding.FragmentChangePinBinding
import kotlinx.coroutines.launch

class ChangePinFragment : Fragment() {
    private var _binding: FragmentChangePinBinding? = null
    private val binding get() = _binding!!
    private val repository = UserRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChangePinBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnUpdatePin.setOnClickListener {
            val oldPin = binding.etOldPin.text.toString()
            val newPin = binding.etNewPin.text.toString()
            val confirmPin = binding.etConfirmPin.text.toString()

            if (newPin != confirmPin) {
                Toast.makeText(requireContext(), "New PINs do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPin.length != 4) {
                Toast.makeText(requireContext(), "PIN must be 4 digits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val result = repository.updatePin(oldPin, newPin)
                if (result.isSuccess) {
                    Toast.makeText(requireContext(), "PIN updated successfully", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                } else {
                    Toast.makeText(requireContext(), result.exceptionOrNull()?.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
