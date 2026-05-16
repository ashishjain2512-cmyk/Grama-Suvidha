package com.example.grama_suvidha

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.grama_suvidha.data.AppDatabase
import com.example.grama_suvidha.databinding.FragmentProfileBinding
import com.example.grama_suvidha.repository.ProjectRepository
import com.example.grama_suvidha.viewmodel.ProjectViewModel
import com.example.grama_suvidha.viewmodel.ProjectViewModelFactory
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProjectViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Setup ViewModel to get project data
        val dao = AppDatabase.getDatabase(requireContext()).projectDao()
        val repository = ProjectRepository(dao, requireContext())
        val factory = ProjectViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[ProjectViewModel::class.java]

        // 2. Observe the project list to calculate stats
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.projectList.collect { projects ->
                val total = projects.size
                val completed = projects.count { it.completionPercent == 100 }
                val pending = total - completed

                // Update the UI with real numbers
                binding.tvTotalCount.text = total.toString()
                binding.tvCompletedCount.text = completed.toString()
                binding.tvPendingCount.text = pending.toString()
            }
        }

        // 3. Logout Logic
        binding.btnLogout.setOnClickListener {
            val prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("isLoggedIn", false).apply()

            // Navigate to login and clear backstack
            findNavController().navigate(R.id.action_profileFragment_to_loginFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}