package com.example.mastermartiniaprende.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mastermartiniaprende.R

@Composable
fun MarcaMasterMartini(
    modifier: Modifier = Modifier,
    grande: Boolean = false
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(if (grande) 28.dp else 20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
            shadowElevation = if (grande) 6.dp else 2.dp
        ) {
            Box(
                modifier = Modifier.padding(
                    horizontal = if (grande) 18.dp else 10.dp,
                    vertical = if (grande) 12.dp else 6.dp
                ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_master_martini),
                    contentDescription = "Logo de Master Martini",
                    modifier = Modifier.width(if (grande) 224.dp else 132.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }

        if (grande) {
            Text(
                text = "APRENDE · EMPRENDE · CRECE",
                modifier = Modifier.padding(top = 9.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
