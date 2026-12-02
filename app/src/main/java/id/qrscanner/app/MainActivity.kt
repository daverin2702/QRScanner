package id.qrscanner.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import org.json.JSONArray

class MainActivity : AppCompatActivity() {

    private lateinit var cardResult: MaterialCardView
    private lateinit var tvType: TextView
    private lateinit var tvResult: TextView
    private lateinit var btnOpen: MaterialButton
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: ArrayAdapter<String>

    private val history = mutableListOf<String>()
    private var currentText: String? = null
    private val prefs by lazy { getSharedPreferences("qr_prefs", MODE_PRIVATE) }

    private val scanLauncher = registerForActivityResult(ScanContract()) { result ->
        val text = result.contents
        if (text == null) {
            Toast.makeText(this, "Scan dibatalkan", Toast.LENGTH_SHORT).show()
        } else {
            showResult(text, addToHistory = true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cardResult = findViewById(R.id.cardResult)
        tvType = findViewById(R.id.tvType)
        tvResult = findViewById(R.id.tvResult)
        btnOpen = findViewById(R.id.btnOpen)
        tvEmpty = findViewById(R.id.tvEmpty)
        val listHistory = findViewById<ListView>(R.id.listHistory)

        loadHistory()
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, history)
        listHistory.adapter = adapter
        listHistory.setOnItemClickListener { _, _, pos, _ ->
            showResult(history[pos], addToHistory = false)
        }
        updateEmptyState()

        findViewById<MaterialButton>(R.id.btnScan).setOnClickListener { startScan() }
        findViewById<MaterialButton>(R.id.btnCopy).setOnClickListener { copyResult() }
        findViewById<MaterialButton>(R.id.btnShare).setOnClickListener { shareResult() }
        findViewById<MaterialButton>(R.id.btnClear).setOnClickListener { clearHistory() }
        btnOpen.setOnClickListener { openLink() }
    }

    private fun startScan() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Arahkan kamera ke QR code")
            setBeepEnabled(true)
            setOrientationLocked(false)
            setCameraId(0)
        }
        scanLauncher.launch(options)
    }

    private fun showResult(text: String, addToHistory: Boolean) {
        currentText = text
        cardResult.visibility = View.VISIBLE
        tvResult.text = text

        val isUrl = isLink(text)
        tvType.text = when {
            isUrl && text.contains("github.com", ignoreCase = true) -> "🐙 Link GitHub"
            isUrl -> "🔗 Link"
            else -> "📝 Teks"
        }
        btnOpen.isEnabled = isUrl

        if (addToHistory) {
            history.remove(text)
            history.add(0, text)
            while (history.size > 50) history.removeAt(history.lastIndex)
            saveHistory()
            adapter.notifyDataSetChanged()
            updateEmptyState()
        }
    }

    private fun isLink(text: String): Boolean {
        val t = text.trim()
        return t.startsWith("http://", true) || t.startsWith("https://", true) ||
            (!t.contains(" ") && Patterns.WEB_URL.matcher(t).matches())
    }

    private fun openLink() {
        val text = currentText?.trim() ?: return
        val url = if (text.startsWith("http://", true) || text.startsWith("https://", true)) text
        else "https://$text"
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyResult() {
        val text = currentText ?: return
        val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("QR", text))
        Toast.makeText(this, "Disalin ke clipboard", Toast.LENGTH_SHORT).show()
    }

    private fun shareResult() {
        val text = currentText ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Bagikan hasil scan"))
    }

    private fun clearHistory() {
        history.clear()
        saveHistory()
        adapter.notifyDataSetChanged()
        updateEmptyState()
    }

    private fun updateEmptyState() {
        tvEmpty.visibility = if (history.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadHistory() {
        val raw = prefs.getString("history", "[]") ?: "[]"
        val arr = JSONArray(raw)
        for (i in 0 until arr.length()) history.add(arr.getString(i))
    }

    private fun saveHistory() {
        prefs.edit().putString("history", JSONArray(history).toString()).apply()
    }
}
