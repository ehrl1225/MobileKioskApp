package com.js.kioskapp.data

import com.js.kioskapp.shopping_list.MenuItem

/**
 * 카테고리 데이터를 담기 위한 클래스입니다.
 * @property category_name 카테고리 이름
 * @property menuItems 메뉴 아이템 데이터들
 */
data class CategoryData(
    val category_name:String,
    val menuItems:Array<MenuItemData>
){

    companion object{
        /**
         * 빈 카테고리 데이터 객체를 반환합니다.
         * @return 빈 카테고리 데이터
         */
        fun new(): CategoryData{
            return CategoryData("", emptyArray())
        }
    }

    /**
     * 메뉴아이템로 검색해 같은 메뉴 아이템 데이터를 반환합니다.
     * @param menuItem 메뉴 아이템
     * @return 메뉴 아이템과 같은 이름의 메뉴 아이템 데이터
     */
    fun menuItem2MenuItemData(menuItem: MenuItem):MenuItemData?{
        for (menuItemData in menuItems){
            if (menuItemData.name == menuItem.name){
                return menuItemData;
            }
        }
        return null;
    }
}
