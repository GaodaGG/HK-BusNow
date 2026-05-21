package com.gg.busstation.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ETACard(
    minutes: Int,
    rmk: String,
    co: String,
    modifier: Modifier = Modifier
) {
    if (minutes <= 0) {
        Text(
            text = "即将到站${rmk}${co}",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = modifier
        )
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$minutes",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(27.dp)
            )
            Text(
                text = "min",
                fontSize = 14.sp
            )
            if (rmk.isNotEmpty()) {
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = rmk,
                    fontSize = 14.sp
                )
            }
            if (co.isNotEmpty()) {
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = co,
                    fontSize = 14.sp
                )
            }
        }
    }
}
