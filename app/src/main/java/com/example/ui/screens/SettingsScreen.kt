package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Cinema3DQuality
import com.example.data.local.UserProfile
import com.example.ui.components.UserAvatarImage
import com.example.ui.components.ambientOrangeGlow
import com.example.ui.components.liquidGlass
import com.example.ui.theme.CartoonAmberLight
import com.example.ui.theme.CartoonBorder
import com.example.ui.theme.CartoonDarkBg
import com.example.ui.theme.CartoonGold
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonOrangeDark
import com.example.ui.theme.CartoonSurfaceVariant
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.theme.CartoonTextSecondary
import com.example.ui.util.AppLanguage
import com.example.ui.util.AppStrings

const val INSTAGRAM_URL = "https://www.instagram.com/januaradhin?stkn=aWg0Y3lxMWNsbnFz"
const val TIKTOK_URL = "https://www.tiktok.com/@janumengakuwni"
const val DONATION_URL = "https://januplatforms.netlify.app/donasi"
private const val ADGUARD_PRIVATE_DNS_HOSTNAME = "dns.adguard-dns.com"

@Composable
fun SettingsScreen(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    cinema3DQuality: Cinema3DQuality,
    onCinema3DQualitySelected: (Cinema3DQuality) -> Unit,
    userProfile: UserProfile,
    onEditProfileClick: () -> Unit,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }

    fun copyAdGuardDnsHostname() {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        if (clipboard == null) {
            Toast.makeText(context, "Clipboard tidak tersedia.", Toast.LENGTH_SHORT).show()
            return
        }
        clipboard.setPrimaryClip(
            ClipData.newPlainText("Private DNS hostname", ADGUARD_PRIVATE_DNS_HOSTNAME)
        )
        Toast.makeText(context, "Hostname DNS AdGuard disalin.", Toast.LENGTH_SHORT).show()
    }

    fun openPrivateDnsSettings() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            Toast.makeText(context, "Private DNS memerlukan Android 9 atau lebih baru.", Toast.LENGTH_LONG).show()
            return
        }

        try {
            context.startActivity(Intent("android.settings.PRIVATE_DNS_SETTINGS"))
        } catch (error: ActivityNotFoundException) {
            Toast.makeText(context, "Pengaturan Private DNS tidak tersedia di perangkat ini.", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CartoonDarkBg)
            .ambientOrangeGlow()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header
        Text(
            text = strings.settings,
            color = CartoonTextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black
        )

        // User Profile Card with Edit Action
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(24.dp), interactive = false)
                .testTag("settings_profile_card"),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, CartoonBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    UserAvatarImage(
                        avatarType = userProfile.avatarType,
                        customAvatarPath = userProfile.customAvatarPath,
                        size = 54.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = userProfile.name,
                            color = CartoonTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Profil Cartoon+",
                            color = CartoonAmberLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Edit Profile Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CartoonOrange.copy(alpha = 0.15f))
                        .border(1.dp, CartoonOrange.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .clickable { onEditProfileClick() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("button_edit_profile"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = CartoonOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = strings.editProfile,
                            color = CartoonOrange,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Language Switcher Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(24.dp), interactive = false)
                .testTag("settings_language_card"),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, CartoonBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CartoonOrange.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Language",
                            tint = CartoonOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = strings.languageSection,
                        color = CartoonTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val isSelected = currentLanguage == lang
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) CartoonOrange else CartoonSurfaceVariant
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) CartoonOrange else CartoonBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onLanguageSelected(lang) }
                                .padding(vertical = 12.dp, horizontal = 12.dp)
                                .testTag("language_option_${lang.code}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.Black,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = lang.title,
                                    color = if (isSelected) Color.Black else CartoonTextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(24.dp), interactive = false)
                .testTag("settings_cinema_quality_card"),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CartoonBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CartoonOrange.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Movie,
                            contentDescription = null,
                            tint = CartoonOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = strings.cinema3dQualitySection,
                        color = CartoonTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = strings.cinema3dQualityDescription,
                    color = CartoonTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Cinema3DQuality.entries.forEach { quality ->
                        val isSelected = quality == cinema3DQuality
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) CartoonOrange else CartoonSurfaceVariant)
                                .border(
                                    1.dp,
                                    if (isSelected) CartoonOrange else CartoonBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onCinema3DQualitySelected(quality) }
                                .padding(vertical = 12.dp, horizontal = 8.dp)
                                .testTag("settings_cinema_quality_${quality.storageKey}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = quality.name.lowercase().replaceFirstChar { it.uppercase() },
                                color = if (isSelected) Color.Black else CartoonTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Text(
                    text = when (cinema3DQuality) {
                        Cinema3DQuality.LOW -> strings.cinema3dQualityLowDescription
                        Cinema3DQuality.MEDIUM -> strings.cinema3dQualityMediumDescription
                        Cinema3DQuality.HIGH -> strings.cinema3dQualityHighDescription
                    },
                    color = CartoonTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(24.dp), interactive = false)
                .testTag("settings_private_dns_card"),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CartoonBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CartoonOrange.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = "Private DNS",
                            tint = CartoonOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "DNS AdGuard",
                        color = CartoonTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Hostname ini memblokir banyak iklan dan pelacak. Pengaturan Private DNS berlaku untuk seluruh perangkat dan harus diaktifkan dari Android.",
                    color = CartoonTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )

                Text(
                    text = ADGUARD_PRIVATE_DNS_HOSTNAME,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CartoonSurfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("settings_private_dns_hostname"),
                    color = CartoonAmberLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedButton(
                    onClick = { copyAdGuardDnsHostname() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("button_copy_private_dns_hostname")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Salin hostname DNS")
                }

                OutlinedButton(
                    onClick = { openPrivateDnsSettings() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("button_open_private_dns_settings")
                ) {
                    Text("Buka pengaturan Private DNS")
                }

                Text(
                    text = "Di pengaturan, pilih Nama host penyedia DNS Pribadi, tempel hostname di atas, lalu simpan.",
                    color = CartoonTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        // Clean Developer Profile Section (Januar Adhi Nugroho)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(24.dp), interactive = false)
                .testTag("settings_developer_card"),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CartoonBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CartoonGold.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Developer",
                            tint = CartoonGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = strings.developerSection,
                        color = CartoonTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(CartoonOrange, CartoonOrangeDark)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "JA",
                            color = Color.Black,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "@januaradhin",
                            color = CartoonOrange,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Januar Adhi Nugroho",
                            color = CartoonAmberLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Text(
                    text = "Halo! Nama ku Januar Adhi Nugroho, saat ini saya sedang menjalani masa gapyear, untuk mengisi waktu luang ini saya mengembangkan aplikasi secara otodidak! Dukung aku terus ya",
                    color = CartoonTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )

                // Simple and Elegant Social Media Buttons (Instagram & TikTok)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Instagram Button (Simple & Elegant)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CartoonSurfaceVariant)
                            .border(1.dp, CartoonBorder, RoundedCornerShape(10.dp))
                            .clickable { openUrl(INSTAGRAM_URL) }
                            .padding(horizontal = 12.dp)
                            .testTag("button_open_instagram"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_instagram),
                                contentDescription = "Instagram",
                                tint = CartoonTextPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = "Instagram",
                                color = CartoonTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // TikTok Button (Simple & Elegant)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CartoonSurfaceVariant)
                            .border(1.dp, CartoonBorder, RoundedCornerShape(10.dp))
                            .clickable { openUrl(TIKTOK_URL) }
                            .padding(horizontal = 12.dp)
                            .testTag("button_open_tiktok"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_tiktok),
                                contentDescription = "TikTok",
                                tint = CartoonTextPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = "TikTok",
                                color = CartoonTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Donation Card (Dukung Kreator)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(24.dp), interactive = false)
                .testTag("settings_donation_card"),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CartoonOrange.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CartoonOrange.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Donasi",
                            tint = CartoonOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Dukung Kreator (Donasi)",
                        color = CartoonTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Suka dengan aplikasi Cartoon+? Bantu dukung pengembangan aplikasi ini agar terus update dan bebas iklan dengan memberikan donasi terbaikmu di Traktir Kopi / Trakteer!",
                    color = CartoonTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CartoonOrange, CartoonOrangeDark)
                            )
                        )
                        .clickable { openUrl(DONATION_URL) }
                        .testTag("button_donate"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Donasi Sekarang (Traktir Kopi)",
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // About Cartoon+ (Version and Package only)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(24.dp), interactive = false),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CartoonBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CartoonOrange.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Movie,
                            contentDescription = "Cartoon+",
                            tint = CartoonOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Tentang Cartoon+",
                        color = CartoonTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.appVersion,
                        color = CartoonTextSecondary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "1.0",
                        color = CartoonTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Package",
                        color = CartoonTextSecondary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "com.januplatforms.cartoonplusapp",
                        color = CartoonOrange,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(90.dp))
    }
}
