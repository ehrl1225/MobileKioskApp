package com.js.kioskapp.data

import com.js.kioskapp.shopping_list.MenuItem
import com.js.kioskapp.shopping_list.Option
import com.js.kioskapp.shopping_list.OptionValue
import org.json.JSONArray
import org.json.JSONObject


/**
 * 메뉴랑 메뉴 옵션의 값들을 가지고 View의 상태를 저장하는 클래스입니다.
 * 액티비티들이 공유를 하지 않아도 됩니다.
 *
 * @property fileName json 파일의 주소
 * @property json json 파일을 읽은 값을 저장한 값
 * @property data json을 카테고리 데이터로 변환시킨 것들의 집합
 * @property redundantOptionNames 같이 있으면 중복이 되는 옵션 값의 이름들의 집합
 */
class DataManager {
    companion object {
        const val fileName = "json/data.json"
    }
    lateinit var json:JSONObject;
    lateinit var data: Array<CategoryData>;
    lateinit var redundantOptionNames: Array<Set<String>>

    /**
     * json 파일에서 읽은 값의 String 값을 저장하고
     * json객체를 카테고리 데이터로 변환해 data에 저장합니다.
     * @param jsonString j
     */
    fun setJson(jsonString:String){
        json = JSONObject(jsonString)
        json2category()
        json2redundantOption()
    }

    /**
     * json 파일에서 카테고리를 가져옵니다.
     * @return
     */
    fun getJsonCategories():JSONObject{
        val category = json.getJSONObject("Category")
        return category;
    }

    /**
     * json 파일의 카테고리에서 메뉴 아이템을 가져옵니다.
     * 실제로 쓰지 않습니다.
     */
    fun getJsonMenuItems(json_category_name:String):JSONArray{
        val menuItems = getJsonCategories().getJSONArray(json_category_name);
        return menuItems;
    }

    /**
     * json 파일의 옵션 값들을 가져옵니다.
     */
    fun getJsonOptionValues():JSONObject {
        return json.getJSONObject("option_data")
    }

    /**
     * json 중복 값들을 가져옵니다.
     */
    fun getJsonRedundantOptionNames():Array<Set<String>>{
        val jsonRedundantOptions = json.getJSONArray("option_redundant");
        val redundantOptionNames = ArrayList<Set<String>>()
        for (optionValuesIndex in 0..jsonRedundantOptions.length()-1){
            val jsonOptionValues = jsonRedundantOptions.getJSONArray(optionValuesIndex);
            val optionSet = HashSet<String>()
            for (optionValueIndex in 0..jsonOptionValues.length()-1){
                val option_name = jsonOptionValues.getString(optionValueIndex)
                optionSet.add(option_name);
            }
            redundantOptionNames.add(optionSet.toSet())
        }
        return redundantOptionNames.toTypedArray()
    }

    /**
     * json 중복 값을 설정합니다.
     */
    fun json2redundantOption(){
        redundantOptionNames = getJsonRedundantOptionNames()
    }

    /**
     * json 옵션 값을 가져와서 옵션 값으로 바꿉니다.
     */
    fun json2optionValue(option_value_name:String):OptionValueData{
        val jsonOptionValues = getJsonOptionValues();
        val jsonOptionValue = jsonOptionValues.getJSONObject(option_value_name)
        val option_name = option_value_name
        val price = jsonOptionValue.getInt("price")
        val img = jsonOptionValue.getString("img")
        val isChecked = false;
        val optionValueData = OptionValueData(
            option_name, price, img, isChecked
        )
        return optionValueData;
    }

    /**
     * json 옵션 값을 가져와서 옵션 데이터 값으로 바꿉니다.
     */
    fun json2optionData(jsonObject: JSONObject):OptionData{
        val option_type = jsonObject.getString("option_type")
        val json_values = jsonObject.getJSONArray("values")
        val optionValueData = ArrayList<OptionValueData>(json_values.length())
        val min_count = jsonObject.getInt("min_count")
        val max_count = jsonObject.getInt("max_count")
        for (optionValueIndex in 0..json_values.length()-1){
            val value_name = json_values.getString(optionValueIndex);
            val value = json2optionValue(value_name);
            optionValueData.add(value)
        }
        val optionData = OptionData(
            option_type, optionValueData.toTypedArray(), min_count, max_count
        )
        return optionData

    }

    /**
     * json 파일에서 가져와 메뉴 아이템 데이터로 바꿉니다.
     */
    fun json2menuItem(jsonObject: JSONObject):MenuItemData{
        val name = jsonObject.getString("name")
        val price = jsonObject.getInt("price")
        val json_options = jsonObject.getJSONArray("option")
        val options = ArrayList<OptionData>(json_options.length())
        val img = jsonObject.getString("img")

        for (optionIndex in 0..json_options.length()-1){
            val jsonOption = json_options.getJSONObject(optionIndex)
            options.add(json2optionData(jsonOption))
        }
        val menuItem = MenuItemData(
            name, price, img, options.toTypedArray(), 1
        )
        return menuItem
    }

