package com.example.taskmate

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.example.taskmate.data.Task
import com.example.taskmate.data.TaskDatabase
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.Executors

class TaskFragment : Fragment() {

    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var database: TaskDatabase
    private lateinit var taskContainer: LinearLayout
    private lateinit var tvTotal: TextView
    private lateinit var tvPending: TextView
    private lateinit var tvCompleted: TextView
    private lateinit var tvEmpty: View
    private lateinit var etSearch: EditText

    private lateinit var filterAll: TextView
    private lateinit var filterUrgent: TextView
    private lateinit var filterNormal: TextView
    private lateinit var filterChill: TextView
    private lateinit var filterDone: TextView

    private lateinit var moodGaspol: TextView
    private lateinit var moodLockIn: TextView
    private lateinit var moodSantai: TextView

    private var currentFilter = "ALL" // ALL, URGENT, NORMAL, CHILL, DONE
    private var searchQuery = ""
    private var allTasks = listOf<Task>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_task, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        database = TaskDatabase.getDatabase(ctx)

        taskContainer = view.findViewById(R.id.taskContainer)
        tvTotal = view.findViewById(R.id.tvTotal)
        tvPending = view.findViewById(R.id.tvPending)
        tvCompleted = view.findViewById(R.id.tvCompleted)
        tvEmpty = view.findViewById(R.id.tvEmpty)
        etSearch = view.findViewById(R.id.etSearch)

        filterAll = view.findViewById(R.id.filterAll)
        filterUrgent = view.findViewById(R.id.filterUrgent)
        filterNormal = view.findViewById(R.id.filterNormal)
        filterChill = view.findViewById(R.id.filterChill)
        filterDone = view.findViewById(R.id.filterDone)

        moodGaspol = view.findViewById(R.id.moodGaspol)
        moodLockIn = view.findViewById(R.id.moodLockIn)
        moodSantai = view.findViewById(R.id.moodSantai)

        setupFilters()
        setupMoods()

