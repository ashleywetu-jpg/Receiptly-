package com.ashley.receiptly.data

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavController
import com.ashley.receiptly.models.User
import com.ashley.receiptly.ui.theme.navigation.ROUTE_DASHBOARD
import com.ashley.receiptly.ui.theme.navigation.ROUTE_LOGIN
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AuthViewModel(var navController: NavController, var context: Context) {

    private var mAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val businessDataStore = BusinessDataStore(context)

    fun getGoogleSignInClient(): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("383835760125-617247bsun9rpi6567964lcqvtgmmoes.apps.googleusercontent.com") // You'll need to replace this with your actual Web Client ID from Firebase
            .requestEmail()
            .build()
        return GoogleSignIn.getClient(context, gso)
    }

    fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        mAuth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = mAuth.currentUser
                val userId = user?.uid ?: ""
                val email = user?.email ?: ""
                val displayName = user?.displayName ?: ""

                val userRef = FirebaseDatabase.getInstance().getReference("Users/$userId")
                
                // Check if user already exists in database
                userRef.get().addOnSuccessListener { snapshot ->
                    val businessName: String
                    if (!snapshot.exists()) {
                        // New user via Google, create record
                        businessName = displayName
                        val userData = User(displayName, email, displayName, userId)
                        userRef.setValue(userData)
                    } else {
                        // Existing user, sync DataStore
                        val existingUser = snapshot.getValue(User::class.java)
                        businessName = existingUser?.businessName ?: displayName
                    }
                    
                    CoroutineScope(Dispatchers.Main).launch {
                        businessDataStore.saveBusinessInfo(businessName, "", "")
                        Toast.makeText(context, "Google Sign-In Successful", Toast.LENGTH_SHORT).show()
                        navController.navigate(ROUTE_DASHBOARD) {
                            popUpTo(ROUTE_LOGIN) { inclusive = true }
                        }
                    }
                }
            } else {
                Toast.makeText(context, "Google Auth Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun signup(businessName: String, email: String, username: String, pass: String, confpass: String) {
        if (businessName.isBlank() || email.isBlank() || username.isBlank() || pass.isBlank() || confpass.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (pass != confpass) {
            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        mAuth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val currentUser = mAuth.currentUser
                val userId = currentUser?.uid ?: ""
                val userRef = FirebaseDatabase.getInstance().getReference("Users/$userId")
                
                val userData = User(businessName, email, username, userId)
                
                userRef.setValue(userData).addOnCompleteListener { dbTask ->
                    if (dbTask.isSuccessful) {
                        CoroutineScope(Dispatchers.Main).launch {
                            businessDataStore.saveBusinessInfo(businessName, "", "")
                            Toast.makeText(context, "Registration Successful", Toast.LENGTH_SHORT).show()
                            navController.navigate(ROUTE_DASHBOARD) {
                                popUpTo(ROUTE_LOGIN) { inclusive = true }
                            }
                        }
                    } else {
                        Toast.makeText(context, "Database Error: ${dbTask.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Auth Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        mAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userId = mAuth.currentUser?.uid ?: ""
                val userRef = FirebaseDatabase.getInstance().getReference("Users/$userId")
                
                userRef.get().addOnSuccessListener { snapshot ->
                    val user = snapshot.getValue(User::class.java)
                    val businessName = user?.businessName ?: ""
                    
                    CoroutineScope(Dispatchers.Main).launch {
                        businessDataStore.saveBusinessInfo(businessName, "", "")
                        Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT).show()
                        navController.navigate(ROUTE_DASHBOARD) {
                            popUpTo(ROUTE_LOGIN) { inclusive = true }
                        }
                    }
                }.addOnFailureListener {
                    Toast.makeText(context, "Failed to fetch user details", Toast.LENGTH_SHORT).show()
                    navController.navigate(ROUTE_DASHBOARD) {
                        popUpTo(ROUTE_LOGIN) { inclusive = true }
                    }
                }
            } else {
                Toast.makeText(context, "Login Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun logout() {
        mAuth.signOut()
        CoroutineScope(Dispatchers.Main).launch {
            businessDataStore.clearBusinessInfo()
            navController.navigate(ROUTE_LOGIN) {
                popUpTo(ROUTE_DASHBOARD) { inclusive = true }
            }
        }
    }

    fun isLoggedin(): Boolean {
        return mAuth.currentUser != null
    }
}
