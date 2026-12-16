package com.example.deskflow.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.deskflow.R

private data class TermsSection(
    val title: String,
    val body: String
)

private val phoneTermsSections = listOf(
    TermsSection(
        title = "1. Acceptance of Terms",
        body = "By creating an account or using the DeskFlow Android app, you agree to be bound by these Terms and Conditions. If you are using the DeskFlow mobile app on behalf of a team or organization, you confirm that you have authority to accept these terms on its behalf."
    ),
    TermsSection(
        title = "2. Accounts and Security",
        body = "You are responsible for maintaining the confidentiality of your DeskFlow credentials on your mobile device and for all activity under your account. Please notify your workspace administrator immediately if you suspect unauthorized access or if your phone is lost or compromised."
    ),
    TermsSection(
        title = "3. Acceptable Use",
        body = "The DeskFlow Android app is provided for managing customer support tickets, team workflows, and internal announcements from your phone. You agree not to misuse the app, attempt unauthorized access to other workspaces, or upload unlawful or harmful content."
    ),
    TermsSection(
        title = "4. Ticket Data and Privacy",
        body = "Your organization retains full ownership of the tickets, attachments, and customer records submitted through the DeskFlow Android app. We process account and ticket information solely to deliver, maintain, and secure the mobile helpdesk service."
    ),
    TermsSection(
        title = "5. App Availability and Updates",
        body = "We work to keep the DeskFlow Android app reliable and continuously improving. Temporary maintenance or Android app updates may occur from time to time, and we aim to communicate significant changes in advance."
    ),
    TermsSection(
        title = "6. Account Suspension and Termination",
        body = "You may stop using the DeskFlow Android app at any time. We reserve the right to suspend or terminate accounts that violate these terms, compromise app security, or disrupt service for other users."
    ),
    TermsSection(
        title = "7. Limitation of Liability",
        body = "The DeskFlow Android app is provided on an as-available basis. To the extent permitted by applicable law, DeskFlow and its contributors are not liable for indirect, incidental, or consequential damages arising from your use of the mobile app."
    ),
    TermsSection(
        title = "8. Changes to These Terms",
        body = "We may update these Terms and Conditions periodically. Continued use of the DeskFlow Android app after updates take effect constitutes your acceptance of the revised terms. For questions, contact support@deskflow.app."
    )
)

/**
 * Phone-only Terms and Conditions screen adapted from the DeskFlow reference terms for Android.
 */
class TermsAndConditionsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TermsAndConditionsBody()
        }
    }
}

@Composable
fun TermsAndConditionsBody() {
    val activity = LocalActivity.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        TermsMobileHeader(onBackClick = { activity?.finish() })

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                    phoneTermsSections.forEachIndexed { index, section ->
                        Column(modifier = Modifier.padding(vertical = 14.dp)) {
                            Text(
                                text = section.title,
                                color = TextDark,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = section.body,
                                color = TextMuted,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        }
                        if (index < phoneTermsSections.lastIndex) {
                            HorizontalDivider(color = BorderLight)
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFEFF6FF),
                border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Ready to continue?",
                        color = TextDark,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Return to sign up to finish creating your DeskFlow Android account.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { activity?.finish() },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryButtonBlue,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Back to Sign Up",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TermsMobileHeader(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BrandBlueMid, BrandBlueDark)
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.92f, size.height * 0.2f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.width * 0.22f,
                center = Offset(size.width * 0.1f, size.height * 0.95f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_deskflow_headset),
                        contentDescription = "DeskFlow logo",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DeskFlow",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.clickable(onClick = onBackClick)
                ) {
                    Text(
                        text = "Close",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "Legal & Terms",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Terms and Conditions",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Please read these terms carefully before creating a DeskFlow account on your Android phone.",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Last updated: December 12, 2026",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun TermsAndConditionsPhonePreview() {
    TermsAndConditionsBody()
}
