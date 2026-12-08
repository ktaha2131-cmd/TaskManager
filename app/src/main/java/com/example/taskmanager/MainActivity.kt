
package com.example.taskmanager

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.*
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    data class Task(
        var title: String,
        var done: Boolean = false
    )

    private val tasks = mutableListOf<Task>()
    private lateinit var taskList: LinearLayout
    private lateinit var statistics: TextView

    private val blue = Color.parseColor("#2563EB")
    private val dark = Color.parseColor("#172554")
    private val green = Color.parseColor("#16A34A")

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadTasks()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F1F5F9"))
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        setContentView(root)

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            view.setPadding(
                dp(20) + bars.left,
                dp(20) + bars.top,
                dp(20) + bars.right,
                dp(20) + bars.bottom
            )
            insets
        }

        root.addView(
            makeText(
                getString(R.string.variant_name),
                30,
                dark,
                true
            )
        )

        root.addView(
            makeText(
                "Тапсырмаларды басқару жүйесі",
                16,
                Color.GRAY
            )
        )

        val variantColor = when (BuildConfig.BUILD_TYPE) {
            "debug" -> "#2563EB"
            "staging" -> "#D97706"
            else -> "#16A34A"
        }

        val variantInfo = makeText(
            "Режим: ${BuildConfig.BUILD_TYPE.uppercase()}",
            15,
            Color.WHITE,
            true
        )

        variantInfo.background = rounded(variantColor)
        variantInfo.setPadding(dp(12), dp(10), dp(12), dp(10))
        root.addView(variantInfo)

        statistics = makeText("", 18, blue, true)
        statistics.setPadding(dp(15), dp(20), dp(15), dp(20))
        statistics.background = rounded("#DBEAFE")
        root.addView(statistics)

        val scroll = ScrollView(this)

        taskList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(taskList)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val addButton = Button(this).apply {
            text = "+ Тапсырма қосу"
            textSize = 16f
            setTextColor(Color.WHITE)
            background = rounded("#2563EB")

            setOnClickListener {
                showTaskDialog()
            }
        }

        root.addView(
            addButton,
            LinearLayout.LayoutParams(-1, dp(55))
        )

        val version = packageManager
            .getPackageInfo(packageName, 0).versionName

        val footer = makeText(
            "Version $version • ${BuildConfig.BUILD_TYPE}",
            13,
            Color.GRAY
        )

        footer.gravity = android.view.Gravity.CENTER
        footer.setPadding(0, dp(12), 0, 0)
        root.addView(footer)

        val apiInfo = makeText(
            "API: ${BuildConfig.API_URL}",
            11,
            Color.GRAY
        )

        apiInfo.gravity = android.view.Gravity.CENTER
        root.addView(apiInfo)

        refreshTasks()
    }

    private fun makeText(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }

            setPadding(0, dp(8), 0, dp(8))
        }
    }

    private fun rounded(color: String): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = dp(16).toFloat()
        }
    }

    private fun refreshTasks() {

        taskList.removeAllViews()

        val completed = tasks.count { it.done }

        statistics.text =
            "Барлығы: ${tasks.size}     Орындалған: $completed"

        if (tasks.isEmpty()) {
            taskList.addView(
                makeText(
                    "Әзірге тапсырма жоқ.\nЖаңа тапсырма қосыңыз.",
                    17,
                    Color.GRAY
                )
            )
        }

        tasks.forEachIndexed { index, task ->

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded("#FFFFFF")
                setPadding(dp(12), dp(10), dp(12), dp(10))
            }

            val params = LinearLayout.LayoutParams(-1, -2)
            params.setMargins(0, dp(10), 0, dp(4))

            val checkBox = CheckBox(this).apply {
                text = task.title
                textSize = 18f
                setTextColor(if (task.done) green else dark)
                isChecked = task.done

                setOnCheckedChangeListener { _, checked ->
                    task.done = checked
                    saveTasks()
                    refreshTasks()
                }
            }

            card.addView(checkBox)

            val status = makeText(
                if (task.done) "Орындалды" else "Орындалуда",
                14,
                if (task.done) green else Color.GRAY
            )

            card.addView(status)

            val buttons = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            val editButton = Button(this).apply {
                text = "Өзгерту"

                setOnClickListener {
                    showTaskDialog(index)
                }
            }

            val deleteButton = Button(this).apply {
                text = "Өшіру"
                setTextColor(Color.RED)

                setOnClickListener {

                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Тапсырманы өшіру")
                        .setMessage("Тапсырманы өшіргіңіз келе ме?")
                        .setPositiveButton("Иә") { _, _ ->
                            tasks.removeAt(index)
                            saveTasks()
                            refreshTasks()
                        }
                        .setNegativeButton("Жоқ", null)
                        .show()
                }
            }

            buttons.addView(
                editButton,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            buttons.addView(
                deleteButton,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            card.addView(buttons)
            taskList.addView(card, params)
        }
    }

    private fun showTaskDialog(index: Int = -1) {

        val input = EditText(this).apply {
            hint = "Тапсырма атауы"

            if (index >= 0) {
                setText(tasks[index].title)
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(
                if (index >= 0) "Тапсырманы өзгерту"
                else "Жаңа тапсырма"
            )
            .setView(input)
            .setPositiveButton("Сақтау", null)
            .setNegativeButton("Бас тарту", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val value = input.text.toString().trim()

                    if (value.isEmpty()) {
                        input.error = "Тапсырма атауын енгізіңіз"
                        return@setOnClickListener
                    }

                    if (index >= 0) {
                        tasks[index].title = value
                    } else {
                        tasks.add(Task(value))
                    }

                    saveTasks()
                    refreshTasks()
                    dialog.dismiss()
                }
        }

        dialog.show()
    }

    private fun saveTasks() {

        val array = JSONArray()

        tasks.forEach { task ->
            val obj = JSONObject()
            obj.put("title", task.title)
            obj.put("done", task.done)
            array.put(obj)
        }

        getSharedPreferences("task_data", MODE_PRIVATE)
            .edit()
            .putString("tasks", array.toString())
            .apply()
    }

    private fun loadTasks() {

        val data = getSharedPreferences("task_data", MODE_PRIVATE)
            .getString("tasks", "[]") ?: "[]"

        try {
            val array = JSONArray(data)

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)

                tasks.add(
                    Task(
                        obj.getString("title"),
                        obj.getBoolean("done")
                    )
                )
            }
        } catch (e: Exception) {
            tasks.clear()
        }
    }
}
