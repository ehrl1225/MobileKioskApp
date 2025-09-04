package com.js.kioskapp.data


/**
 *
 */
data class OptionData(
    val option_type:String,
    val optionValues:Array<OptionValueData>,
    val min_count:Int,
    val max_count:Int,
){
    fun getSelectedCount():Int{
        var count = 0;
        for(optionValue in optionValues){
            if (optionValue.isChecked){
                count++;
            }
        }
        return count
    }
    fun ableToToggle(optionValue:OptionValueData):Boolean{
        return if (optionValue.isChecked==false && getSelectedCount() < max_count){
            true;
        }else if (optionValue.isChecked == true){
            true;
        }else{
            false
        }
    }

    fun getSelectedOptionValueNames():Set<String>{
        val selectedNameSet = HashSet<String>();
        for (optionValue in optionValues){
            if (optionValue.isChecked){
                selectedNameSet.add(optionValue.option_name)
            }
        }
        return selectedNameSet.toSet()
    }

    fun getSelectedOptionValues():Array<OptionValueData>{
        val selectedOptionArr = ArrayList<OptionValueData>()
        for (optionValue in optionValues){
            if(optionValue.isChecked){
                selectedOptionArr.add(optionValue)
            }
        }
        return selectedOptionArr.toTypedArray()
    }


    fun clearOptionValues(){
        for (optionValue in getSelectedOptionValues()){
            optionValue.setNotChecked()
        }
    }

    fun checkOptionValueCount():Boolean{
        val count = getSelectedCount();
        return if (count in min_count..max_count){
            true;
        }else{
            false;
        }
    }

    fun getRequirementString():String{
        return "최소 ${min_count}개\n최대 ${max_count}개";
    }
}
