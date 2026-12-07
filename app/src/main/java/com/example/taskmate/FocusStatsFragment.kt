package com.example.taskmate

import android.annotation.SuppressLint
import android.graphics.Typeface
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.example.taskmate.data.Task
import com.example.taskmate.data.TaskDatabase
import java.util.Locale
import java.util.concurrent.Executors

class FocusStatsFragment : Fragment() {

    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var database: TaskDatabase

    // Timer components
    private lateinit var tvTimerDisplay: TextView
    private lateinit var tvTimerStatus: TextView
    private lateinit var btnStartTimer: Button
    private lateinit var btnResetTimer: Button
    private lateinit var btnPreset25: TextView
    private lateinit var btnPreset5: TextView
    private lateinit var btnPreset15: TextView

    private var timer: CountDownTimer? = null
    private var isTimerRunning = false
    private var timerTimeLeftInMillis: Long = 25 * 60 * 1000L // Default 25 min
    private var timerInitialTimeInMillis: Long = 25 * 60 * 1000L

    // Stats components
    private lateinit var tvCompletionPercent: TextView
    private lateinit var pbTaskProgress: ProgressBar
    private lateinit var tvMotivationalQuote: TextView
    private lateinit var tvFinishedCount: TextView
    private lateinit var tvStreakCount: TextView
    private lateinit var courseContainer: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_focus_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        database = TaskDatabase.getDatabase(ctx)

        // Timer views
        tvTimerDisplay = view.findViewById(R.id.tvTimerDisplay)
        tvTimerStatus = view.findViewById(R.id.tvTimerStatus)
        btnStartTimer = view.findViewById(R.id.btnStartTimer)
        btnResetTimer = view.findViewById(R.id.btnResetTimer)
        btnPreset25 = view.findViewById(R.id.btnPreset25)
        btnPreset5 = view.findViewById(R.id.btnPreset5)
        btnPreset15 = view.findViewById(R.id.btnPreset15)

        // Stats views
        tvCompletionPercent = view.findViewById(R.id.tvCompletionPercent)
        pbTaskProgress = view.findViewById(R.id.pbTaskProgress)
        tvMotivationalQuote = view.findViewById(R.id.tvMotivationalQuote)
        tvFinishedCount = view.findViewById(R.id.tvFinishedCount)
        tvStreakCount = view.findViewById(R.id.tvStreakCount)
        courseContainer = view.findViewById(R.id.courseContainer)

