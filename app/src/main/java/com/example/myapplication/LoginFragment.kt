package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.myapplication.databinding.FragmentLoginBinding
import android.widget.EditText
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val userRepository = UserRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toggleRole.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                if (checkedId == R.id.btnRoleAdmin) {
                    binding.etEmail.setText("admin@bank.com")
                    binding.tvWelcome.text = "Admin Portal"
                } else {
                    binding.etEmail.setText("john@example.com")
                    binding.tvWelcome.text = "Welcome Back"
                }
            }
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            val isAdminSelected = binding.toggleRole.checkedButtonId == R.id.btnRoleAdmin

            lifecycleScope.launch {
                val result = userRepository.login(email)
                if (result.isSuccess) {
                    val user = result.getOrNull()
                    
                    if (isAdminSelected && user?.role != "admin") {
                        Toast.makeText(context, "Unauthorized: This is not an admin account", Toast.LENGTH_LONG).show()
                        return@launch
                    }

                    if (user?.role == "admin") {
                        findNavController().navigate(R.id.action_loginFragment_to_adminDashboardFragment)
                    } else {
                        findNavController().navigate(R.id.action_loginFragment_to_dashboardFragment)
                    }
                } else {
                    val error = result.exceptionOrNull()?.message ?: "Login Failed"
                    Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                }
            }
        }

        binding.llCreateAccount.setOnClickListener {
            showCreateAccountDialog()
        }

        binding.tvForgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }
    }

    private fun showCreateAccountDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_create_account, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnSubmit = dialogView.findViewById<MaterialButton>(R.id.btnRegisterSubmit)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnRegisterCancel)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.etRegName)
        val etEmail = dialogView.findViewById<TextInputEditText>(R.id.etRegEmail)
        val etPin = dialogView.findViewById<TextInputEditText>(R.id.etRegPin)

        btnSubmit.setOnClickListener {
            val name = etName.text.toString()
            val email = etEmail.text.toString()
            val pin = etPin.text.toString()

            if (name.isEmpty() || email.isEmpty() || pin.length < 4) {
                Toast.makeText(context, "Please fill all details correctly", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val result = userRepository.register(name, email, pin)
                if (result.isSuccess) {
                    Toast.makeText(context, "Account Created Successfully! You can login now.", Toast.LENGTH_LONG).show()
                    binding.etEmail.setText(email)
                    dialog.dismiss()
                } else {
                    Toast.makeText(context, result.exceptionOrNull()?.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun showForgotPasswordDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_forgot_password, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnSubmit = dialogView.findViewById<MaterialButton>(R.id.btnResetSubmit)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnResetCancel)
        val etEmail = dialogView.findViewById<TextInputEditText>(R.id.etForgotEmail)

        btnSubmit.setOnClickListener {
            val email = etEmail.text.toString()
            if (email.isEmpty()) {
                Toast.makeText(context, "Please enter your email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val result = userRepository.resetPassword(email)
                if (result.isSuccess) {
                    Toast.makeText(context, "Reset instructions sent to $email", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } else {
                    Toast.makeText(context, "Email not found", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
