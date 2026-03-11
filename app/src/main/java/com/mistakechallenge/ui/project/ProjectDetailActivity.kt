package com.mistakechallenge.ui.project

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mistakechallenge.R
import com.mistakechallenge.databinding.ActivityProjectDetailBinding
import com.mistakechallenge.ui.dialog.AddMistakeDialog
import com.mistakechallenge.ui.dialog.AddProjectDialog
import com.mistakechallenge.ui.views.FireworksView
import com.mistakechallenge.viewmodel.ProjectDetailViewModel

class ProjectDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PROJECT_ID = "extra_project_id"
    }

    private lateinit var binding: ActivityProjectDetailBinding
    private val viewModel: ProjectDetailViewModel by viewModels()
    private lateinit var mistakeAdapter: MistakeAdapter
    private var projectGoal = 1
    private var projectDialogShown = false

    private val projectCongrats = listOf(
        "Отлично! \uD83C\uDF89 Дневная норма ошибок выполнена!\nВы молодец! Так держать!",
        "Ура! \uD83C\uDFC6 Сегодня вы ошиблись ровно столько, сколько нужно!\nВы просто супер!",
        "Браво! \uD83D\uDC4F Все запланированные ошибки совершены!\nКоманда гордится тобой!",
        "Потрясающе! \uD83E\uDD29 Ошибочный план на день выполнен!\nВы настоящий профессионал!",
        "Великолепно! \uD83D\uDCAA День по проекту завершён успешно!\nВы молодец, продолжайте в том же духе!"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProjectDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val projectId = intent.getLongExtra(EXTRA_PROJECT_ID, -1L)
        if (projectId == -1L) {
            finish()
            return
        }

        viewModel.setProjectId(projectId)

        setupToolbar()
        setupRecyclerView()
        setupObservers()
        setupFab()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.toolbar.inflateMenu(R.menu.menu_project_detail)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit -> {
                    showEditProjectDialog()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupRecyclerView() {
        mistakeAdapter = MistakeAdapter { mistake ->
            MaterialAlertDialogBuilder(this)
                .setTitle("Удалить ошибку?")
                .setMessage("Ошибка будет удалена из проекта.")
                .setPositiveButton("Удалить") { _, _ ->
                    viewModel.deleteMistake(mistake)
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
        binding.rvMistakes.adapter = mistakeAdapter
        binding.rvMistakes.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(this)
    }

    private fun setupObservers() {
        viewModel.project.observe(this) { project ->
            project ?: return@observe
            projectGoal = project.dailyGoal
            supportActionBar?.title = project.name
            binding.tvProjectName.text = project.name
            binding.tvProjectDescription.text = project.description.ifEmpty { "Нет описания" }
            binding.tvDailyGoalLabel.text = "Цель на день: ${project.dailyGoal} ошибок"
            binding.progressBar.max = project.dailyGoal.coerceAtLeast(1)
        }

        viewModel.todayMistakeCount.observe(this) { count ->
            val current = count ?: 0
            val progress = current.coerceAtMost(projectGoal)
            binding.progressBar.progress = progress
            binding.tvProgressCount.text = "$current / $projectGoal"
            binding.tvProgressPercent.text = if (projectGoal > 0) {
                "${((current.toFloat() / projectGoal) * 100).toInt().coerceIn(0, 100)}%"
            } else "0%"
        }

        viewModel.allMistakes.observe(this) { mistakes ->
            mistakeAdapter.submitList(mistakes)
            binding.tvNoMistakes.visibility =
                if (mistakes.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.justReachedGoal.observe(this) { reached ->
            if (reached) {
                showProjectCongratulations()
                viewModel.resetGoalCelebrated()
            }
        }
    }

    private fun showProjectCongratulations() {
        if (projectDialogShown) return
        projectDialogShown = true

        playSuccessSound()

        val message = projectCongrats.random()

        val dialogView = layoutInflater.inflate(R.layout.dialog_project_congrats, null)
        val fireworksView = dialogView.findViewById<FireworksView>(R.id.fireworksViewProject)
        val titleView = dialogView.findViewById<android.widget.TextView>(R.id.tvProjectCongratTitle)
        val messageView = dialogView.findViewById<android.widget.TextView>(R.id.tvProjectCongratMessage)

        titleView?.text = "\uD83C\uDFC5 Цель достигнута!"
        messageView?.text = message

        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setPositiveButton("\uD83D\uDE0E Отлично!") { _, _ ->
                fireworksView?.stopFireworks()
                projectDialogShown = false
            }
            .setOnDismissListener {
                fireworksView?.stopFireworks()
                projectDialogShown = false
            }
            .create()

        dialog.show()

        dialogView.postDelayed({
            fireworksView?.startFireworks()
        }, 150)
    }

    private fun showEditProjectDialog() {
        val project = viewModel.project.value ?: return
        val dialog = AddProjectDialog()
        dialog.existingProject = Triple(project.name, project.description, project.dailyGoal)
        dialog.onProjectAdded = { name, desc, goal ->
            viewModel.updateProject(name, desc, goal)
        }
        dialog.show(supportFragmentManager, "EditProject")
    }

    private fun setupFab() {
        binding.fabAddMistake.setOnClickListener {
            val dialog = AddMistakeDialog()
            dialog.onMistakeAdded = { description ->
                viewModel.addMistake(description)
            }
            dialog.show(supportFragmentManager, "AddMistake")
        }
    }

    private fun playSuccessSound() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 800)
        } catch (e: Exception) {
            // Ignore sound errors
        }
    }
}
