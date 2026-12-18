package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.MeeqatUiState
import com.example.ui.components.GoldActionButton
import com.example.ui.components.MeeqatCard
import com.example.ui.components.MeeqatTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.NavyPrimaryBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SupportScreen(
    state: MeeqatUiState,
    onBack: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = state.settings.isArabic
    val context = LocalContext.current
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val faqs = listOf(
        "كيف يتم حساب مواقيت الصلاة؟" to "يعتمد التطبيق على المعادلات الفلكية الدقيقة لزاوية الشمس مع دعم تقويم أم القرى ورابطة العالم الإسلامي وغيرها.",
        "كيف أعاير بوصلة القبلة بدقة؟" to "قم بتحريك الهاتف على شكل رقم (8) بعيداً عن الأجسام المعدنية والمغناطيسات القوية.",
        "كيف أخصص فارق الدقائق للأذان؟" to "من شاشة الإعدادات والتنبيهات، استخدم أزرار (- / +) لتعديل وقت الأذان أو مدة الإقامة."
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyPrimaryBg)
    ) {
        MeeqatTopBar(
            title = if (isArabic) "الدعم الفني والمساعدة" else "Technical Support",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                MeeqatCard(goldHighlighted = true) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = GoldSoftTint,
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HeadsetMic,
                                contentDescription = "الدعم",
                                tint = GoldPrimary,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "فريق الدعم الفني - ميقات",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "نسعد بتلقي ملاحظاتكم واقتراحاتكم لتحسين التطبيق.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "الأسئلة الشائعة")
            }

            faqs.forEach { (q, a) ->
                item {
                    MeeqatCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.HelpOutline,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = q,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = a,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "إرسال رسالة دعم")
                Spacer(modifier = Modifier.height(10.dp))

                MeeqatCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            label = { Text("عنوان الملاحظة") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = SubtleBorder,
                                focusedLabelColor = GoldPrimary,
                                unfocusedLabelColor = TextSecondary,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = CardSurface,
                                unfocusedContainerColor = CardSurface
                            )
                        )
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("تفاصيل المشكلة أو الاقتراح") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = SubtleBorder,
                                focusedLabelColor = GoldPrimary,
                                unfocusedLabelColor = TextSecondary,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = CardSurface,
                                unfocusedContainerColor = CardSurface
                            )
                        )
                        GoldActionButton(
                            text = "إرسال عبر البريد الإلكتروني",
                            onClick = {
                                if (subject.isBlank() && message.isBlank()) {
                                    onNotify("يرجى كتابة عنوان أو تفاصيل الملاحظة أولاً")
                                } else {
                                    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:support@meeqat.app")
                                        putExtra(Intent.EXTRA_SUBJECT, subject.ifBlank { "دعم تطبيق ميقات" })
                                        putExtra(Intent.EXTRA_TEXT, message)
                                    }
                                    runCatching { context.startActivity(emailIntent) }
                                        .onFailure { onNotify("تم تجهيز الرسالة، يمكنك مراسلتنا عبر support@meeqat.app") }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Text(
                    text = "الإصدار 1.0 • تطبيق ميقات الإسلامي",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        }
    }
}
