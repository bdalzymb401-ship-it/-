package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.ui.graphics.vector.ImageVector

fun resolveBuilderIcon(key: String): ImageVector = when (key.uppercase()) {
    "HOME" -> Icons.Rounded.Home
    "COFFEE" -> Icons.Rounded.LocalCafe
    "FITNESS" -> Icons.Rounded.FitnessCenter
    "SHOPPING" -> Icons.Rounded.ShoppingBag
    "BOLT" -> Icons.Rounded.Bolt
    "HEART" -> Icons.Rounded.Favorite
    "PERSON" -> Icons.Rounded.Person
    "SETTINGS" -> Icons.Rounded.Settings
    "CHECK" -> Icons.Rounded.CheckCircle
    "ANALYTICS" -> Icons.Rounded.Insights
    "BOOKMARK" -> Icons.Rounded.Bookmark
    "NOTIFICATION" -> Icons.Rounded.Notifications
    "SEARCH" -> Icons.Rounded.Search
    "SPARK" -> Icons.Rounded.AutoAwesome
    "CODE" -> Icons.Rounded.Code
    else -> Icons.Rounded.Star
}
