package com.js.kioskapp.shopping_list

import java.io.Serializable

/**
 * 옵션 값을 담는
 */
data class OptionValue(
    val option_name:String,
    val price:Int,
    val img:String,
    val isChecked:Boolean
):Serializable