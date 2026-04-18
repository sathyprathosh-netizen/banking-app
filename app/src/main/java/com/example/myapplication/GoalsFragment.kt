package com.example.myapplication

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.databinding.FragmentGoalsBinding
import com.example.myapplication.databinding.ItemGoalBinding
import kotlinx.coroutines.launch

class GoalsFragment : Fragment() {
    private var _binding: FragmentGoalsBinding? = null
    private val binding get() = _binding!!
    private val repository = UserRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGoalsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnAddGoal.setOnClickListener {
            showCreateGoalDialog()
        }

        binding.rvGoals.layoutManager = LinearLayoutManager(requireContext())
        loadGoals()
    }

    private fun showCreateGoalDialog() {
        val context = requireContext()
        val builder = AlertDialog.Builder(context, R.style.CustomAlertDialog)
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_create_goal, null)
        builder.setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val inputName = dialogView.findViewById<EditText>(R.id.etGoalName)
        val inputTarget = dialogView.findViewById<EditText>(R.id.etTargetAmount)
        val btnCreate = dialogView.findViewById<View>(R.id.btnConfirmCreateGoal)
        val btnCancel = dialogView.findViewById<View>(R.id.btnCancelGoal)

        btnCreate.setOnClickListener {
            val name = inputName.text.toString()
            val target = inputTarget.text.toString().toDoubleOrNull() ?: 0.0
            if (name.isNotEmpty() && target > 0) {
                lifecycleScope.launch {
                    repository.createGoal(name, target)
                    loadGoals()
                    dialog.dismiss()
                    Toast.makeText(context, "Goal created!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        
        dialog.show()
    }

    private fun loadGoals() {
        lifecycleScope.launch {
            val user = repository.getCurrentUser()
            user?.let {
                binding.rvGoals.adapter = GoalsAdapter(it.goals) { goalId, amount ->
                    transferToGoal(goalId, amount)
                }
            }
        }
    }

    private fun transferToGoal(goalId: String, amount: Double) {
        lifecycleScope.launch {
            val result = repository.transferToGoal(goalId, amount)
            if (result.isSuccess) {
                Toast.makeText(requireContext(), "Funds added!", Toast.LENGTH_SHORT).show()
                loadGoals()
            } else {
                Toast.makeText(requireContext(), result.exceptionOrNull()?.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class GoalsAdapter(private val goals: List<Goal>, private val onAdd: (String, Double) -> Unit) :
        RecyclerView.Adapter<GoalsAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemGoalBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemGoalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val goal = goals[position]
            holder.binding.apply {
                tvGoalName.text = goal.name
                tvGoalProgress.text = "₹${goal.current.toInt()} / ₹${goal.target.toInt()}"
                pbGoal.max = goal.target.toInt()
                pbGoal.progress = goal.current.toInt()
                
                btnTransferToGoal.setOnClickListener {
                    val amount = etTransferAmount.text.toString().toDoubleOrNull()
                    if (amount != null && amount > 0) {
                        onAdd(goal.id, amount)
                        etTransferAmount.text.clear()
                    }
                }
            }
        }

        override fun getItemCount() = goals.size
    }
}
