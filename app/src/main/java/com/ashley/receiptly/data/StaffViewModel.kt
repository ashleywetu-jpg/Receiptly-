package com.ashley.receiptly.data

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import com.ashley.receiptly.models.Staff
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class StaffViewModel(private val context: Context) {
    private val mAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val currentUserId = mAuth.currentUser?.uid ?: ""
    private val staffRef = database.getReference("Users/$currentUserId/Staff")

    val staffList = mutableStateListOf<Staff>()

    init {
        fetchStaff()
    }

    private fun fetchStaff() {
        if (currentUserId.isEmpty()) return
        
        staffRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                staffList.clear()
                for (child in snapshot.children) {
                    val staff = child.getValue(Staff::class.java)
                    if (staff != null) {
                        staffList.add(staff)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Failed to load staff: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun addStaff(name: String, role: String, phone: String, email: String) {
        if (currentUserId.isEmpty()) return
        
        val id = staffRef.push().key ?: return
        val newStaff = Staff(id, name, role, phone, email)
        
        staffRef.child(id).setValue(newStaff).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Staff added successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed to add staff: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun deleteStaff(id: String) {
        staffRef.child(id).removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Staff removed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
