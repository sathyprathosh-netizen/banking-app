package com.example.myapplication

import android.animation.AnimatorInflater
import android.animation.AnimatorSet
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.databinding.FragmentCardsBinding
import kotlinx.coroutines.launch

class CardsFragment : Fragment() {

    private var _binding: FragmentCardsBinding? = null
    private val binding get() = _binding!!
    private val repository = UserRepository()
    private var isFront = true

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCardsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set camera distance for 3D effect
        val scale = resources.displayMetrics.density
        binding.cardFront.cameraDistance = 8000 * scale
        binding.cardBack.cameraDistance = 8000 * scale

        binding.btnFlip.setOnClickListener {
            flipCard()
        }

        loadCardData()
    }

    private fun loadCardData() {
        lifecycleScope.launch {
            val user = repository.getCurrentUser()
            user?.cards?.firstOrNull()?.let { card ->
                binding.tvCardNumber.text = card.number
                binding.tvCardType.text = card.type.uppercase()
                binding.tvExpiry.text = card.expiry
                binding.tvCvv.text = card.cvv
                binding.tvCardHolder.text = user.name.uppercase()
            }
        }
    }

    private fun flipCard() {
        val outAnim = if (isFront) binding.cardFront else binding.cardBack
        val inAnim = if (isFront) binding.cardBack else binding.cardFront

        outAnim.animate()
            .rotationY(if (isFront) 90f else -90f)
            .setDuration(300)
            .withEndAction {
                outAnim.alpha = 0f
                inAnim.alpha = 1f
                inAnim.rotationY = if (isFront) -90f else 90f
                inAnim.animate()
                    .rotationY(0f)
                    .setDuration(300)
                    .start()
            }.start()

        isFront = !isFront
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