        setupTimer()
        loadStats()
    }

    override fun onResume() {
        super.onResume()
        loadStats()
    }

    private fun setupTimer() {
        updateTimerText()

        btnStartTimer.setOnClickListener {
            if (isTimerRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }

        btnResetTimer.setOnClickListener {
            resetTimer()
        }

        val presets = listOf(
            btnPreset25 to (25 * 60 * 1000L),
            btnPreset5 to (5 * 60 * 1000L),
            btnPreset15 to (15 * 60 * 1000L)
        )

        presets.forEach { (btn, duration) ->
            btn.setOnClickListener {
                presets.forEach { (b, _) ->
                    b.setBackgroundResource(R.drawable.bg_chip_inactive)
                    b.setTextColor(ContextCompat.getColor(requireContext(), R.color.pink_rose_dark))
                }
                btn.setBackgroundResource(R.drawable.bg_chip_active)
                btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))

                pauseTimer()
                timerInitialTimeInMillis = duration
                timerTimeLeftInMillis = duration
                updateTimerText()
            }
        }
    }

    private fun startTimer() {
        timer = object : CountDownTimer(timerTimeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timerTimeLeftInMillis = millisUntilFinished
                updateTimerText()
            }

            override fun onFinish() {
                isTimerRunning = false
                btnStartTimer.text = "Mulai"
                btnStartTimer.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_play, 0, 0, 0)
                tvTimerStatus.text = "Sesi fokus telah selesai. Pekerjaan Anda terselesaikan dengan baik."
            }
        }.start()

        isTimerRunning = true
        btnStartTimer.text = "Henti Sement."
        btnStartTimer.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_pause, 0, 0, 0)
        tvTimerStatus.text = "Mode Fokus Aktif. Selamat bekerja tanpa gangguan."
    }

    private fun pauseTimer() {
        timer?.cancel()
        isTimerRunning = false
        btnStartTimer.text = "Lanjutkan"
        btnStartTimer.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_play, 0, 0, 0)
        tvTimerStatus.text = "Waktu fokus dihentikan sementara."
    }

    private fun resetTimer() {
        timer?.cancel()
        isTimerRunning = false
        timerTimeLeftInMillis = timerInitialTimeInMillis
        updateTimerText()
        btnStartTimer.text = "Mulai"
        btnStartTimer.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_play, 0, 0, 0)
        tvTimerStatus.text = "Siap untuk memulai fokus? Tekan tombol Mulai."
    }

    private fun updateTimerText() {
        val minutes = (timerTimeLeftInMillis / 1000) / 60
        val seconds = (timerTimeLeftInMillis / 1000) % 60
        tvTimerDisplay.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    fun loadStats() {
        val ctx = requireContext()
        val sharedPrefs = ctx.getSharedPreferences("TaskMatePrefs", android.content.Context.MODE_PRIVATE)
        val userEmail = sharedPrefs.getString("userEmail", "naila@taskmate.app") ?: "naila@taskmate.app"

        executor.execute {
            val tasks = database.taskDao().getByUser(userEmail)
            if (isAdded) {
                requireActivity().runOnUiThread {
                    renderStats(tasks)
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun renderStats(tasks: List<Task>) {
        val total = tasks.size
        val doneCount = tasks.count { it.isDone }
        val percent = if (total > 0) (doneCount * 100) / total else 0

        tvFinishedCount.text = doneCount.toString()
        tvCompletionPercent.text = "Kemajuan Penyelesaian: $percent%"
        pbTaskProgress.progress = percent

        tvMotivationalQuote.text = when {
            total == 0 -> "Belum ada tugas. Tambahkan tugas pada halaman Daftar Tugas Anda."
            percent == 100 -> "Seluruh tugas telah terselesaikan. Pekerjaan Anda sangat memuaskan."
            percent >= 50 -> "Kemajuan yang sangat baik. Pertahankan fokus Anda hingga selesai."
            percent > 0 -> "Fokus terjaga secara konsisten. Teruskan penyelesaian tugas Anda."
            else -> "Silakan mulai tugas pertama Anda dengan memanfaatkan Mode Fokus."
        }

        // Render course breakdown
        courseContainer.removeAllViews()
        val ctx = requireContext()
        val poppinsFont = ResourcesCompat.getFont(ctx, R.font.poppins)

        if (tasks.isEmpty()) {
            val emptyTv = TextView(ctx).apply {
                text = "Belum ada data mata kuliah yang tersimpan."
                textColor(R.color.muted)
                textSize = 13f
                typeface = poppinsFont
                setPadding(dp(12), dp(12), dp(12), dp(12))
            }
            courseContainer.addView(emptyTv)
            return
        }

        val courseGroup = tasks.groupBy { it.course }
        courseGroup.forEach { (courseName, courseTasks) ->
            val cTotal = courseTasks.size
            val cDone = courseTasks.count { it.isDone }
            val cPercent = (cDone * 100) / cTotal

            val courseCard = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_rounded)
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
            courseCard.layoutParams = params

            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            val titleView = TextView(ctx).apply {
                text = courseName
                textSize = 14f
                typeface = poppinsFont
                setTypeface(typeface, Typeface.BOLD)
                textColor(R.color.ink)
                setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_course, 0, 0, 0)
                compoundDrawablePadding = dp(6)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val countView = TextView(ctx).apply {
                text = "$cDone/$cTotal Selesai ($cPercent%)"
                textSize = 12f
                typeface = poppinsFont
                setTypeface(typeface, Typeface.BOLD)
                textColor(R.color.pink_rose_dark)
            }

            row.addView(titleView)
            row.addView(countView)

            val coursePb = ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 100
                progress = cPercent
                progressTintList = ContextCompat.getColorStateList(ctx, R.color.pink_rose_dark)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(8)
                ).apply { topMargin = dp(8) }
            }

            courseCard.addView(row)
            courseCard.addView(coursePb)
            courseContainer.addView(courseCard)
        }
    }

    private fun TextView.textColor(colorRes: Int) {
        setTextColor(ContextCompat.getColor(requireContext(), colorRes))
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        timer?.cancel()
        executor.shutdown()
    }
}
