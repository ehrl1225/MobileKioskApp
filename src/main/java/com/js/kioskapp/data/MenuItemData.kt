package com.js.kioskapp.data

/**
 * 메뉴아이템 데이터입니다.
 * 여기서 변경될 수 있는 값은 itemCount만 있습니다.
 * @property name 메뉴 아이템의 이름
 * @property price 메뉴 아이템 기본 가격
 * @property img
 * @property options
 * @property itemCount
 */
data class MenuItemData(
    val name:String,
    val price: Int,
    val img:String,
    val options:Array<OptionData>,
    var itemCount:Int
){
    /**
     *
     */
    fun getPriceText():String{
        return price.toString() + "원";
    }

    /**
     *
     */
    fun clearOption(){
        for (op in options){
            op.clearOptionValues()
        }
    }

    /**
     *
     */
    fun checkAllOptionCount():Boolean{
        for (optionData in options){
            val result = optionData.checkOptionValueCount()
            if (!result){
                return false
            }
        }
        return true
    }

    /**
     *
     */
    fun increase(){
        itemCount++;
    }

    /**
     *
     */
    fun decrease(){
        if (itemCount>1){
            itemCount--;
        }
    }

    /**
     *
     */
    fun getItemCountString():String{
        return itemCount.toString() + " 개"
    }
}
