package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.example.myapplication.databinding.FragmentTransferBinding

import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class TransferFragment : Fragment() {

    private var _binding: FragmentTransferBinding? = null
    private val binding get() = _binding!!
    private val args: TransferFragmentArgs by navArgs()
    private val userRepository = UserRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTransferBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, bundle: Bundle?) {
        super.onViewCreated(view, bundle)
        
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        args.accountNumber?.let {
            binding.etAccountNumber.setText(it)
        }

        binding.btnTransfer.setOnClickListener {
            val account = binding.etAccountNumber.text.toString()
            val amount = binding.etAmount.text.toString().toDoubleOrNull() ?: 0.0

            if (account.length != 10) {
                Toast.makeText(context, "Invalid Account Number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = userRepository.getCurrentUser()
                if (user != null) {
                    showPinDialog(account, amount)
                }
            }
        }
    }

    private fun showPinDialog(account: String, amount: Double) {
        val context = requireContext()
        val builder = android.app.AlertDialog.Builder(context, R.style.CustomAlertDialog)
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_pin_entry, null)
        builder.setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val etPin = dialogView.findViewById<android.widget.EditText>(R.id.etPin)
        val btnAuth = dialogView.findViewById<View>(R.id.btnAuthorize)
        val btnCancel = dialogView.findViewById<View>(R.id.btnCancelPin)

        btnAuth.setOnClickListener {
            val pin = etPin.text.toString()
            lifecycleScope.launch {
                val user = userRepository.getCurrentUser()
                if (user?.pin == pin) {
                    val result = userRepository.transferFunds(account, amount, "Transfer")
                    if (result.isSuccess) {
                        dialog.dismiss()
                        showSuccessDialog(amount, account)
                        binding.etAmount.setText("")
                    } else {
                        Toast.makeText(context, result.exceptionOrNull()?.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Incorrect PIN", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun showSuccessDialog(amount: Double, account: String) {
        val builder = android.app.AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_transfer_success, null)
        builder.setView(dialogView)
        
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        val tvMessage = dialogView.findViewById<android.widget.TextView>(R.id.tvSuccessMessage)
        tvMessage.text = "₹$amount has been successfully transferred to account $account"
        
        dialogView.findViewById<android.widget.Button>(R.id.btnDone).setOnClickListener {
            dialog.dismiss()
            parentFragmentManager.popBackStack()
        }
        
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
