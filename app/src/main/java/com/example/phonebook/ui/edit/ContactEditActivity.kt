package com.example.phonebook.ui.edit

import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.phonebook.R
import com.example.phonebook.data.AppDatabase
import com.example.phonebook.data.Contact
import com.example.phonebook.data.ContactRepository
import com.example.phonebook.databinding.ActivityContactEditBinding
import com.example.phonebook.util.PhoneFormatWatcher
import kotlinx.coroutines.launch

class ContactEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_id"
    }

    private lateinit var binding: ActivityContactEditBinding
    private val repo by lazy {
        ContactRepository(AppDatabase.get(this).contactDao())
    }

    private var contactId: Long = 0L
    private var photoUri: String? = null

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            photoUri = it.toString()
            binding.avatar.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // TextWatcher 2 — форматирование телефона
        binding.phoneInput.addTextChangedListener(PhoneFormatWatcher(binding.phoneInput))

        // TextWatcher 3 — проверка email в реальном времени
        binding.emailInput.doAfterTextChanged { text ->
            val value = text?.toString().orEmpty()
            binding.emailLayout.error =
                if (value.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(value).matches())
                    getString(R.string.error_email)
                else null
        }

        // загрузка существующего контакта (если редактирование)
        contactId = intent.getLongExtra(EXTRA_ID, 0L)
        if (contactId != 0L) {
            lifecycleScope.launch {
                val contact = repo.getById(contactId)
                contact?.let { fillForm(it) }
            }
        }

        binding.btnPhoto.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        binding.btnSave.setOnClickListener { save() }
    }

    private fun fillForm(c: Contact) {
        binding.nameInput.setText(c.name)
        binding.phoneInput.setText(c.phone)
        binding.emailInput.setText(c.email)
        photoUri = c.photoUri
        if (!c.photoUri.isNullOrBlank()) {
            binding.avatar.setImageURI(Uri.parse(c.photoUri))
        }
    }

    private fun save() {
        val name = binding.nameInput.text?.toString()?.trim().orEmpty()
        val phone = binding.phoneInput.text?.toString()?.trim().orEmpty()
        val email = binding.emailInput.text?.toString()?.trim().orEmpty()

        var ok = true

        if (name.isBlank()) {
            binding.nameLayout.error = getString(R.string.error_empty_name)
            ok = false
        } else {
            binding.nameLayout.error = null
        }

        if (phone.length < 5) {
            binding.phoneLayout.error = getString(R.string.error_empty_phone)
            ok = false
        } else {
            binding.phoneLayout.error = null
        }

        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.error = getString(R.string.error_email)
            ok = false
        }

        if (!ok) return

        val contact = Contact(
            id = contactId,
            name = name,
            phone = phone,
            email = email,
            photoUri = photoUri
        )

        lifecycleScope.launch {
            repo.save(contact)
            Toast.makeText(this@ContactEditActivity, R.string.contact_saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}