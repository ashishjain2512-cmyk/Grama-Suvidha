package com.example.grama_suvidha

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.grama_suvidha.data.AppDatabase
import com.example.grama_suvidha.databinding.FragmentDetailBinding
import com.example.grama_suvidha.repository.ProjectRepository
import com.example.grama_suvidha.viewmodel.ProjectViewModel
import com.example.grama_suvidha.viewmodel.ProjectViewModelFactory
import kotlinx.coroutines.launch

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProjectViewModel
    private var projectId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ENABLE BACK BUTTON IN TOOLBAR
        (activity as? AppCompatActivity)?.supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.project_details_title)
        }

        // Retrieve the ID passed from the Home screen
        projectId = arguments?.getString("projectId") ?: "P001"

        // Dynamic Image Loading based on the Project ID
        when (projectId) {
            "P001" -> {
                binding.imgBefore.setImageResource(R.drawable.road_before)
                binding.imgAfter.setImageResource(R.drawable.road_after)
            }
            "P002" -> {
                binding.imgBefore.setImageResource(R.drawable.school_before)
                binding.imgAfter.setImageResource(R.drawable.school_after)
            }
            else -> {
                binding.imgBefore.setImageResource(android.R.drawable.ic_menu_gallery)
                binding.imgAfter.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        }

        val dao = AppDatabase.getDatabase(requireContext()).projectDao()
        val repository = ProjectRepository(dao, requireContext())
        val factory = ProjectViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[ProjectViewModel::class.java]

        lifecycleScope.launch {
            viewModel.getProjectDetails(projectId).collect { project ->
                binding.apply {
                    tvProjectNameDetail.text = project.name
                    tvBudget.text = getString(R.string.budget_label, project.budget)
                    tvExpectedEnd.text = getString(R.string.ends_label, project.expectedEnd)
                    tvProgressText.text = getString(R.string.progress_complete, project.completionPercent)
                    progressBar.progress = project.completionPercent
                }
            }
        }

        binding.btnReportIssue.setOnClickListener {
            // Placeholder for reporting issue
            Toast.makeText(context, R.string.report_an_issue_title, Toast.LENGTH_SHORT).show()
        }

        binding.btnUpdateProgress.setOnClickListener {
             Toast.makeText(context, R.string.update_progress, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            findNavController().navigateUp()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
