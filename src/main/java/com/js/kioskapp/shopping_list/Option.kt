package com.js.kioskapp.shopping_list

import java.io.Serializable

/**
 *
 */
data class Option(
    val option_type:String,
    val optionValues:Array<OptionValue>,
    val min_count:Int,
    val max_count:Int
):Serializable{


    fun getPrice():Int{
        var total = 0;
        for (optionValue in optionValues){
            if (optionValue.isChecked){
                total += optionValue.price;
            }
        }
        return total
    }

    fun getCheckedOptionCount():Int{
        var count = 0;
        for (optionValue in optionValues){
            if (optionValue.isChecked){
                count++;
            }
        }
        return count;
    }

    fun getRequirementString():String{
        return "최소 ${min_count}개\n최대 ${max_count}개";
    }


    fun getOptionValueString():String{
        var optionValuesString = ""
        var count = 0
        for (optionValue in optionValues){
            if (optionValue.isChecked){
                optionValuesString += "${optionValue.option_name},"
                count++;
            }
        }
        if (count == 0){
            return ""
        }else{
            optionValuesString = optionValuesString.substring(0,optionValuesString.length-1)
            return "${option_type} : ${optionValuesString}";
        }

    }

    fun equalTo(option: Option):Boolean{
        if (option.option_type != option_type){
            return false;
        }
        if (option.optionValues.count() != optionValues.count()){
            return false;
        }
        for (optionValueIndex in 0..optionValues.count()-1){
            if (option.optionValues[optionValueIndex].option_name != optionValues[optionValueIndex].option_name){
                return false;
            }
            if (option.optionValues[optionValueIndex].isChecked != optionValues[optionValueIndex].isChecked){
                return false;
            }
        }
        return true;
    }

}