package ru.berdsk.transport

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * App color theme. Several themes animate accent / background for visual polish.
 * Christmas theme adds a non-interactive snowfall overlay.
 */
enum class AppThemeId(val title: String, val subtitle: String) {
    SYSTEM("Как в системе", "Следует светлой/тёмной теме устройства"),
    DARK_MINT("Тёмная", "Классическая тёмная тема"),
    LIGHT_SNOW("Светлая", "Светлая дневная тема"),
    AURORA("Фиолетовая", "Плавное переливание акцентного цвета"),
    EMBER("Оранжевая", "Тёплый акцент с мягким переливанием"),
    OCEAN("Аква", "Плавная пульсация синего акцента"),
    SAKURA("Розовая", "Нежное дыхание розового акцента"),
    CHRISTMAS("Ночь перед рождеством", "Падающий снег на тёмном фоне")
}
