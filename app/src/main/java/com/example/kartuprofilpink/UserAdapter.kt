package com.example.kartuprofilpink

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Pertemuan 10 — adapter RecyclerView untuk daftar pengguna.
// Satu baris (item_user.xml) menampilkan nama, username, dan email.
class UserAdapter(private val users: List<User>) :
    RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvInisialUser: TextView = itemView.findViewById(R.id.tvInisialUser)
        val tvNamaUser: TextView = itemView.findViewById(R.id.tvNamaUser)
        val tvEmailUser: TextView = itemView.findViewById(R.id.tvEmailUser)
        val tvUsernameUser: TextView = itemView.findViewById(R.id.tvUsernameUser)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.tvInisialUser.text = user.name
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }
        holder.tvNamaUser.text = user.name
        holder.tvUsernameUser.text = "@${user.username}"
        holder.tvEmailUser.text = user.email
    }

    override fun getItemCount(): Int = users.size
}
