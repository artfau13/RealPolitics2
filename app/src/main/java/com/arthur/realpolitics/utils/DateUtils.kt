package com.arthur.realpolitics.utils

import java.text.DateFormatSymbols

fun getMonthName(month: Int): String {
    return DateFormatSymbols().months[month]
}
