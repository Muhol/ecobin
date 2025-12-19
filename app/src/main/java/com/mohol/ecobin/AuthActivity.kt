package com.mohol.ecobin

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.mohol.ecobin.AuthFragments.LoginFragment
import com.mohol.ecobin.AuthFragments.RegisterFragment

class AuthActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null) {
            startActivity(android.content.Intent(this, MainActivity::class.java))
            finish()
            return
        }
        
        setContentView(R.layout.activity_auth)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.authContainer)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        loadFragment(LoginFragment())
//
////       navigation to the home screen
//        val loginBtn = findViewById<Button>(R.id.authButton)
//
//        loginBtn.setOnClickListener {
////       navigate to the main activity
//            val intent = Intent(this, MainActivity::class.java)
//            startActivity(intent)
//
//            finish()
//        }
    }


    fun loadFragment(fragment : Fragment){
        supportFragmentManager.beginTransaction()
            .replace(R.id.authContainer , fragment)
            .commit()
    }

    fun switchToRegister(){
        loadFragment(RegisterFragment())
    }

    fun switchToLogin(){
        loadFragment(LoginFragment())
    }
}