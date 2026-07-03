package com.example.final_sephiskveradze

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            )
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    text = "Brush Coach",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "ვერსია 1.0",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        InfoSection(
            title = "აპლიკაციის შინაარსი",
            body = "Brush Coach დაგეხმარებათ 3 წუთიანი სწორი კბილის ჩურჩულის რუტინის შესრულებაში. " +
                "აპი 6 ზონად ყოფს პირს და ვიზუალურად აჩვენებს რომელ ნაწილზე უნდა ჩურჩულოთ."
        )

        InfoSection(
            title = "ტექნოლოგიები",
            body = "• Kotlin + Jetpack Compose (UI)\n" +
                "• MVVM არქიტექტურა\n" +
                "• Room — ლოკალური ბაზა\n" +
                "• DataStore — პარამეტრები\n" +
                "• Navigation Compose — ნავიგაცია\n" +
                "• Text-to-Speech — ხმოვანი ხელმძღვანელობა\n" +
                "• კბილების დიაგრამა — ილუსტრაცია + ზონის განათება"
        )

        InfoSection(
            title = "ავტორი",
            body = "საფინალო პროექტი — Android პროგრამირების კურსი"
        )
    }
}

@Composable
private fun InfoSection(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
