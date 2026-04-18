package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.ImageView
import android.widget.TextView
import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.example.myapplication.databinding.FragmentDashboardBinding
import com.example.myapplication.databinding.ItemPaymentRequestBinding
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val userRepository = UserRepository()
    private lateinit var requestAdapter: PaymentRequestAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, bundle: Bundle?) {
        super.onViewCreated(view, bundle)
        
        setupUI()
        setupRecyclerView()
        loadUserData()
        startEntranceAnimations()
    }

    private fun setupUI() {
        // Configure Quick Actions using the shared layout
        binding.cardScanPay.actionIcon.setImageResource(android.R.drawable.ic_menu_camera)
        binding.cardScanPay.actionText.text = "Scan & Pay"
        binding.cardScanPay.root.setOnClickListener {
            findNavController().navigate(R.id.qrScannerFragment)
        }
        
        // Add QR View on Long Click or similar? Let's add it to the account number area
        binding.tvAccountNumber.setOnClickListener {
            showMyQrDialog()
        }

        binding.cardSplitBill.actionIcon.setImageResource(android.R.drawable.ic_menu_share)
        binding.cardSplitBill.actionText.text = "Split Bill"
        binding.cardSplitBill.root.setOnClickListener {
            findNavController().navigate(R.id.splitBillFragment)
        }

        binding.cardGoals.actionIcon.setImageResource(android.R.drawable.btn_star)
        binding.cardGoals.actionText.text = "Savings"
        binding.cardGoals.root.setOnClickListener {
            findNavController().navigate(R.id.goalsFragment)
        }

        binding.cardBills.actionIcon.setImageResource(android.R.drawable.ic_menu_agenda)
        binding.cardBills.actionText.text = "Bills"
        binding.cardBills.root.setOnClickListener {
            findNavController().navigate(R.id.billsFragment)
        }

        binding.cardMyQr.actionIcon.setImageResource(android.R.drawable.ic_menu_gallery)
        binding.cardMyQr.actionText.text = "My QR"
        binding.cardMyQr.root.setOnClickListener {
            showMyQrDialog()
        }

        binding.cardRewards.actionIcon.setImageResource(android.R.drawable.btn_star_big_on)
        binding.cardRewards.actionText.text = "Rewards"
        binding.cardRewards.root.setOnClickListener {
            findNavController().navigate(R.id.rewardsFragment)
        }

        binding.btnLogout.setOnClickListener {
            userRepository.logout()
            findNavController().navigate(R.id.loginFragment)
        }
    }

    private fun startEntranceAnimations() {
        val context = context ?: return
        val slideUp = AnimationUtils.loadAnimation(context, android.R.anim.fade_in).apply {
            duration = 800
        }
        
        binding.tvBalance.startAnimation(slideUp)
        binding.tvAccountNumber.startAnimation(slideUp)
    }

    private fun setupRecyclerView() {
        requestAdapter = PaymentRequestAdapter(
            onAccept = { request -> handleRequestResponse(request, true) },
            onDecline = { request -> handleRequestResponse(request, false) }
        )
        binding.rvPaymentRequests.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = requestAdapter
        }
    }

    private fun handleRequestResponse(request: SplitRequest, accept: Boolean) {
        lifecycleScope.launch {
            val result = userRepository.respondToSplitRequest(request, accept)
            if (result.isSuccess) {
                Toast.makeText(context, if (accept) "Payment Successful" else "Request Declined", Toast.LENGTH_SHORT).show()
                loadUserData() // Refresh UI
            } else {
                Toast.makeText(context, "Error: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun loadUserData() {
        lifecycleScope.launch {
            val user = userRepository.getCurrentUser()
            user?.let {
                binding.tvBalance.text = "₹${String.format("%.2f", it.balance)}"
                binding.tvAccountNumber.text = "Acc: **** **** ${it.accountNumber.takeLast(4)}"
                
                // Show Transactions with the premium UI
                binding.tvRequestsTitle.text = "Recent Transactions"
                binding.tvRequestsTitle.visibility = View.VISIBLE
                binding.rvPaymentRequests.adapter = TransactionAdapter(it.transactions)
            }
        }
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
            holder.tvAmount.setTextColor(Color.parseColor(if (isDebit) "#D32F2F" else "#388E3C"))
            
            holder.ivIcon.setImageResource(
                if (isDebit) android.graphics.drawable.Icon.createWithResource(holder.itemView.context, android.R.drawable.ic_menu_send).resId
                else android.graphics.drawable.Icon.createWithResource(holder.itemView.context, android.R.drawable.ic_input_add).resId
            )
            holder.ivIcon.setColorFilter(Color.parseColor(if (isDebit) "#1A237E" else "#388E3C"))
        }
        override fun getItemCount() = txns.size
    }

    private inner class TxnViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTxnTitle)
        val tvDate: TextView = view.findViewById(R.id.tvTxnDate)
        val tvAmount: TextView = view.findViewById(R.id.tvTxnAmount)
        val ivIcon: ImageView = view.findViewById(R.id.ivTxnType)
    }

    inner class PaymentRequestAdapter(
        private val onAccept: (SplitRequest) -> Unit,
        private val onDecline: (SplitRequest) -> Unit
    ) : RecyclerView.Adapter<PaymentRequestAdapter.ViewHolder>() {

        private var items: List<SplitRequest> = emptyList()

        fun submitList(newList: List<SplitRequest>) {
            items = newList
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemPaymentRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.bind(item)
        }

        override fun getItemCount() = items.size

        inner class ViewHolder(private val itemBinding: ItemPaymentRequestBinding) : RecyclerView.ViewHolder(itemBinding.root) {
            fun bind(item: SplitRequest) {
                itemBinding.tvRequestTitle.text = "Request from ${item.fromName}"
                itemBinding.tvRequestNote.text = item.note
                itemBinding.tvRequestAmount.text = "₹${String.format("%.2f", item.amount)}"
                
                itemBinding.btnAccept.setOnClickListener { onAccept(item) }
                itemBinding.btnDecline.setOnClickListener { onDecline(item) }
            }
        }
    }

    private fun showMyQrDialog() {
        lifecycleScope.launch {
            val user = userRepository.getCurrentUser() ?: return@launch
            val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_user_qr, null)
            val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .create()

            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            
            val qrImageView = dialogView.findViewById<ImageView>(R.id.ivRealQrCode)
            val userData = "upi://pay?pa=${user.accountNumber}@bank&pn=${user.name}&am=0&cu=INR"
            val qrBitmap = generateQRCode(userData)
            qrImageView.setImageBitmap(qrBitmap)

            dialogView.findViewById<TextView>(R.id.tvQrUserName).text = user.name
            dialogView.findViewById<TextView>(R.id.tvQrAccount).text = "Acc: ${user.accountNumber.chunked(4).joinToString(" ")}"
            dialogView.findViewById<View>(R.id.btnQrClose).setOnClickListener { dialog.dismiss() }
            
            dialog.show()
        }
    }

    private fun generateQRCode(data: String): Bitmap {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, 512, 512)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
            }
        }
        return bitmap
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
