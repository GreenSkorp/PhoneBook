package com.example.phonebook.ui.list

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.phonebook.databinding.ActivityContactListBinding
import com.example.phonebook.ui.detail.ContactDetailActivity
import com.example.phonebook.ui.edit.ContactEditActivity
import kotlinx.coroutines.launch

class ContactListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContactListBinding
    private val viewModel: ContactListViewModel by viewModels()
    private val adapter = ContactAdapter { contact ->
        startActivity(
            Intent(this, ContactDetailActivity::class.java)
                .putExtra(ContactDetailActivity.EXTRA_ID, contact.id)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        // TextWatcher 1 — поиск
        binding.searchInput.doAfterTextChanged { text ->
            viewModel.setQuery(text?.toString().orEmpty())
        }

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, ContactEditActivity::class.java))
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.contacts.collect { list ->
                    adapter.submitList(list)
                    binding.emptyText.isVisible = list.isEmpty()
                    binding.recycler.isVisible = list.isNotEmpty()
                }
            }
        }
    }
}