        view.findViewById<Button>(R.id.btnAddTask).setOnClickListener {
            showTaskDialog()
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString().trim()
                applyFiltersAndRender()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadTasks()
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    fun loadTasks() {
        val ctx = requireContext()
        val sharedPrefs = ctx.getSharedPreferences("TaskMatePrefs", android.content.Context.MODE_PRIVATE)
        val userEmail = sharedPrefs.getString("userEmail", "naila@taskmate.app") ?: "naila@taskmate.app"

        executor.execute {
            var tasks = database.taskDao().getByUser(userEmail)
            if (tasks.isEmpty() && userEmail.equals("naila@taskmate.app", ignoreCase = true)) {
                database.taskDao().insert(Task(
                    title = "Laporan Akhir Pemrograman Mobile",
                    course = "Pemrograman Mobile",
                    description = "Mengimplementasikan UI Pink Rose dengan font Poppins dan Room Database.",
                    deadline = "05-12-2026",
                    priority = "Tinggi",
                    isDone = false,
                    userEmail = userEmail
                ))
                database.taskDao().insert(Task(
                    title = "Kuis Algoritma & Data Struktur",
                    course = "Algoritma",
                    description = "Mempelajari materi Graph, Tree, & Binary Search.",
                    deadline = "08-12-2026",
                    priority = "Sedang",
                    isDone = false,
                    userEmail = userEmail
                ))
                database.taskDao().insert(Task(
                    title = "Evaluasi UI/UX Design System",
                    course = "UI/UX Design",
                    description = "Membuat wireframe dan komponen design system.",
                    deadline = "12-12-2026",
                    priority = "Santai",
                    isDone = true,
                    userEmail = userEmail
                ))
                tasks = database.taskDao().getByUser(userEmail)
            }
            if (isAdded) {
                requireActivity().runOnUiThread {
                    allTasks = tasks
                    applyFiltersAndRender()
                }
            }
        }
    }

    private fun setupMoods() {
        val moods = listOf(moodGaspol, moodLockIn, moodSantai)
        moods.forEach { m ->
            m.setOnClickListener {
                moods.forEach { other ->
                    other.setBackgroundResource(R.drawable.bg_chip_inactive)
                    other.setTextColor(ContextCompat.getColor(requireContext(), R.color.pink_rose_dark))
                }
                m.setBackgroundResource(R.drawable.bg_chip_active)
                m.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            }
        }
    }

    private fun setupFilters() {
        val filters = listOf(
            filterAll to "ALL",
            filterUrgent to "URGENT",
            filterNormal to "NORMAL",
            filterChill to "CHILL",
            filterDone to "DONE"
        )

        filters.forEach { (view, filterKey) ->
            view.setOnClickListener {
                currentFilter = filterKey
                filters.forEach { (v, _) ->
                    v.setBackgroundResource(R.drawable.bg_chip_inactive)
                    v.setTextColor(ContextCompat.getColor(requireContext(), R.color.muted))
                }
                view.setBackgroundResource(R.drawable.bg_chip_active)
                view.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                applyFiltersAndRender()
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun applyFiltersAndRender() {
        val total = allTasks.size
        val pending = allTasks.count { !it.isDone }
        val completed = allTasks.count { it.isDone }

        tvTotal.text = total.toString()
        tvPending.text = pending.toString()
        tvCompleted.text = completed.toString()

        val filtered = allTasks.filter { task ->
            val matchesSearch = searchQuery.isEmpty() ||
                    task.title.contains(searchQuery, ignoreCase = true) ||
                    task.course.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (currentFilter) {
                "URGENT" -> (task.priority.equals("Tinggi", ignoreCase = true) || task.priority.equals("Urgent", ignoreCase = true)) && !task.isDone
                "NORMAL" -> (task.priority.equals("Sedang", ignoreCase = true) || task.priority.equals("Normal", ignoreCase = true)) && !task.isDone
                "CHILL" -> (task.priority.equals("Santai", ignoreCase = true) || task.priority.equals("Chill", ignoreCase = true)) && !task.isDone
                "DONE" -> task.isDone
                else -> true
            }

            matchesSearch && matchesFilter
        }

        renderTasks(filtered)
    }

    @SuppressLint("SetTextI18n")
    private fun renderTasks(tasks: List<Task>) {
        taskContainer.removeAllViews()
        tvEmpty.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE

        val poppinsFont = ResourcesCompat.getFont(requireContext(), R.font.poppins)

        tasks.forEach { task ->
            val ctx = requireContext()
            val card = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(16), dp(16), dp(16))
                background = ContextCompat.getDrawable(ctx, R.drawable.bg_card_rounded)
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
            card.layoutParams = params

            // Top Header inside card: Priority Badge & Course Tag
            val topHeader = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val (pText, pBg, pColor, pIconRes) = when (task.priority.lowercase()) {
                "tinggi", "urgent" -> Quadruple("Tinggi", R.drawable.bg_priority_urgent, R.color.pink_rose_dark, R.drawable.ic_priority_urgent)
                "santai", "chill" -> Quadruple("Santai", R.drawable.bg_priority_chill, R.color.pink_rose_accent, R.drawable.ic_priority_chill)
                else -> Quadruple("Sedang", R.drawable.bg_priority_normal, R.color.pink_rose_medium, R.drawable.ic_priority_normal)
            }

            val priorityPill = TextView(ctx).apply {
                text = pText
                textSize = 11f
                typeface = poppinsFont
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(ctx, pColor))
                setPadding(dp(10), dp(4), dp(10), dp(4))
                background = ContextCompat.getDrawable(ctx, pBg)
                setCompoundDrawablesWithIntrinsicBounds(pIconRes, 0, 0, 0)
                compoundDrawablePadding = dp(4)
            }

            val coursePill = TextView(ctx).apply {
                text = task.course
                textSize = 11f
                typeface = poppinsFont
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(ctx, R.color.pink_rose_dark))
                setPadding(dp(10), dp(4), dp(10), dp(4))
                setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_course, 0, 0, 0)
                compoundDrawablePadding = dp(4)
                val paramsPill = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginStart = dp(8) }
                layoutParams = paramsPill
            }

            topHeader.addView(priorityPill)
            topHeader.addView(coursePill)

            // Title
            val title = TextView(ctx).apply {
                text = task.title
                textSize = 15f
                typeface = poppinsFont
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(ctx, if (task.isDone) R.color.muted else R.color.ink))
                setPadding(0, dp(10), 0, 0)
                if (task.isDone) {
                    paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                }
            }

