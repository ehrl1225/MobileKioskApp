package com.js.kioskapp.data

/**
 *
 */
data class OptionValueData(
    val option_name:String,
    val price:Int,
    val img:String,
    var isChecked:Boolean
) {
    fun toggle(){
        isChecked = !isChecked;
    }

    fun getPriceText():String{
        return price.toString() + "원"
    }

    fun setNotChecked(){
        if (isChecked){
            isChecked = false;
        }
    }

}