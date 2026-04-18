package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.FragmentBillsBinding
import com.example.myapplication.databinding.ItemBillBinding
import kotlinx.coroutines.launch

class BillsFragment : Fragment() {
    private var _binding: FragmentBillsBinding? = null
    private val binding get() = _binding!!
    private val repository = UserRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBillsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Fix Navigation
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.rvBills.layoutManager = LinearLayoutManager(requireContext())
        loadBills()
    }

    private fun loadBills() {
        lifecycleScope.launch {
            val user = repository.getCurrentUser()
            user?.let {
                if (it.bills.isEmpty()) {
                    binding.emptyState.visibility = View.VISIBLE
                    binding.rvBills.visibility = View.GONE
                } else {
                    binding.emptyState.visibility = View.GONE
                    binding.rvBills.visibility = View.VISIBLE
                    binding.rvBills.adapter = BillsAdapter(it.bills) { billId ->
                        payBill(billId)
                    }
                }
            }
        }
    }

    private fun payBill(billId: String) {
        lifecycleScope.launch {
            val user = repository.getCurrentUser() ?: return@launch
            val bill = user.bills.find { it.id == billId } ?: return@launch
            
            showBillDetailsDialog(bill)
        }
    }

    private fun showBillDetailsDialog(bill: Bill) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_pay_bill, null)
        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<android.widget.TextView>(R.id.tvBillName).text = bill.name
        dialogView.findViewById<android.widget.TextView>(R.id.tvBillAmount).text = "₹${String.format("%.2f", bill.amount)}"
        dialogView.findViewById<android.widget.TextView>(R.id.tvBillDue).text = "Due ${bill.dueDate}"

        val btnPay = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnPayNow)
        val btnCancel = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnPayCancel)
        val etDetails = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etBillDetails)

        btnPay.setOnClickListener {
            if (etDetails.text.toString().isEmpty()) {
                Toast.makeText(context, "Please enter consumer details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            dialog.dismiss()
            showPinAuthDialog(bill)
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun showPinAuthDialog(bill: Bill) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_pin_auth, null)
        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<android.widget.TextView>(R.id.tvAuthAmount).text = "Amount: ₹${String.format("%.2f", bill.amount)}"
        val etPin = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etAuthPin)
        val btnConfirm = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAuthConfirm)
        val btnCancel = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAuthCancel)

        btnConfirm.setOnClickListener {
            val pin = etPin.text.toString()
            lifecycleScope.launch {
                val user = repository.getCurrentUser()
                if (user?.pin == pin) {
                    val result = repository.payBill(bill.id)
                    if (result.isSuccess) {
                        Toast.makeText(requireContext(), "Payment Successful!", Toast.LENGTH_LONG).show()
                        dialog.dismiss()
                        loadBills()
                    } else {
                        Toast.makeText(requireContext(), result.exceptionOrNull()?.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(requireContext(), "Incorrect PIN", Toast.LENGTH_SHORT).show()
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

    inner class BillsAdapter(private val bills: List<Bill>, private val onPay: (String) -> Unit) :
        androidx.recyclerview.widget.RecyclerView.Adapter<BillsAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemBillBinding) : androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemBillBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val bill = bills[position]
            holder.binding.apply {
                tvBillName.text = bill.name
                tvBillAmount.text = "₹${bill.amount.toInt()}"
                tvBillDueDate.text = "Due: ${bill.dueDate}"
                tvBillStatus.text = bill.status.uppercase()
                
                if (bill.status == "paid") {
                    btnPayBill.isEnabled = false
                    btnPayBill.text = "PAID"
                    tvBillStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                } else {
                    btnPayBill.isEnabled = true
                    btnPayBill.text = "PAY NOW"
                    tvBillStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"))
                    btnPayBill.setOnClickListener { onPay(bill.id) }
                }
            }
        }

        override fun getItemCount() = bills.size
    }
}
