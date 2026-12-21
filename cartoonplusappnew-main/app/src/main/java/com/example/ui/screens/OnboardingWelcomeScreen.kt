package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.theme.CartoonTextSecondary

// Palet iOS-inspired dengan aksen kuning hangat (hindari hitam pekat)
private val OnboardingSurfaceBg = Color(0xFF14151A)
private val OnboardingElevatedSurface = Color(0xFF1E2028)
private val OnboardingFieldSurface = Color(0xFF232630)
private val OnboardingYellowAccent = Color(0xFFFACC15)

@Composable
fun OnboardingWelcomeScreen(
    onComplete: (name: String, avatarType: String, customUri: Uri?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    // 0 = Selamat Datang, 1 = Username, 2 = Foto Profil
    var step by remember { mutableIntStateOf(0) }
    var nameInput by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    val bottomScrimGradient = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to OnboardingSurfaceBg.copy(alpha = 0.08f),
            0.28f to OnboardingSurfaceBg.copy(alpha = 0.48f),
            0.55f to OnboardingSurfaceBg.copy(alpha = 0.92f),
            1.0f to OnboardingSurfaceBg
        )
    )

    fun goToNextStep() {
        focusManager.clearFocus()
        if (step < 2) {
            step += 1
        }
    }

    fun goToPrevStep() {
        focusManager.clearFocus()
        if (step > 0) {
            step -= 1
        }
    }

    fun submitOnboarding() {
        focusManager.clearFocus()
        val finalName = nameInput.trim().ifEmpty { "Cartoon Fan" }
        val avatarType = if (selectedImageUri != null) "custom" else "fox"
        onComplete(finalName, avatarType, selectedImageUri)
    }

    // Jika sedang di step 1 atau 2, tombol Back sistem kembali ke step sebelumnya
    BackHandler(enabled = step > 0) {
        goToPrevStep()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OnboardingSurfaceBg)
            .testTag("onboarding_welcome_screen")
    ) {
        // 1. Background PNG kolase poster
        Image(
            painter = painterResource(id = R.drawable.background_onb),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.8f,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Gradasi gelap ke bawah agar teks & kontrol di bawah jelas terbaca
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bottomScrimGradient)
        )

        // 3. Konten di bagian bawah
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            // Indikator langkah kecil di atas konten bawah
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                repeat(3) { index ->
                    val isActive = index == step
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .size(width = if (isActive) 24.dp else 8.dp, height = 6.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                if (isActive) OnboardingYellowAccent
                                else CartoonTextSecondary.copy(alpha = 0.35f)
                            )
                    )
                }
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "onboarding_step_transition",
                modifier = Modifier.fillMaxWidth()
            ) { currentStep ->
                when (currentStep) {
                    // STEP 0: Teks Selamat Datang + Tombol Lanjutkan
                    0 -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Selamat Datang di Cartoon+",
                                color = CartoonTextPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.4).sp,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Nonton ribuan kartun, anime & film favoritmu gratis tanpa gangguan!",
                                color = CartoonTextSecondary,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { goToNextStep() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OnboardingYellowAccent,
                                    contentColor = OnboardingSurfaceBg
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("onboarding_continue_button")
                            ) {
                                Text(
                                    text = "Lanjutkan",
                                    color = OnboardingSurfaceBg,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = OnboardingSurfaceBg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // STEP 1: Isi Username + Tombol Lanjut
                    1 -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconButton(
                                    onClick = { goToPrevStep() },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Kembali",
                                        tint = CartoonTextPrimary
                                    )
                                }
                                Text(
                                    text = "Siapa nama kamu?",
                                    color = CartoonTextPrimary,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = "Tulis username atau panggilanmu untuk profil di Cartoon+.",
                                color = CartoonTextSecondary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            TextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                placeholder = { Text("Contoh: Jaguar", color = CartoonTextSecondary) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = OnboardingFieldSurface,
                                    unfocusedContainerColor = OnboardingFieldSurface,
                                    focusedTextColor = CartoonTextPrimary,
                                    unfocusedTextColor = CartoonTextPrimary,
                                    cursorColor = OnboardingYellowAccent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(onNext = { goToNextStep() }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_name_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { goToNextStep() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OnboardingYellowAccent,
                                    contentColor = OnboardingSurfaceBg
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("onboarding_next_button")
                            ) {
                                Text(
                                    text = "Lanjut",
                                    color = OnboardingSurfaceBg,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = OnboardingSurfaceBg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // STEP 2: Gambar Profil + Tombol Mulai
                    else -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconButton(
                                    onClick = { goToPrevStep() },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Kembali",
                                        tint = CartoonTextPrimary
                                    )
                                }
                                Text(
                                    text = "Pilih Foto Profil",
                                    color = CartoonTextPrimary,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(OnboardingElevatedSurface)
                                    .border(2.dp, OnboardingYellowAccent, CircleShape)
                                    .clickable {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .testTag("onboarding_avatar_picker"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selectedImageUri != null) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(selectedImageUri)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Foto Profil",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = "Pilih Foto Profil",
                                        tint = OnboardingYellowAccent,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(99.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = OnboardingElevatedSurface,
                                    contentColor = OnboardingYellowAccent
                                ),
                                border = BorderStroke(1.dp, OnboardingYellowAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("upload_gallery_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = if (selectedImageUri != null) "Ganti Foto dari Galeri" else "Upload Foto dari Galeri",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Button(
                                onClick = { submitOnboarding() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OnboardingYellowAccent,
                                    contentColor = OnboardingSurfaceBg
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("onboarding_start_button")
                            ) {
                                Text(
                                    text = "Mulai Nonton di Cartoon+!",
                                    color = OnboardingSurfaceBg,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = OnboardingSurfaceBg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
