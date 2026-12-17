package com.example.phonebook.ui.list

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.phonebook.data.Contact
import com.example.phonebook.databinding.ItemContactBinding

class ContactAdapter(
    private val onClick: (Contact) -> Unit
) : ListAdapter<Contact, ContactAdapter.VH>(DIFF) {

    object DIFF : DiffUtil.ItemCallback<Contact>() {
        override fun areItemsTheSame(a: Contact, b: Contact) = a.id == b.id
        override fun areContentsTheSame(a: Contact, b: Contact) = a == b
    }

    inner class VH(val binding: ItemContactBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemContactBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.binding.name.text = item.name
        holder.binding.phone.text = item.phone

        if (!item.photoUri.isNullOrBlank()) {
            holder.binding.avatar.setImageURI(Uri.parse(item.photoUri))
        } else {
            holder.binding.avatar.setImageResource(android.R.drawable.ic_menu_myplaces)
        }

        holder.binding.root.setOnClickListener { onClick(item) }
    }
}