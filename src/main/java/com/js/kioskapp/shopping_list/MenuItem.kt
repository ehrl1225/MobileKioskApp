package com.js.kioskapp.shopping_list

import java.io.Serializable

/**
 * 장바구니 객체에 들어갈 메뉴 아이템입니다.
 */
data class MenuItem(
    val name:String,
    val price_: Int,
    val img:String,
    val options:Array<Option>,
    var itemCount:Int
):Serializable{

    fun getName_():String{
        return "${getTemperatureString()} ${name}"
    }

    fun getPriceText():String{
        return getPrice().toString() + "원";
    }

    fun getSinglePrice():Int{
        var total = price_;
        for (option in options){
            total += option.getPrice();
        }
        return total;
    }

    fun getPrice():Int{
        var total = price_;
        for (option in options){
            total += option.getPrice()
        }
        return total*itemCount
    }

    fun getCheckedOptionCount():Int{
        var count = 0;
        for (option in options){
            count += option.getCheckedOptionCount()
        }
        return count
    }

    fun getCheckedOptionCountString():String{
        return "선택한 옵션 개수 : ${getCheckedOptionCount()}개";
    }

    fun getItemCountString():String{
        return "${itemCount} 개";
    }

    fun hasTemperature():Boolean{
        for (option in options){
            if (option.option_type == "온도"){
                return true;
            }
        }
        return false;
    }

    fun getTemperatureString():String{
        for (option in options){
            if (option.option_type == "온도"){
                for (optionValue in option.optionValues){
                    if (optionValue.isChecked){
                        if (optionValue.option_name == "Hot"){
                            return "(따뜻한)"
                        }else if (optionValue.option_name == "Iced"){
                            return "(아이스)"
                        }
                    }
                }
                break
            }
        }

        return ""
    }

    fun getOptionString():String{
        var optionString = ""
        for (option in options){
            if (option.getCheckedOptionCount()>0){
                optionString += "${option.getOptionValueString()}\n"
            }
        }
        return optionString
    }

    fun setCount(num:Int){
        itemCount = num;
    }

    fun equalTo(menuItem: MenuItem):Boolean{
        if (name != menuItem.name){
            return false;
        }
        if (options.count() != menuItem.options.count()){
            return false;
        }
        for (optionIndex in 0..options.count()-1){
            if (!options[optionIndex].equalTo(menuItem.options[optionIndex])){
                return false;
            }
        }
        return true;

    }
}