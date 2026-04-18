package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.databinding.FragmentRewardsBinding
import kotlinx.coroutines.launch

class RewardsFragment : Fragment() {

    private var _binding: FragmentRewardsBinding? = null
    private val binding get() = _binding!!
    private val userRepository = UserRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRewardsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, bundle: Bundle?) {
        super.onViewCreated(view, bundle)
        
        loadNovaCoins()

        // Update to use the new IDs from view_reward_item.xml
        binding.reward1.tvRewardName.text = "Cashback Offer"
        binding.reward1.tvRewardDesc.text = "Redeem 100 coins for ₹50"
        binding.reward1.btnRedeem.setOnClickListener { redeem(100, 50.0) }

        binding.reward2.tvRewardName.text = "Premium Voucher"
        binding.reward2.tvRewardDesc.text = "Redeem 500 coins for ₹300"
        binding.reward2.btnRedeem.setOnClickListener { redeem(500, 300.0) }

        binding.reward3.tvRewardName.text = "Gold Perk"
        binding.reward3.tvRewardDesc.text = "Redeem 1000 coins for ₹750"
        binding.reward3.btnRedeem.setOnClickListener { redeem(1000, 750.0) }
    }

    private fun loadNovaCoins() {
        lifecycleScope.launch {
            val user = userRepository.getCurrentUser()
            user?.let {
                binding.tvNovaCoins.text = "${it.novaCoins}"
            }
        }
    }

    private fun redeem(coins: Int, amount: Double) {
        lifecycleScope.launch {
            val result = userRepository.redeemNovaCoins(coins, amount)
            if (result.isSuccess) {
                Toast.makeText(context, "Redeemed $coins coins for ₹$amount", Toast.LENGTH_SHORT).show()
                loadNovaCoins()
            } else {
                Toast.makeText(context, "Insufficient Coins", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
