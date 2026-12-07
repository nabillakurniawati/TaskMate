package com.example.taskmate

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.taskmate.data.TaskDatabase
import java.util.concurrent.Executors

class AccountFragment : Fragment() {

    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var database: TaskDatabase

    private lateinit var imgAvatar: ImageView
    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var tvUserStatus: TextView
    private lateinit var tvAccTotalTasks: TextView
    private lateinit var tvAccFocusTime: TextView
    private lateinit var tvAccStreak: TextView
    private lateinit var tvSubTargetFocus: TextView
    private lateinit var btnEditProfile: Button

    private var userName = "Naila Marini"
    private var userEmail = "naila@taskmate.app"
    private var targetFocusMinutes = 25
    private var currentAvatarRes = R.drawable.avatar_1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_account, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        database = TaskDatabase.getDatabase(ctx)

        val sharedPrefs = ctx.getSharedPreferences("TaskMatePrefs", android.content.Context.MODE_PRIVATE)
        userName = sharedPrefs.getString("userName", "Naila Marini") ?: "Naila Marini"
        userEmail = sharedPrefs.getString("userEmail", "naila@taskmate.app") ?: "naila@taskmate.app"

        imgAvatar = view.findViewById(R.id.imgAvatar)
        tvUserName = view.findViewById(R.id.tvUserName)
        tvUserEmail = view.findViewById(R.id.tvUserEmail)
        tvUserStatus = view.findViewById(R.id.tvUserStatus)
        tvAccTotalTasks = view.findViewById(R.id.tvAccTotalTasks)
        tvAccFocusTime = view.findViewById(R.id.tvAccFocusTime)
        tvAccStreak = view.findViewById(R.id.tvAccStreak)
        tvSubTargetFocus = view.findViewById(R.id.tvSubTargetFocus)
        btnEditProfile = view.findViewById(R.id.btnEditProfile)

        updateProfileViews()

        imgAvatar.setOnClickListener { showAvatarSelectionDialog() }
        btnEditProfile.setOnClickListener { showEditProfileDialog() }
        view.findViewById<View>(R.id.itemTargetFocus).setOnClickListener { showTargetFocusDialog() }
        view.findViewById<View>(R.id.itemAbout).setOnClickListener { showAboutDialog() }
        view.findViewById<View>(R.id.itemReset).setOnClickListener { showResetConfirmationDialog() }
        view.findViewById<View>(R.id.itemLogout).setOnClickListener { showLogoutDialog() }

