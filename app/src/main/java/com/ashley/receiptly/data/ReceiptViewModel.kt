package com.ashley.receiptly.data

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import com.ashley.receiptly.models.Receipt
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ReceiptViewModel(private val context: Context) {
    private val mAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val currentUserId: String
        get() = mAuth.currentUser?.uid ?: ""
    
    private var receiptsRef: DatabaseReference? = null
    val receiptsList = mutableStateListOf<Receipt>()

    init {
        fetchReceipts()
    }

    fun fetchReceipts() {
        val uid = currentUserId
        if (uid.isEmpty()) {
            receiptsList.clear()
            return
        }
        
        receiptsRef = database.getReference("Users/$uid/Receipts")
        receiptsRef?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                receiptsList.clear()
                for (child in snapshot.children) {
                    val receipt = child.getValue(Receipt::class.java)
                    if (receipt != null) {
                        receiptsList.add(receipt)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Failed to load receipts: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun addReceipt(itemName: String, amount: Double, date: String, paymentMode: String, customerPhone: String) {
        val uid = currentUserId
        if (uid.isEmpty()) return
        
        val ref = database.getReference("Users/$uid/Receipts")
        val id = ref.push().key ?: return
        val newReceipt = Receipt(id, itemName, amount, date, paymentMode, customerPhone)
        
        ref.child(id).setValue(newReceipt).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Receipt saved successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed to save receipt: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
