package com.nbook.app

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {
    private lateinit var number: EditText
    private lateinit var name: EditText
    private lateinit var listView: ListView
    private var calls = listOf<Call>()

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        number = EditText(this).apply { hint = "رقم الهاتف" }
        name = EditText(this).apply { hint = "الاسم" }
        val save = Button(this).apply { text = "حفظ في nbook" }
        listView = ListView(this)
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            addView(number); addView(name); addView(save); addView(listView)
        })
        save.setOnClickListener {
            if (key(number.text.toString()).isNotEmpty() && name.text.isNotBlank()) {
                book(this).edit()
                    .putString(key(number.text.toString()), name.text.toString()).apply()
                name.text.clear()
                show()
            }
        }
        listView.setOnItemClickListener { _, _, i, _ -> number.setText(calls[i].number) }
        requestPermissions(arrayOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.POST_NOTIFICATIONS), 1)
    }

    override fun onResume() { super.onResume(); show() }

    override fun onRequestPermissionsResult(code: Int, p: Array<out String>, r: IntArray) = show()

    private fun show() {
        if (checkSelfPermission(Manifest.permission.READ_CALL_LOG) !=
            PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.READ_CONTACTS) !=
            PackageManager.PERMISSION_GRANTED) return
        calls = readLog(this).take(100)
        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1,
            calls.map { "${nameOf(this, it.number)}\n${it.number}\n${it.time()}" })
    }
}
