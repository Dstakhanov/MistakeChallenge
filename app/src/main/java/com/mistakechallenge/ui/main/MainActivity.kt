package com.mistakechallenge.ui.main

import android.content.Intent
import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mistakechallenge.R
import com.mistakechallenge.databinding.ActivityMainBinding
import com.mistakechallenge.ui.dialog.AddProjectDialog
import com.mistakechallenge.ui.project.ProjectDetailActivity
import com.mistakechallenge.ui.views.FireworksView
import com.mistakechallenge.viewmodel.MainViewModel
import com.mistakechallenge.viewmodel.OverallProgress

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: ProjectAdapter
    private var overallCelebrated = false

    private val funnyMessages = listOf(
        "Поздравляем! Вы супер ошибкомен! \uD83C\uDFC6\nСегодня вы совершили идеальное количество ошибок. Так держать!",
        "Вы это сделали! \uD83C\uDF89\nВы — настоящий мастер ошибок уровня MAX! Ошибочная миссия выполнена!",
        "Браво, виртуоз! \uD83C\uDFBA\nСегодня ваши ошибки были настолько профессиональны, что им рукоплескали коллеги!",
        "Невероятно! \uD83D\uDE31\nВы собрали полную коллекцию ошибок на сегодня! Редкое достижение!",
        "Легенда! \uD83E\uDD11\nВаша способность систематически ошибаться не знает границ! Вы — вдохновение для нас всех!",
        "ПОБЕДА! \uD83D\uDCAA\nВы доказали: ошибаться тоже нужно уметь. И вы умеете лучше всех!",
        "Поздравляем, Ошибкомен! \uD83E\uDDB8\nВаш плащ из красных карточек развевается на ветру успеха!"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupObservers()
        setupFab()

        binding.tvToday.text = "Сегодня: ${viewModel.today}"
    }

    private fun setupRecyclerView() {
        adapter = ProjectAdapter(
            onItemClick = { projectWithProgress ->
                val intent = Intent(this, ProjectDetailActivity::class.java)
                intent.putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, projectWithProgress.project.id)
                startActivity(intent)
            },
            onDeleteClick = { projectWithProgress ->
                MaterialAlertDialogBuilder(this)
                    .setTitle("Удалить проект?")
                    .setMessage("Проект \"${projectWithProgress.project.name}\" и все его ошибки будут удалены.")
                    .setPositiveButton("Удалить") { _, _ ->
                        viewModel.deleteProject(projectWithProgress.project)
                    }
                    .setNegativeButton("Отмена", null)
                    .show()
            },
            onEditClick = { projectWithProgress ->
                val dialog = AddProjectDialog()
                dialog.existingProject = Triple(
                    projectWithProgress.project.name,
                    projectWithProgress.project.description,
                    projectWithProgress.project.dailyGoal
                )
                dialog.onProjectAdded = { name, desc, goal ->
                    viewModel.updateProject(
                        projectWithProgress.project.copy(
                            name = name,
                            description = desc,
                            dailyGoal = goal
                        )
                    )
                }
                dialog.show(supportFragmentManager, "EditProject")
            }
        )
        binding.rvProjects.adapter = adapter
        binding.rvProjects.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(this)
    }

    private fun setupObservers() {
        viewModel.projectsWithProgress.observe(this) { list ->
            adapter.submitList(list)
            binding.tvEmptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.rvProjects.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
        }

        viewModel.overallProgress.observe(this) { progress ->
            updateOverallProgressBar(progress)

            if (progress.isComplete && !overallCelebrated) {
                overallCelebrated = true
                showOverallCongratulations()
            } else if (!progress.isComplete) {
                overallCelebrated = false
            }
        }
    }

    private fun updateOverallProgressBar(progress: OverallProgress) {
        binding.overallProgressBar.max = 100
        binding.overallProgressBar.progress = progress.percentage

        if (progress.total == 0) {
            binding.tvOverallProgress.text = "Нет активных проектов"
        } else {
            binding.tvOverallProgress.text =
                "Общий прогресс: ${progress.current} / ${progress.total} ошибок (${progress.percentage}%)"
        }
    }

    private fun showOverallCongratulations() {
        playSuccessSound(isMega = true)

        val message = funnyMessages.random()

        val dialogView = layoutInflater.inflate(R.layout.dialog_congratulations, null)
        val fireworksView = dialogView.findViewById<FireworksView>(R.id.fireworksView)

        val titleView = dialogView.findViewById<android.widget.TextView>(R.id.tvCongratTitle)
        val messageView = dialogView.findViewById<android.widget.TextView>(R.id.tvCongratMessage)
        titleView?.text = "\uD83C\uDFC6 ПОЗДРАВЛЯЕМ! \uD83C\uDFC6"
        messageView?.text = message

        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setPositiveButton("Ура! \uD83C\uDF89") { _, _ ->
                fireworksView.stopFireworks()
            }
            .setOnDismissListener {
                fireworksView.stopFireworks()
            }
            .create()

        dialog.show()

        // Start fireworks after dialog is shown
        dialogView.postDelayed({
            fireworksView.startFireworks()
        }, 100)
    }

    private fun setupFab() {
        binding.fabAddProject.setOnClickListener {
            val dialog = AddProjectDialog()
            dialog.onProjectAdded = { name, desc, goal ->
                viewModel.insertProject(name, desc, goal)
            }
            dialog.show(supportFragmentManager, "AddProject")
        }
    }

    private fun playSuccessSound(isMega: Boolean = false) {
        try {
            val toneType = if (isMega) ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
                          else ToneGenerator.TONE_PROP_BEEP2
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
            toneGen.startTone(toneType, 1000)
        } catch (e: Exception) {
            // Ignore sound errors
        }
    }

    override fun onResume() {
        super.onResume()
        overallCelebrated = false
    }
}
