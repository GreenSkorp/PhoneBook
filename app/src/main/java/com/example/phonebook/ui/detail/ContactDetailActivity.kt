package com.example.phonebook.ui.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.phonebook.R
import com.example.phonebook.data.AppDatabase
import com.example.phonebook.data.Contact
import com.example.phonebook.data.ContactRepository
import com.example.phonebook.databinding.ActivityContactDetailBinding
import com.example.phonebook.ui.edit.ContactEditActivity
import kotlinx.coroutines.launch

class ContactDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_id"
    }

    private lateinit var binding: ActivityContactDetailBinding
    private val repo by lazy {
        ContactRepository(AppDatabase.get(this).contactDao())
    }
    private var contact: Contact? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getLongExtra(EXTRA_ID, -1L)
        if (id == -1L) {
            finish()
            return
        }

        lifecycleScope.launch {
            contact = repo.getById(id)
            contact?.let { showContact(it) } ?: finish()
        }

        binding.btnCall.setOnClickListener { callPhone() }
        binding.btnEmail.setOnClickListener { sendEmail() }
        binding.btnMaps.setOnClickListener { openMaps() }
        binding.btnEdit.setOnClickListener { editContact() }
        binding.btnDelete.setOnClickListener { confirmDelete() }
    }

    private fun showContact(c: Contact) {
        binding.name.text = c.name
        binding.phone.text = c.phone
        binding.email.text = c.email.ifBlank { "—" }

        if (!c.photoUri.isNullOrBlank()) {
            binding.avatar.setImageURI(Uri.parse(c.photoUri))
        } else {
            binding.avatar.setImageResource(android.R.drawable.ic_menu_myplaces)
        }
    }

    private fun callPhone() {
        val phone = contact?.phone ?: return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendEmail() {
        val email = contact?.email
        if (email.isNullOrBlank()) {
            Toast.makeText(this, "Email не указан", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun openMaps() {
        val name = contact?.name ?: return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(name)}"))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show()
        }
    }

    private fun editContact() {
        val id = contact?.id ?: return
        startActivity(
            Intent(this, ContactEditActivity::class.java)
                .putExtra(ContactEditActivity.EXTRA_ID, id)
        )
    }

    private fun confirmDelete() {
        val c = contact ?: return
        AlertDialog.Builder(this)
            .setTitle("Удалить контакт?")
            .setMessage(c.name)
            .setPositiveButton("Удалить") { _, _ ->
                lifecycleScope.launch {
                    repo.delete(c)
                    Toast.makeText(this@ContactDetailActivity, R.string.contact_deleted, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // обновляем данные после редактирования
        val id = intent.getLongExtra(EXTRA_ID, -1L)
        if (id != -1L) {
            lifecycleScope.launch {
                contact = repo.getById(id)
                contact?.let { showContact(it) }
            }
        }
    }
}