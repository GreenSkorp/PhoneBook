package com.example.phonebook.data

class ContactRepository(private val dao: ContactDao) {

    fun observeAll() = dao.observeAll()

    fun search(query: String) = dao.search(query)

    suspend fun getById(id: Long) = dao.getById(id)

    suspend fun save(contact: Contact): Long {
        return if (contact.id == 0L) {
            dao.insert(contact)
        } else {
            dao.update(contact)
            contact.id
        }
    }

    suspend fun delete(contact: Contact) = dao.delete(contact)
}