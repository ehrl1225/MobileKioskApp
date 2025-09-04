package com.js.kioskapp.data


/**
 * 이스터 에그 데이터를 저장하기 위한 용도입니다.
 * 메뉴 액티비티에 넣었습니다.
 *
 * @property menu_item_name 현재 어느 메뉴인지 저장한다.
 * @property pressedCount 얼마나 눌렀는지 저장한다.
 */
class EasterEgg {
    var menu_item_name = ""
    var pressedCount = 0;

    /**
     * 아메리카노인지 확인하기 위해서 필요하다.
     * @param name 메뉴 이름
     */
    fun setMenuItemName(name:String){
        menu_item_name = name;
    }

    /**
     *  아메리카노이고 Hot이나 Iced를 안눌리면서도 계속 눌러 10번 눌렀는지 여부를 알려준다.
     *  @param option_value_name 옵션 값
     *  @return true, false 값을 반환한다.
     */
    fun pressed(option_value_name:String):Boolean{
        if (menu_item_name != "아메리카노"){
            pressedCount = 0
            return false
        }
        if (option_value_name == "Hot" || option_value_name == "Iced"){
            pressedCount++;
            if(pressedCount==10){
                return true
            }
        }else{
            pressedCount = 0
        }
        return false;
    }

    /**
     * 누른 횟수를 초기화한다.
     */
    fun reset(){
        pressedCount = 0
    }
}