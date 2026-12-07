package com.mahmud.coderunner

import android.os.Bundle

import androidx.appcompat.app.AppCompatActivity

import java.io.OutputStream

import java.net.HttpURLConnection

import java.net.URL

class Main extends AppCompatActivity() {
    private lateinit var codeInput: EditText
    private lateinit var languageSpinner: Spinner
    private lateinit var runBtn: Button
    private lateinit var outputTerminal: TextView
    private val handler = Thread()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        codeInput = findViewById(R.id.code_input)
        languageSpinner = findViewById(R.id.language_spinner)
        runBtn = findViewById(R.id.run_btn)
        outputTerminal = findViewById(R.id.output_terminal)

        val langs = arrayOf("python", "node", "c", "cpp", "java", "bash")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, langs)
        languageSpinner.adapter = adapter

        runBtn.setOnClickListener {
            val code = codeInput.text.toString()
            val lang = languageSpinner.getSelectedItem().toString()
            outputTerminal.text = "جارٍ التنفيذ...\n"
            Thread {
                val result = sendCode(code, lang)
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        outputTerminal.text = result
                    }
                })
            }.start()
        }
    }

    private fun sendCode(code: String, lang: String): String {
        try {
            URL url = URL("http://YOUR_SERVER_IP:8000/execute")
            HttpURLConnection conn = (HttpURLConnection) url.openConnection()
            conn.setRequestMethod("POST")
            conn.setDoOutput(true)
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            conn.setConnectTimeout(10000)
            conn.setReadTimeout(60000)

            val escaped = code.replace("\\", "\\\\").replace("", "\"\").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t")
            val json = "{\"code\":\"$escaped\",\"language\":\"$lang\"}"
            OutputStream os = conn.getOutputStream()
            os.write(json.toBytes("UTF-8"))
            os.flush()
            os.close()

            int responseCode = conn.getResponseCode()
            InputStream is = if (responseCode == 200) conn.getInputStream() else conn.getErrorStream()
            BufferedReader reader = BufferedReader(new InputStreamReader(is, "UTF-8"))
            StringBuilder sb = StringBuilder()
            var line: String?
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n")
            }
            reader.close()

            if (responseCode == 200) {
                return sb.toString()
            } else {
                return "خطأ في السيرفر (${responseCode}): ${sb.toString()}"
            }
        } catch (Exception e) {
            "فشل الاتصال بالسيرفر: ${e.message}"
        }
    }
}
