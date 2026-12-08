package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OrderStatus
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusCreated
import com.example.ui.theme.StatusIroning
import com.example.ui.theme.StatusPickedUp
import com.example.ui.theme.StatusWashing
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Int): String {
  val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
  formatter.maximumFractionDigits = 0
  return formatter.format(amount).replace("Rp", "Rp ")
}

@Composable
fun StatusBadge(
  status: OrderStatus,
  modifier: Modifier = Modifier,
) {
  val (bgColor, textColor) = when (status) {
    OrderStatus.CREATED -> Color(0xFFE0F2FE) to StatusCreated
    OrderStatus.PICKED_UP -> Color(0xFFFFF7ED) to StatusPickedUp
    OrderStatus.WASHING -> Color(0xFFE0F2FE) to StatusWashing
    OrderStatus.IRONING -> Color(0xFFF3E8FF) to StatusIroning
    OrderStatus.DELIVERED -> Color(0xFFDCFCE7) to StatusCompleted
  }

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(bgColor)
      .padding(horizontal = 10.dp, vertical = 4.dp)
      .testTag("status_badge_${status.name.lowercase()}")
  ) {
    Text(
      text = status.title,
      color = textColor,
      fontSize = 12.sp,
      fontWeight = FontWeight.SemiBold,
    )
  }
}
