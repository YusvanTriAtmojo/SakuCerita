package com.yusvan.sakucerita.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.yusvan.sakucerita.data.security.PinManager
import com.yusvan.sakucerita.data.security.SecurityPreferences
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmPinScreen(
    originalPin: String,
    pinManager: PinManager,
    securityPreferences: SecurityPreferences,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var confirmPin by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Konfirmasi PIN",
                        fontWeight = FontWeight.ExtraBold
                    )
                },

                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,                
                    titleContentColor = MaterialTheme.colorScheme.onBackground                     
                )
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            AnimatedFormBackground(modifier = Modifier.fillMaxSize())
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 12.dp,
                        bottom = 32.dp
                    ),

                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary.copy(
                        alpha = 0.08f
                    )
                ) {

                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 14.dp)
                        ) {

                            Text(
                                text = "Konfirmasi PIN",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = "Masukkan kembali PIN yang sudah Anda buat untuk memastikan PIN sudah benar.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = "Konfirmasi PIN",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { newValue ->
                        if (
                            newValue.length <= 6 &&
                            newValue.all(Char::isDigit)
                        ) {
                            confirmPin = newValue
                            errorMessage = ""
                        }
                    },

                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = {
                        Text("Konfirmasi PIN")
                    },

                    placeholder = {
                        Text("Masukkan ulang PIN")
                    },

                    visualTransformation = PasswordVisualTransformation(),

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword
                    ),

                    shape = RoundedCornerShape(17.dp),
                    isError = errorMessage.isNotEmpty(),
                    enabled = !isLoading,
                    colors = OutlinedTextFieldDefaults.colors(

                        focusedBorderColor = MaterialTheme.colorScheme.primary,                
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,                         
                        errorBorderColor = MaterialTheme.colorScheme.error,                         
                        focusedLabelColor = MaterialTheme.colorScheme.primary,                       
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,                     
                        errorLabelColor = MaterialTheme.colorScheme.error,                        
                        cursorColor = MaterialTheme.colorScheme.primary,                           
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,                           
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,                           
                        errorTextColor = MaterialTheme.colorScheme.onSurface,                            
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,                           
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,                            
                        focusedContainerColor = MaterialTheme.colorScheme.surface,                            
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,                           
                        errorContainerColor = MaterialTheme.colorScheme.surface,                            
                        disabledContainerColor = MaterialTheme.colorScheme.surface     
                    )
                )

                if (errorMessage.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.error.copy(
                            alpha = 0.10f
                        )
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 12.dp
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Button(
                    onClick = {
                        if (confirmPin.length != 6) {
                            errorMessage = "Masukkan PIN sebanyak 6 digit."
                            return@Button
                        }

                        if (confirmPin != originalPin) {
                            errorMessage = "PIN tidak cocok. Silakan coba lagi."
                            confirmPin = ""
                            return@Button
                        }

                        scope.launch {
                            isLoading = true
                            try {
                                pinManager.createPin(originalPin)                         
                                securityPreferences.setAppLockEnabled(true)
                                onSuccess()

                            } catch (e: Exception) {
                                errorMessage = "Gagal menyimpan PIN. Silakan coba kembali."

                            } finally {
                                isLoading = false
                            }
                        }
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                    shape = RoundedCornerShape(17.dp),

                    enabled = !isLoading,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,                            
                        contentColor = MaterialTheme.colorScheme.onPrimary,                          
                        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(
                            alpha = 0.35f
                        ),
                        disabledContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {

                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Simpan PIN",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}