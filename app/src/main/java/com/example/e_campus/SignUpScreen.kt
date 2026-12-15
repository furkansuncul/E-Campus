package com.example.e_campus

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.e_campus.ui.theme.ECampusTheme

@Composable
fun SignUpScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToSignIn: () -> Unit = {},
    onSignUpSuccess: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Cihazın kendi fiziksel / kaydırma geri tuşu basıldığında da geri dönsün
    BackHandler {
        onNavigateBack()
    }

    val context = LocalContext.current
    val userManager = remember { UserManager(context) }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var agreePersonalData by remember { mutableStateOf(false) }

    val primaryBlue = Color(0xFF0052CC)
    val inputBackgroundColor = Color(0xFFECEFF1)
    val labelColor = Color(0xFF333333)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Sol Üst: Geri Gitme Tuşu
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .size(42.dp)
                    .background(Color(0xFFF1F5F9), shape = CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri Dön",
                    tint = Color(0xFF1E293B)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Üst Görsel / Logo Alanı
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Color(0xFFF8F9FA), shape = RoundedCornerShape(12.dp))
                .border(1.5.dp, Color(0xFF222222), shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = "Görsel Alanı",
                tint = Color(0xFF555555),
                modifier = Modifier.size(52.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ad Soyad Alanı
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Enter your full name",
                fontSize = 13.sp,
                color = labelColor,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("John Doe", color = Color.Gray, fontSize = 14.sp) },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = inputBackgroundColor,
                    unfocusedContainerColor = inputBackgroundColor,
                    disabledContainerColor = inputBackgroundColor,
                    focusedBorderColor = primaryBlue,
                    unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Üniversite E-posta Alanı
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Enter your university email",
                fontSize = 13.sp,
                color = labelColor,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("student@yeditepe.edu.tr", color = Color.Gray, fontSize = 14.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = "Email",
                        tint = Color(0xFF555555)
                    )
                },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = inputBackgroundColor,
                    unfocusedContainerColor = inputBackgroundColor,
                    disabledContainerColor = inputBackgroundColor,
                    focusedBorderColor = primaryBlue,
                    unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Şifre Alanı
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Enter your password",
                fontSize = 13.sp,
                color = labelColor,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Password", color = Color.Gray, fontSize = 14.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Password",
                        tint = Color(0xFF555555)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = if (isPasswordVisible) "Hide password" else "Show password",
                            tint = Color(0xFF555555)
                        )
                    }
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = inputBackgroundColor,
                    unfocusedContainerColor = inputBackgroundColor,
                    disabledContainerColor = inputBackgroundColor,
                    focusedBorderColor = primaryBlue,
                    unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Kişisel Veriler Onay Kutusu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { agreePersonalData = !agreePersonalData },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = agreePersonalData,
                onCheckedChange = { agreePersonalData = it },
                colors = CheckboxDefaults.colors(checkedColor = primaryBlue)
            )
            Text(
                text = "I agree to processing of ",
                fontSize = 13.sp,
                color = Color(0xFF444444)
            )
            Text(
                text = "Personal data",
                fontSize = 13.sp,
                color = primaryBlue,
                fontWeight = FontWeight.SemiBold,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable {
                    Toast.makeText(context, "Kişisel verilerin işlenmesi sözleşmesi", Toast.LENGTH_SHORT).show()
                }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Sign Up Butonu
        Button(
            onClick = {
                if (fullName.isBlank()) {
                    Toast.makeText(context, "Lütfen adınızı ve soyadınızı girin.", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (email.isBlank() || !email.contains("@")) {
                    Toast.makeText(context, "Lütfen geçerli bir e-posta adresi girin.", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (password.length < 4) {
                    Toast.makeText(context, "Şifre en az 4 karakter olmalıdır.", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (!agreePersonalData) {
                    Toast.makeText(context, "Lütfen kişisel veri sözleşmesini onaylayın.", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                // Kullanıcıyı yerel olarak kaydet (ve izole hesap + profil veritabanına ekle)
                val created = userManager.registerUser(fullName, email, password)
                if (!created) {
                    Toast.makeText(
                        context,
                        "Bu e-posta adresi ile zaten kayıtlı bir hesap var. Lütfen giriş yapın.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@Button
                }
                Toast.makeText(context, "Kayıt başarılı! $fullName hesabınız oluşturuldu.", Toast.LENGTH_LONG).show()
                onSignUpSuccess()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
        ) {
            Text(
                text = "Sign up",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Already have an account? Sign in
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account? ",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Text(
                text = "Sign in",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlue,
                modifier = Modifier.clickable { onNavigateToSignIn() }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignUpScreenPreview() {
    ECampusTheme {
        SignUpScreen(
            onNavigateBack = {},
            onNavigateToSignIn = {},
            onSignUpSuccess = {}
        )
    }
}
