package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.databinding.FragmentSplitBillBinding
import kotlinx.coroutines.launch

class SplitBillFragment : Fragment() {

    private var _binding: FragmentSplitBillBinding? = null
    private val binding get() = _binding!!
    private val userRepository = UserRepository()
    private val friendAccNumbers = mutableListOf<String>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSplitBillBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Fix Navigation
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.rvFriends.layoutManager = LinearLayoutManager(context)
        val adapter = FriendAdapter(friendAccNumbers)
        binding.rvFriends.adapter = adapter

        // Using a FAB for adding friends now
        binding.btnAddFriend.setOnClickListener {
            showAddFriendDialog(adapter)
        }

        binding.btnSplitNow.setOnClickListener {
            val totalAmount = binding.etTotalAmount.text.toString().toDoubleOrNull() ?: 0.0
            val note = binding.etNote.text.toString()

            if (totalAmount <= 0) {
                Toast.makeText(context, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val result = userRepository.splitBill(friendAccNumbers, totalAmount, note)
                if (result.isSuccess) {
                    Toast.makeText(context, "Payment requests sent!", Toast.LENGTH_LONG).show()
                    parentFragmentManager.popBackStack()
                } else {
                    Toast.makeText(context, "Error: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showAddFriendDialog(adapter: FriendAdapter) {
        val context = requireContext()
        val builder = android.app.AlertDialog.Builder(context, R.style.CustomAlertDialog)
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_person, null)
        builder.setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val etAccNum = dialogView.findViewById<android.widget.EditText>(R.id.etAddPersonAcc)
        val btnAdd = dialogView.findViewById<View>(R.id.btnConfirmAddPerson)
        val btnCancel = dialogView.findViewById<View>(R.id.btnCancelAddPerson)

        btnAdd.setOnClickListener {
            val accNum = etAccNum.text.toString()
            if (accNum.isNotEmpty()) {
                friendAccNumbers.add(accNum)
                adapter.notifyItemInserted(friendAccNumbers.size - 1)
                dialog.dismiss()
                Toast.makeText(context, "Person added to split", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        
        dialog.show()
    }

    private inner class FriendAdapter(val friends: List<String>) : 
        RecyclerView.Adapter<FriendViewHolder>() {
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FriendViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_1, parent, false)
            return FriendViewHolder(view)
        }

        override fun onBindViewHolder(holder: FriendViewHolder, position: Int) {
            holder.tvAccNum.text = friends[position]
            holder.tvAccNum.setTextColor(android.graphics.Color.parseColor("#333333"))
        }

        override fun getItemCount() = friends.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class FriendViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val tvAccNum: TextView = view.findViewById(android.R.id.text1)
}
