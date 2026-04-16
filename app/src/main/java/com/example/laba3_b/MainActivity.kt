package com.example.laba3_b

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var textViewData: TextView
    private lateinit var textViewEncryptedToken: TextView
    private lateinit var textViewDecryptedToken: TextView
    private lateinit var switchMitm: SwitchCompat
    private lateinit var buttonLoad: Button
    private lateinit var tokenManager: Token

    companion object {
        private const val TOKEN = "super_secret_token_12345"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        textViewData = findViewById(R.id.textViewData)
        textViewEncryptedToken = findViewById(R.id.textViewEncryptedToken)
        textViewDecryptedToken = findViewById(R.id.textViewDecryptedToken)
        switchMitm = findViewById(R.id.switchMitm)
        buttonLoad = findViewById(R.id.buttonLoad)

        tokenManager = Token(this)

        if (tokenManager.getToken() == null) {
            tokenManager.saveToken(TOKEN)
        }

        val decryptedToken = tokenManager.getToken()
        textViewDecryptedToken.text = "$decryptedToken"

        val encryptedToken = tokenManager.getEncryptedToken()
        textViewEncryptedToken.text = "$encryptedToken"

        println("Расшифрованный токен: $decryptedToken")
        println("Зашифрованный токен: $encryptedToken")

        buttonLoad.setOnClickListener {
            loadData()
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            buttonLoad.isEnabled = false
            textViewData.text = "Загрузка данных..."

            val token = tokenManager.getToken()

            if (token == null) {
                textViewData.text = "Ошибка: токен не найден в безопасном хранилище"
                buttonLoad.isEnabled = true
                return@launch
            }

            val result = withContext(Dispatchers.IO) {
                    if (switchMitm.isChecked) {
                        FakeData.getFakeUser()
                    } else {
                        RetrofitClient.api.getUser(token)
                    }
            }

            buttonLoad.isEnabled = true

            if (result != null) {
                displayUserData(result)

                if (switchMitm.isChecked) {
                    Toast.makeText(
                        this@MainActivity,
                        "MITM атака активна Данные были подменены",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Данные успешно загружены из API",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun displayUserData(user: User) {
        val mitmWarning = if (switchMitm.isChecked) {
            """
            MITM атака активна
            Данные были подменены
            
            """.trimIndent()
        } else {
            """
            Обычная загрузка (MITM выключен)
            Данные получены с API сервера
            
            """.trimIndent()
        }

        textViewData.text = """
            $mitmWarning
            Данные пользователя:
             id: ${user.id}
             name: ${user.name}
             username: ${user.username}
             email: ${user.email}
             address:
                street: ${user.address.street}
                suite: ${user.address.suite}
                city: ${user.address.city}
                zipcode: ${user.address.zipcode}
                geo:
                    lat: ${user.address.geo.lat}
                    lng: ${user.address.geo.lng}
              phone: ${user.phone}
              website: ${user.website}
              company:
                 name: ${user.company.name}
                 catchPhrase: ${user.company.catchPhrase}
                 bs: ${user.company.bs}
        """.trimMargin()
    }
}
