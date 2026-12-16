package com.example.deskflow.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.deskflow.R
import com.example.deskflow.model.UserModel
import com.example.deskflow.repo.UserRepoImpl
import com.example.deskflow.viewmodel.UserViewModel

class RegistrationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val userViewModel = UserViewModel(UserRepoImpl())
        setContent {
            RegistrationBody(userViewModel)
        }
    }
}

@Composable
fun RegistrationBody(userViewModel: UserViewModel? = null) {
    val context = LocalContext.current
    val activity = context as? Activity
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordHidden by remember { mutableStateOf(true) }
    var confirmPasswordHidden by remember { mutableStateOf(true) }
    var agreeToTerms by remember { mutableStateOf(false) }

    DeskFlowAuthScaffold {
        Text(
            text = "Create your account",
            color = TextDark,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Start managing your helpdesk with DeskFlow",
            color = TextMuted,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        DeskFlowLabeledField(
            label = "Full name",
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = "Your full name",
            leadingIconRes = R.drawable.ic_person_outline
        )

        Spacer(modifier = Modifier.height(14.dp))

        DeskFlowLabeledField(
            label = "Email address",
            value = email,
            onValueChange = { email = it },
            placeholder = "you@company.com",
            leadingIconRes = R.drawable.ic_mail_outline,
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(14.dp))

        DeskFlowLabeledField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            placeholder = "Create a password",
            leadingIconRes = R.drawable.ic_lock_outline,
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordHidden = passwordHidden,
            onTogglePasswordVisibility = { passwordHidden = !passwordHidden }
        )

        Spacer(modifier = Modifier.height(14.dp))

        DeskFlowLabeledField(
            label = "Confirm password",
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = "Re-enter your password",
            leadingIconRes = R.drawable.ic_lock_outline,
            keyboardType = KeyboardType.Password,
            isPassword = true,
            passwordHidden = confirmPasswordHidden,
            onTogglePasswordVisibility = { confirmPasswordHidden = !confirmPasswordHidden }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = agreeToTerms,
                onCheckedChange = { agreeToTerms = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = PrimaryButtonBlue,
                    uncheckedColor = BorderLight
                ),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "I agree to the ",
                color = TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.clickable { agreeToTerms = !agreeToTerms }
            )
            Text(
                text = "Terms of Service",
                color = LinkBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable {
                    context.startActivity(
                        Intent(context, TermsAndConditionsActivity::class.java)
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {
                val trimmedName = fullName.trim()
                val trimmedEmail = email.trim()
                when {
                    trimmedName.isEmpty() || trimmedEmail.isEmpty() || password.isBlank() -> {
                        Toast.makeText(
                            context,
                            "Please fill in all fields",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    password != confirmPassword -> {
                        Toast.makeText(
                            context,
                            "Passwords do not match",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    !agreeToTerms -> {
                        Toast.makeText(
                            context,
                            "Please agree to the Terms of Service",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    else -> {
                        userViewModel?.register(trimmedEmail, password) { success, message, userId ->
                            if (success) {
                                val parts = trimmedName.split(" ", limit = 2)
                                val model = UserModel(
                                    id = userId,
                                    email = trimmedEmail,
                                    fName = parts.firstOrNull().orEmpty(),
                                    lName = parts.getOrNull(1).orEmpty()
                                )
                                userViewModel.addUserToDatabase(userId, model) { dbSuccess, dbMessage ->
                                    Toast.makeText(
                                        context,
                                        if (dbSuccess) message else dbMessage,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    if (dbSuccess) {
                                        context.startActivity(
                                            Intent(context, LoginActivity::class.java)
                                        )
                                        activity?.finish()
                                    }
                                }
                            } else {
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryButtonBlue,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(vertical = 13.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Text(
                text = "Create Account",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account? ",
                color = TextMuted,
                fontSize = 12.sp
            )
            Text(
                text = "Sign in",
                color = LinkBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable {
                    context.startActivity(Intent(context, LoginActivity::class.java))
                    activity?.finish()
                }
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun RegistrationPhonePreview() {
    RegistrationBody()
}
