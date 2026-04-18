package com.example.myapplication

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.databinding.FragmentInvestBinding
import com.example.myapplication.databinding.ItemInvestmentBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class InvestFragment : Fragment() {

    private var _binding: FragmentInvestBinding? = null
    private val binding get() = _binding!!
    private val userRepository = UserRepository()
    
    data class Asset(val name: String, var price: Double, var change: Double)
    private val assets = mutableListOf(
        Asset("BTC", 54320.0, 0.0),
        Asset("GLD", 1850.0, 0.0),
        Asset("AAPL", 150.0, 0.0),
        Asset("TSLA", 700.0, 0.0)
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInvestBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.rvInvestments.layoutManager = LinearLayoutManager(context)
        val adapter = AssetAdapter(assets) { asset ->
            showBuyDialog(asset)
        }
        binding.rvInvestments.adapter = adapter

        // Simulate price updates
        viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                delay(3000)
                assets.forEach { asset ->
                    val movement = (Random.nextDouble() - 0.48) * (asset.price * 0.005)
                    asset.price += movement
                    asset.change = (movement / asset.price) * 100
                }
                adapter.notifyDataSetChanged()
            }
        }
    }

    private fun showBuyDialog(asset: Asset) {
        val context = requireContext()
        val builder = AlertDialog.Builder(context, R.style.CustomAlertDialog)
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_buy_asset, null)
        builder.setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val tvTitle = dialogView.findViewById<TextView>(R.id.tvBuyTitle)
        val tvPrice = dialogView.findViewById<TextView>(R.id.tvCurrentPrice)
        val etAmount = dialogView.findViewById<EditText>(R.id.etBuyAmount)
        val btnConfirm = dialogView.findViewById<View>(R.id.btnConfirmBuy)

        tvTitle.text = "Buy ${asset.name}"
        tvPrice.text = "Current Price: ₹${String.format("%.2f", asset.price)}"

        btnConfirm.setOnClickListener {
            val amount = etBuyAmountValue(etAmount)
            if (amount > 0) {
                lifecycleScope.launch {
                    val result = userRepository.buyAsset(asset.name, amount, asset.price)
                    if (result.isSuccess) {
                        dialog.dismiss()
                        showSuccessDialog(amount, asset.name)
                    } else {
                        Toast.makeText(context, result.exceptionOrNull()?.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        dialog.show()
    }

    private fun etBuyAmountValue(et: EditText): Double {
        return et.text.toString().toDoubleOrNull() ?: 0.0
    }

    private fun showSuccessDialog(amount: Double, assetName: String) {
        val builder = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_transfer_success, null)
        builder.setView(dialogView)
        
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        
        val tvTitle = dialogView.findViewById<TextView>(com.example.myapplication.R.id.tvSuccessMessage)
        tvTitle.text = "Successfully invested ₹$amount in $assetName"
        
        dialogView.findViewById<View>(R.id.btnDone).setOnClickListener {
            dialog.dismiss()
        }
        
        dialog.show()
    }

    private inner class AssetAdapter(val list: List<Asset>, private val onBuy: (Asset) -> Unit) : RecyclerView.Adapter<AssetAdapter.ViewHolder>() {
        inner class ViewHolder(val binding: ItemInvestmentBinding) : RecyclerView.ViewHolder(binding.root)
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemInvestmentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val asset = list[position]
            holder.binding.tvInvestName.text = asset.name
            holder.binding.tvIconText.text = asset.name.take(1)
            holder.binding.tvInvestPrice.text = "₹${String.format("%.2f", asset.price)}"
            holder.binding.tvInvestChange.text = "${if (asset.change >= 0) "+" else ""}${String.format("%.2f", asset.change)}%"
            holder.binding.tvInvestChange.setTextColor(if (asset.change >= 0) 0xFF4CAF50.toInt() else 0xFFF44336.toInt())
            
            holder.binding.btnBuy.setOnClickListener { onBuy(asset) }
        }
        override fun getItemCount() = list.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
