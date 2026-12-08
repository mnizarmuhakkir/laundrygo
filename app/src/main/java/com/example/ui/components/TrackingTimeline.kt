package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.DryCleaning
import androidx.compose.material.icons.filled.Iron
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OrderStatus
import com.example.ui.theme.LaundryBluePrimary

@Composable
fun TrackingTimeline(
  currentStatus: OrderStatus,
  modifier: Modifier = Modifier,
) {
  val allStatuses = OrderStatus.values()

  Column(modifier = modifier.fillMaxWidth()) {
    allStatuses.forEachIndexed { index, status ->
      val isCompleted = status.stepNumber < currentStatus.stepNumber
      val isCurrent = status.stepNumber == currentStatus.stepNumber
      val isLast = index == allStatuses.size - 1

      val icon = getStatusIcon(status)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("timeline_step_${status.name.lowercase()}"),
        verticalAlignment = Alignment.Top,
      ) {
        // Timeline indicator column (Icon circle + connecting vertical line)
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.width(44.dp)
        ) {
          val circleBg by animateColorAsState(
            targetValue = when {
              isCompleted -> Color(0xFF16A34A)
              isCurrent -> LaundryBluePrimary
              else -> Color(0xFFE2E8F0)
            },
            label = "circleBg"
          )
          val iconColor = when {
            isCompleted || isCurrent -> Color.White
            else -> Color(0xFF94A3B8)
          }

          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(circleBg)
              .border(
                width = if (isCurrent) 2.dp else 0.dp,
                color = if (isCurrent) LaundryBluePrimary.copy(alpha = 0.3f) else Color.Transparent,
                shape = CircleShape
              ),
            contentAlignment = Alignment.Center,
          ) {
            if (isCompleted) {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selesai",
                tint = iconColor,
                modifier = Modifier.size(20.dp),
              )
            } else {
              Icon(
                imageVector = icon,
                contentDescription = status.title,
                tint = iconColor,
                modifier = Modifier.size(20.dp),
              )
            }
          }

          if (!isLast) {
            val lineColor by animateColorAsState(
              targetValue = if (isCompleted) Color(0xFF16A34A) else Color(0xFFCBD5E1),
              label = "lineColor"
            )
            Box(
              modifier = Modifier
                .width(2.5.dp)
                .height(48.dp)
                .background(lineColor)
            )
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Step details
        Column(
          modifier = Modifier
            .weight(1f)
            .padding(bottom = if (isLast) 0.dp else 24.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "${status.stepNumber}. ${status.title}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
              color = if (isCurrent) LaundryBluePrimary else if (isCompleted) MaterialTheme.colorScheme.onSurface else Color(0xFF64748B),
              fontSize = 15.sp,
            )

            if (isCurrent) {
              Spacer(modifier = Modifier.width(8.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(LaundryBluePrimary.copy(alpha = 0.12f))
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = "Saat Ini",
                  color = LaundryBluePrimary,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = status.description,
            style = MaterialTheme.typography.bodySmall,
            color = if (isCurrent || isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF94A3B8),
            lineHeight = 18.sp,
          )
        }
      }
    }
  }
}

private fun getStatusIcon(status: OrderStatus): ImageVector {
  return when (status) {
    OrderStatus.CREATED -> Icons.Default.Receipt
    OrderStatus.PICKED_UP -> Icons.Default.LocalShipping
    OrderStatus.WASHING -> Icons.Default.DryCleaning
    OrderStatus.IRONING -> Icons.Default.Iron
    OrderStatus.DELIVERED -> Icons.Default.DeliveryDining
  }
}