        loadAccountStats()
    }

    override fun onResume() {
        super.onResume()
        loadAccountStats()
    }

    private fun updateProfileViews() {
        imgAvatar.setImageResource(currentAvatarRes)
        tvUserName.text = userName
        tvUserEmail.text = userEmail
        tvSubTargetFocus.text = "$targetFocusMinutes Menit per sesi"
        tvAccFocusTime.text = "${targetFocusMinutes}m"
    }

    fun loadAccountStats() {
        val ctx = requireContext()
        val sharedPrefs = ctx.getSharedPreferences("TaskMatePrefs", android.content.Context.MODE_PRIVATE)
        val userEmail = sharedPrefs.getString("userEmail", "naila@taskmate.app") ?: "naila@taskmate.app"

        executor.execute {
            val tasks = database.taskDao().getByUser(userEmail)
            val doneCount = tasks.count { it.isDone }
            if (isAdded) {
                requireActivity().runOnUiThread {
                    tvAccTotalTasks.text = doneCount.toString()
                    tvAccStreak.text = if (doneCount > 0) "${doneCount * 2} Sesi" else "0 Sesi"
                }
            }
        }
    }

    private fun showAvatarSelectionDialog() {
        val ctx = requireContext()
        val dialogView = LayoutInflater.from(ctx).inflate(R.layout.dialog_select_avatar, null)

        val dialog = AlertDialog.Builder(ctx)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val avatars = listOf(
            dialogView.findViewById<View>(R.id.btnAvatar1) to R.drawable.avatar_1,
            dialogView.findViewById<View>(R.id.btnAvatar2) to R.drawable.avatar_2,
            dialogView.findViewById<View>(R.id.btnAvatar3) to R.drawable.avatar_3,
            dialogView.findViewById<View>(R.id.btnAvatar4) to R.drawable.avatar_4,
            dialogView.findViewById<View>(R.id.btnAvatar5) to R.drawable.avatar_5
        )

        avatars.forEach { (btn, avatarRes) ->
            btn.setOnClickListener {
                currentAvatarRes = avatarRes
                updateProfileViews()
                dialog.dismiss()
                Toast.makeText(ctx, "Avatar profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            }
        }

        dialogView.findViewById<Button>(R.id.btnCancelAvatar).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showEditProfileDialog() {
        val ctx = requireContext()
        val dialogView = LayoutInflater.from(ctx).inflate(R.layout.dialog_edit_profile, null)

        val etName = dialogView.findViewById<EditText>(R.id.etEditName)
        val etEmail = dialogView.findViewById<EditText>(R.id.etEditEmail)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancelProfile)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveProfile)

        etName.setText(userName)
        etEmail.setText(userEmail)

        val dialog = AlertDialog.Builder(ctx)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val newName = etName.text.toString().trim()
            val newEmail = etEmail.text.toString().trim()

            if (newName.isNotBlank()) userName = newName
            if (newEmail.isNotBlank()) userEmail = newEmail

            val sharedPrefs = ctx.getSharedPreferences("TaskMatePrefs", android.content.Context.MODE_PRIVATE)
            sharedPrefs.edit().apply {
                putString("userName", userName)
                putString("userEmail", userEmail)
                apply()
            }

            updateProfileViews()
            dialog.dismiss()
            Toast.makeText(ctx, "Profil berhasil diperbarui.", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun showTargetFocusDialog() {
        val ctx = requireContext()
        val options = arrayOf("15 Menit", "25 Menit (Standar)", "45 Menit", "60 Menit")
        val minuteValues = intArrayOf(15, 25, 45, 60)

        AlertDialog.Builder(ctx)
            .setTitle("Pilih Target Fokus Harian")
            .setItems(options) { _, which ->
                targetFocusMinutes = minuteValues[which]
                updateProfileViews()
                Toast.makeText(ctx, "Target fokus diperbarui menjadi $targetFocusMinutes menit.", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showAboutDialog() {
        val ctx = requireContext()
        AlertDialog.Builder(ctx)
            .setTitle("Tentang TaskMate")
            .setMessage("TaskMate Versi 2.0\n\nAplikasi manajemen tugas & Pomodoro focus timer dengan antarmuka elegan Pink Rose, tipografi Poppins, dan ikon ilustrasi menarik.\n\nDidesain secara khusus untuk mendukung produktivitas kerja Anda.")
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showResetConfirmationDialog() {
        val ctx = requireContext()
        AlertDialog.Builder(ctx)
            .setTitle("Konfirmasi Reset Data")
            .setMessage("Apakah Anda yakin ingin menghapus SELURUH data tugas? Tindakan ini akan menghapus seluruh catatan secara permanen.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus Seluruh Data") { _, _ ->
                val sharedPrefs = ctx.getSharedPreferences("TaskMatePrefs", android.content.Context.MODE_PRIVATE)
                val userEmail = sharedPrefs.getString("userEmail", "naila@taskmate.app") ?: "naila@taskmate.app"
                executor.execute {
                    database.taskDao().deleteByUser(userEmail)
                    if (isAdded) {
                        requireActivity().runOnUiThread {
                            loadAccountStats()
                            Toast.makeText(ctx, "Seluruh data tugas berhasil dibersihkan.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .show()
    }

    private fun showLogoutDialog() {
        val ctx = requireContext()
        AlertDialog.Builder(ctx)
            .setTitle("Konfirmasi Keluar")
            .setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ ->
                val sharedPrefs = ctx.getSharedPreferences("TaskMatePrefs", android.content.Context.MODE_PRIVATE)
                sharedPrefs.edit().putBoolean("isLoggedIn", false).apply()

                Toast.makeText(ctx, "Berhasil keluar dari akun.", Toast.LENGTH_SHORT).show()
                val intent = Intent(ctx, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        executor.shutdown()
    }
}
