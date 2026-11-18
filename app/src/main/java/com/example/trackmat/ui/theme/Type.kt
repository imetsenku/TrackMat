package com.example.trackmat.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Sys = FontFamily.Default

object TrelloText {
    val SheetTitle = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.3).sp
    )
    val BoardName = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    )
    val Section = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    )
    val ListTitle = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    )
    val CardTitle = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    )
    val Body = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    )
    val Button = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp
    )
    val Badge = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 14.sp
    )
    val Subtitle = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 17.sp
    )
    val LabelUpper = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.4.sp
    )
    val Composer = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    )
    val Caption = TextStyle(
        fontFamily = Sys,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
}

val TrelloTypography = Typography(
    headlineLarge = TrelloText.SheetTitle,
    headlineSmall = TrelloText.Section,
    titleLarge = TrelloText.BoardName,
    titleMedium = TrelloText.CardTitle,
    bodyMedium = TrelloText.Body,
    bodyLarge = TrelloText.Body,
    labelLarge = TrelloText.Button,
    labelSmall = TrelloText.Badge
)
