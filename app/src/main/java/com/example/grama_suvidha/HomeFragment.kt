package com.example.grama_suvidha

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.grama_suvidha.adapter.ProjectAdapter
import com.example.grama_suvidha.data.AppDatabase
import com.example.grama_suvidha.data.ProjectEntity
import com.example.grama_suvidha.databinding.FragmentHomeBinding
import com.example.grama_suvidha.repository.ProjectRepository
import com.example.grama_suvidha.viewmodel.ProjectViewModel
import com.example.grama_suvidha.viewmodel.ProjectViewModelFactory
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProjectViewModel
    private lateinit var adapter: ProjectAdapter

    private var fullProjectList: List<ProjectEntity> = emptyList()
    private var currentSearchQuery: String = ""
    private var currentFilterStatus: String = "All"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dao = AppDatabase.getDatabase(requireContext()).projectDao()
        val repository = ProjectRepository(dao, requireContext())
        val factory = ProjectViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[ProjectViewModel::class.java]

        adapter = ProjectAdapter(emptyList()) { projectId ->
            val bundle = Bundle().apply { putString("projectId", projectId) }
            Navigation.findNavController(requireView())
                .navigate(R.id.action_homeFragment_to_detailFragment, bundle)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        lifecycleScope.launch {
            viewModel.projectList.collect { projects ->
                fullProjectList = projects
                applyFilters() // Apply any existing search/filter on first load
            }
        }

        // 1. Search Logic
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                currentSearchQuery = s.toString().lowercase()
                applyFilters()
            }
        })

        // 2. Status Filter Logic (Chips)
        binding.chipGroupStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            currentFilterStatus = when (checkedIds.firstOrNull()) {
                R.id.chipCompleted -> "Completed"
                R.id.chipInProgress -> "InProgress"
                else -> "All"
            }
            applyFilters()
        }
    }

    // Helper function to combine Search and Chip filtering
    private fun applyFilters() {
        val filteredList = fullProjectList.filter { project ->
            val matchesSearch = project.name.lowercase().contains(currentSearchQuery)
            val matchesStatus = when (currentFilterStatus) {
                "Completed" -> project.completionPercent == 100
                "InProgress" -> project.completionPercent < 100
                else -> true
            }
            matchesSearch && matchesStatus
        }
        updateUI(filteredList)
    }

    private fun updateUI(projects: List<ProjectEntity>) {
        if (projects.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
            adapter.updateData(projects)
            // Trigger animation when data changes
            binding.recyclerView.scheduleLayoutAnimation()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}