package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.databinding.FragmentAdminDashboardBinding
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class AdminDashboardFragment : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!
    private val userRepository = UserRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvAdminUsers.layoutManager = LinearLayoutManager(context)
        loadUsers()

        binding.btnLogoutAdmin.setOnClickListener {
            findNavController().navigate(R.id.loginFragment)
        }
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            val users = userRepository.getAllUsers()
            binding.tvTotalUsersCount.text = users.size.toString()
            binding.rvAdminUsers.adapter = AdminUserAdapter(users)
        }
    }

    private fun showTransactionHistoryDialog(user: User) {
        val context = requireContext()
        val builder = android.app.AlertDialog.Builder(context, R.style.CustomAlertDialog)
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_user_transactions, null)
        builder.setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<TextView>(R.id.tvDetailUserName).text = user.name
        dialogView.findViewById<TextView>(R.id.tvDetailUserAcc).text = "Acc: ${user.accountNumber}"
        
        val rv = dialogView.findViewById<RecyclerView>(R.id.rvUserTransactions)
        rv.layoutManager = LinearLayoutManager(context)
        rv.adapter = TransactionAdapter(user.transactions)

        dialogView.findViewById<View>(R.id.btnCloseDetail).setOnClickListener { dialog.dismiss() }
        
        dialog.show()
    }

    private inner class TransactionAdapter(val txns: List<Transaction>) :
        RecyclerView.Adapter<TxnViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = TxnViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_transaction_premium, parent, false)
        )
        override fun onBindViewHolder(holder: TxnViewHolder, position: Int) {
            val t = txns[position]
            holder.tvTitle.text = t.title
            holder.tvDate.text = t.date
            val sign = if (t.type == "Debit") "-" else "+"
            holder.tvAmount.text = "$sign ₹${String.format("%.2f", t.amount)}"
            
            val isDebit = t.type == "Debit"
            holder.tvAmount.setTextColor(android.graphics.Color.parseColor(
                if (isDebit) "#D32F2F" else "#388E3C"
            ))
            
            holder.ivIcon.setImageResource(
                if (isDebit) android.graphics.drawable.Icon.createWithResource(holder.itemView.context, android.R.drawable.ic_menu_send).resId
                else android.graphics.drawable.Icon.createWithResource(holder.itemView.context, android.R.drawable.ic_input_add).resId
            )
            
            val iconTint = if (isDebit) "#1A237E" else "#388E3C"
            holder.ivIcon.setColorFilter(android.graphics.Color.parseColor(iconTint))
        }
        override fun getItemCount() = txns.size
    }

    private inner class TxnViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTxnTitle)
        val tvDate: TextView = view.findViewById(R.id.tvTxnDate)
        val tvAmount: TextView = view.findViewById(R.id.tvTxnAmount)
        val ivIcon: android.widget.ImageView = view.findViewById(R.id.ivTxnType)
    }

    private inner class AdminUserAdapter(val users: List<User>) :
        RecyclerView.Adapter<AdminUserViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminUserViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_admin_user, parent, false)
            return AdminUserViewHolder(view)
        }

        override fun onBindViewHolder(holder: AdminUserViewHolder, position: Int) {
            val user = users[position]
            holder.tvName.text = user.name
            holder.tvAcc.text = "Acc: ${user.accountNumber}"
            holder.tvBalance.text = "₹${String.format("%.2f", user.balance)}"
            holder.tvStatus.text = user.status.uppercase()
            
            holder.itemView.setOnClickListener {
                showTransactionHistoryDialog(user)
            }

            if (user.status == "active") {
                holder.tvStatus.setBackgroundResource(R.drawable.header_indigo_gradient)
                holder.btnSuspend.text = "SUSPEND"
                holder.btnSuspend.setTextColor(android.graphics.Color.parseColor("#D32F2F"))
                holder.btnSuspend.setStrokeColorResource(android.R.color.holo_red_dark)
            } else {
                holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#BDBDBD"))
                holder.btnSuspend.text = "ACTIVATE"
                holder.btnSuspend.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                holder.btnSuspend.setStrokeColorResource(android.R.color.holo_green_dark)
            }

            holder.btnSuspend.setOnClickListener {
                lifecycleScope.launch {
                    val result = userRepository.toggleUserStatus(user.id)
                    if (result.isSuccess) {
                        loadUsers()
                    }
                }
            }
        }

        override fun getItemCount() = users.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class AdminUserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val tvName: TextView = view.findViewById(R.id.tvAdminUserName)
    val tvAcc: TextView = view.findViewById(R.id.tvAdminUserAcc)
    val tvBalance: TextView = view.findViewById(R.id.tvAdminUserBalance)
    val tvStatus: TextView = view.findViewById(R.id.tvAdminUserStatus)
    val btnSuspend: MaterialButton = view.findViewById(R.id.btnSuspendUser)
}