    /**
     * json 파일에서 메뉴 아이템 데이터 여러개를 가져옵니다.
     */
    fun json2MenuItems(jsonMenuItems:JSONArray):Array<MenuItemData>{
        val menuItems = ArrayList<MenuItemData>(jsonMenuItems.length());
        for (menuItemIndex in 0..jsonMenuItems.length()-1){
            val menuItem = json2menuItem(jsonMenuItems.getJSONObject(menuItemIndex))
            menuItems.add(menuItem)
        }
        return menuItems.toTypedArray()
    }

    /**
     * json에서 값을 가져와 카테고리를 설정합니다.
     */
    fun json2category(){
        val jsonCategories = getJsonCategories();
        val categories = ArrayList<CategoryData>(3);
        for (category_name in jsonCategories.keys()){
            val name = category_name;
            val menuItems = json2MenuItems(jsonCategories.getJSONArray(name))
            val categoryData = CategoryData(
                name, menuItems
            )
            categories.add(categoryData)
        }
        data = categories.toTypedArray();
    }

    /**
     * 카테고리를 가져오고 만약 없으면 새로 만들어서 줍니다.
     * 새로 만들어서 주는 일이 발생해서는 안됩니다.
     */
    fun getCategory(category_name:String):CategoryData{
        for (i in 0..data.count()-1){
            if(data[i].category_name == category_name){
                return data[i]
            }
        }
        return CategoryData.new();
    }

    /**
     * 중복된 옵션이 있는 지 확인합니다.
     */
    fun hasRedundant(optionData: OptionData, addOptionValueData: OptionValueData):Boolean{
        for (redundant in redundantOptionNames){
            var count = 0;
            if (redundant.contains(addOptionValueData.option_name)){
                count++;
            }
            for (optionValue in optionData.optionValues){
                if (optionValue.isChecked){
                    if (redundant.contains(optionValue.option_name)){
                        count++;
                    }
                    if (count>=2){
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 옵션 값 데이터에서 옵션 값으로 바꿉니다.
     */
    fun optionValueData2optionValue(optionValueData: OptionValueData):OptionValue{
        val option_name = optionValueData.option_name;
        val price = optionValueData.price;
        val img = optionValueData.img;
        val isChecked = optionValueData.isChecked;
        val optionValue = OptionValue(
            option_name, price, img, isChecked
        )
        return optionValue;
    }

    /**
     * 옵션 데이터를 옵션으로 만들어서 반환합니다.
     */
    fun optionData2option(optionData: OptionData):Option{
        val option_type = optionData.option_type;
        val optionValues = ArrayList<OptionValue>();
        val min_count = optionData.min_count;
        val max_count = optionData.max_count;
        for (optionValueData in optionData.optionValues){
            val optionValue = optionValueData2optionValue(optionValueData)
            optionValues.add(optionValue)
        }
        val option = Option(
            option_type, optionValues.toTypedArray(), min_count, max_count
        )
        return option
    }

    /**
     * 메뉴 아이템 데이터를 메뉴 아이템으로 변경합니다.
     */
    fun menuItemData2menuItem(menuItemData: MenuItemData):MenuItem{
        val name = menuItemData.name;
        val price = menuItemData.price;
        val img = menuItemData.img;
        val options = ArrayList<Option>();
        val itemCount = menuItemData.itemCount;
        for (optionData in menuItemData.options){
            val option = optionData2option(optionData)
            options.add(option)
        }
        val menuItem = MenuItem(
            name, price, img, options.toTypedArray(), itemCount
        )
        return menuItem;
    }

    /**
     * 메뉴 아이템을 메뉴 아이템 데이터로 변환되어 반환됩니다.
     * 메뉴 아이템 데이터의 옵션 값들이 메뉴 아이템의 옵션 값으로 바뀝니다.
     * @param menuItem 메뉴 아이템
     * @return 메뉴 아이템 데이터
     */
    fun menuItem2menuItemData(menuItem: MenuItem):MenuItemData?{
        var menuItemData:MenuItemData? = null;
        for (category in data){
            val item = category.menuItem2MenuItemData(menuItem)
            if (item != null){
                item.itemCount = menuItem.itemCount;
                menuItemData = item;
                for (optionIndex in 0..menuItem.options.count()-1){
                    val option = menuItem.options[optionIndex]
                    val optionData = menuItemData.options[optionIndex]
                    for (optionValueIndex in 0..option.optionValues.count()-1){
                        val optionValue = option.optionValues[optionValueIndex]
                        val optionValueData = optionData.optionValues[optionValueIndex]
                        optionValueData.isChecked = optionValue.isChecked
                    }
                }
            }
        }
        return menuItemData;
    }

}