            // Description if available
            val descView = if (task.description.isNotBlank()) {
                TextView(ctx).apply {
                    text = task.description
                    textSize = 12f
                    typeface = poppinsFont
                    setTextColor(ContextCompat.getColor(ctx, R.color.muted))
                    setPadding(0, dp(4), 0, 0)
                }
            } else null

            // Deadline tag
            val deadline = TextView(ctx).apply {
                text = "Tenggat Waktu: ${task.deadline}"
                textSize = 12f
                typeface = poppinsFont
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(ctx, R.color.pink_rose_dark))
                setPadding(0, dp(8), 0, dp(8))
                setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_calendar, 0, 0, 0)
                compoundDrawablePadding = dp(6)
            }

            // Action Row
            val actions = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
            }

            val statusButton = Button(ctx).apply {
                text = if (task.isDone) "Batalkan" else "Selesai"
                textSize = 11f
                typeface = poppinsFont
                setTypeface(typeface, Typeface.BOLD)
                isAllCaps = false
                minimumHeight = dp(36)
                minHeight = dp(36)
                setPadding(dp(14), 0, dp(14), 0)
                setTextColor(ContextCompat.getColor(ctx, R.color.white))
                background = ContextCompat.getDrawable(ctx, if (task.isDone) R.drawable.bg_chip_inactive else R.drawable.bg_btn_gradient)
                if (task.isDone) setTextColor(ContextCompat.getColor(ctx, R.color.ink))
            }

            statusButton.setOnClickListener {
                executor.execute {
                    database.taskDao().update(task.copy(isDone = !task.isDone))
                    loadTasks()
                }
            }

            val editButton = Button(ctx).apply {
                text = "Ubah"
                textSize = 11f
                typeface = poppinsFont
                setTypeface(typeface, Typeface.BOLD)
                isAllCaps = false
                minimumHeight = dp(36)
                minHeight = dp(36)
                setPadding(dp(12), 0, dp(12), 0)
                setTextColor(ContextCompat.getColor(ctx, R.color.pink_rose_dark))
                background = ContextCompat.getDrawable(ctx, R.drawable.bg_chip_inactive)
                val p = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginStart = dp(8) }
                layoutParams = p
            }
            editButton.setOnClickListener { showTaskDialog(task) }

            val deleteButton = Button(ctx).apply {
                text = "Hapus"
                textSize = 11f
                typeface = poppinsFont
                setTypeface(typeface, Typeface.BOLD)
                isAllCaps = false
                minimumHeight = dp(36)
                minHeight = dp(36)
                setPadding(dp(12), 0, dp(12), 0)
                setTextColor(ContextCompat.getColor(ctx, R.color.pink_rose_dark))
                background = ContextCompat.getDrawable(ctx, R.drawable.bg_priority_urgent)
                val p = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginStart = dp(8) }
                layoutParams = p
            }
            deleteButton.setOnClickListener { confirmDelete(task) }

            actions.addView(statusButton)
            actions.addView(editButton)
            actions.addView(deleteButton)

            card.addView(topHeader)
            card.addView(title)
            descView?.let { card.addView(it) }
            card.addView(deadline)
            card.addView(actions)

            taskContainer.addView(card)
        }
    }

    private fun showTaskDialog(existing: Task? = null) {
        val ctx = requireContext()
        val dialogView = LayoutInflater.from(ctx).inflate(R.layout.dialog_task, null)

        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val tvSubtitle = dialogView.findViewById<TextView>(R.id.tvDialogSubtitle)
        val etTitle = dialogView.findViewById<EditText>(R.id.etTaskTitle)
        val etCourse = dialogView.findViewById<EditText>(R.id.etTaskCourse)
        val etDescription = dialogView.findViewById<EditText>(R.id.etTaskDescription)
        val etDeadline = dialogView.findViewById<EditText>(R.id.etTaskDeadline)

        val btnPriorityHigh = dialogView.findViewById<TextView>(R.id.btnPriorityHigh)
        val btnPriorityMedium = dialogView.findViewById<TextView>(R.id.btnPriorityMedium)
        val btnPriorityLow = dialogView.findViewById<TextView>(R.id.btnPriorityLow)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancelTask)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveTask)

        var selectedPriority = existing?.priority ?: "Tinggi"

        fun updatePriorityChips() {
            val chips = listOf(
                btnPriorityHigh to "Tinggi",
                btnPriorityMedium to "Sedang",
                btnPriorityLow to "Santai"
            )
            chips.forEach { (view, key) ->
                if (key.equals(selectedPriority, ignoreCase = true) ||
                    (key == "Tinggi" && selectedPriority.equals("Urgent", ignoreCase = true)) ||
                    (key == "Sedang" && selectedPriority.equals("Normal", ignoreCase = true)) ||
                    (key == "Santai" && selectedPriority.equals("Chill", ignoreCase = true))
                ) {
                    view.setBackgroundResource(R.drawable.bg_chip_active)
                    view.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                } else {
                    view.setBackgroundResource(R.drawable.bg_chip_inactive)
                    view.setTextColor(ContextCompat.getColor(ctx, R.color.pink_rose_dark))
                }
            }
        }

        btnPriorityHigh.setOnClickListener { selectedPriority = "Tinggi"; updatePriorityChips() }
        btnPriorityMedium.setOnClickListener { selectedPriority = "Sedang"; updatePriorityChips() }
        btnPriorityLow.setOnClickListener { selectedPriority = "Santai"; updatePriorityChips() }

        if (existing != null) {
            tvTitle.text = "Ubah Tugas"
            tvSubtitle.text = "Perbarui detail informasi tugas Anda"
            etTitle.setText(existing.title)
            etCourse.setText(existing.course)
            etDescription.setText(existing.description)
            etDeadline.setText(existing.deadline)
            btnSave.text = "Perbarui"
        }

        updatePriorityChips()

        etDeadline.setOnClickListener { showDatePicker(etDeadline) }

        val dialog = AlertDialog.Builder(ctx)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val course = etCourse.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val deadline = etDeadline.text.toString().trim()

            if (title.isBlank() || course.isBlank() || deadline.isBlank()) {
                Toast.makeText(ctx, "Nama tugas, mata kuliah, dan tenggat waktu wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val sharedPrefs = ctx.getSharedPreferences("TaskMatePrefs", android.content.Context.MODE_PRIVATE)
            val currentUserEmail = sharedPrefs.getString("userEmail", "naila@taskmate.app") ?: "naila@taskmate.app"

            executor.execute {
                if (existing == null) {
                    database.taskDao().insert(Task(
                        title = title,
                        course = course,
                        description = description,
                        deadline = deadline,
                        priority = selectedPriority,
                        userEmail = currentUserEmail
                    ))
                } else {
                    database.taskDao().update(existing.copy(
                        title = title,
                        course = course,
                        description = description,
                        deadline = deadline,
                        priority = selectedPriority
                    ))
                }
                loadTasks()
            }
            dialog.dismiss()
            Toast.makeText(ctx, if (existing == null) "Tugas berhasil ditambahkan." else "Tugas berhasil diperbarui.", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun showDatePicker(target: EditText) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                target.setText(String.format(Locale.getDefault(), "%02d-%02d-%04d", day, month + 1, year))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun confirmDelete(task: Task) {
        val ctx = requireContext()
        AlertDialog.Builder(ctx)
            .setTitle("Konfirmasi Hapus Tugas")
            .setMessage("Apakah Anda yakin ingin menghapus tugas '${task.title}' secara permanen?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                executor.execute {
                    database.taskDao().delete(task)
                    loadTasks()
                }
                Toast.makeText(ctx, "Tugas berhasil dihapus.", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    override fun onDestroyView() {
        super.onDestroyView()
        executor.shutdown()
    }
}
