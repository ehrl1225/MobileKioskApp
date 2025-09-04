package com.js.kioskapp.shopping_list

import java.io.Serializable

/**
 * 어떻게 나눠 결제할지를 담은 열거형 데이터입니다.
 */
enum class SplitPayMethod{
    PayByOne,
    PayByMenu,
    PayBySplit
}


/**
 * 장바구니 아이템들을 가지고 있으며 일부 View의 상태 값을 가지고 있습니다.
 * 액티비티간 공유를 해야하기에 Serializable을 상속해서 putExtra로 주고 받아야 합니다.
 *
 * @author ehrl1234
 * @property name putExtra 할때 사용할 태그명을 저장합니다.
 *
 * getSerializableExtra 할때 shoppingList 변수가 초기화가 되지 않을 예정이므로 static 변수로 태그를 사용합니다.
 * @property menuItems 메뉴를 저장합니다.
 * @property paidMoney 결제한 금액의 총 합
 * @property paidPersonCount 결제한 사람 수
 * @property splitPeopleCount_ 결제할 사람 수
 * @property splitPayMethod 결제 방식을 저장합니다.
 * @property splitMenuCount_ 메뉴 결제할 개수
 * @property splitMenuIndex 결제할 메뉴 index 값입니다.(결제하지 않은 메뉴들 중에서)
 * @property isDone 결제가 완료되어 메인 액티비티로 이동해야하는지 여부를 정합니다.
 * @property eatInside_ 매장에서 먹는지 테이크 아웃 하는지 저장합니다.
 * @property paidMenuCounts 결제한 메뉴 개수를 저장합니다.
 */

class ShoppingList:Serializable {
    /**
     * putExtra 할 때 이름을 가져올 때 shoppingList를 생성 못한 경우가 있기 때문에 static 변수로 이름을 저장함
     * 주문 번호는 장바구니 객체가 나중에 사라지게 만들 수도 있어서 혹시다 해서 static 변수로 저장을 했지만
     * 쓸데는 없었던거 같다.
     */
    companion object{
        const val name = "ShoppingList"
        var orderId = 0;
    }

    val menuItems = ArrayList<MenuItem>()
    var paidMoney = 0;
    var paidPersonCount = 0;
    var splitPeopleCount_ = 2;
    var splitPayMethod = SplitPayMethod.PayByOne
    var splitMenuCount_ = 1;
    var splitMenuIndex = 0;
    var isDone = false;
    var eatInside_ = true;
    val paidMenuCounts = ArrayList<Int>();

    /**
     * 매장에서 먹는지 테이크아웃하는지 저장합니다.
     */
    fun setEatInside(eat:Boolean){
        eatInside_ = eat;
    }

    /**
     * 메뉴 아이템을 반환합니다.
     * @return 메뉴 아이템 배열
     */
    fun getMenuItems():Array<MenuItem>{
        return menuItems.toTypedArray()
    }

    /**
     * 메뉴 아이템을 넣습니다.
     * @param menuItem 메뉴 아이템
     */
    fun addMenuItem(menuItem: MenuItem){
        val sameMenuItem = getSameMenuItem(menuItem);
        if (sameMenuItem != null){
            sameMenuItem.itemCount += menuItem.itemCount;
        }else{
            menuItems.add(menuItem);
            paidMenuCounts.add(0);
        }
    }

    /**
     * 같은 메뉴 아이템이 있는지 확인한다.
     */
    fun getSameMenuItem(menuItem: MenuItem):MenuItem?{
        for (mi in menuItems){
            if (mi.equalTo(menuItem)){
                return mi
            }
        }
        return null;
    }

    /**
     * 메뉴 아이템을 제거합니다.
     * @param menuItem 메뉴 아이템
     */
    fun deleteMenuItem(menuItem: MenuItem){
        menuItems.remove(menuItem);
    }

    /**
     * 메뉴 아이템의 index 값을 반환합니다.
     * @param menuItem 메뉴 아이템
     * @return index
     */
    fun indexOf(menuItem: MenuItem):Int{
        menuItems.forEachIndexed{
            index, item ->
            if (menuItem === item){
                return index
            }
        }
        return -1;
    }

    /**
     * 모든 메뉴 아이템들의 가격을 합친 값을 반환합니다.
     * @return 모든 메뉴 아이템의 가격을 합친 값
     */
    fun getTotalPrice():Int{
        var total = 0;
        for (menuItem in menuItems){
            total += menuItem.getPrice()
        }
        return total
    }

    /**
     * 총액을 문자열로 표사힙니다.
     * @return 총액을 담은 문자열
     */
    fun getTotalString():String{
        return "총액 : ${getTotalPrice()}원";
    }

    /**
     * 메뉴 아이템의 인덱스 값을 반환하고 메뉴 아이템을 제거합니다.
     * @param menuItem
     * @return
     */
    fun popIndexOf(menuItem: MenuItem):Int{
        val index = indexOf(menuItem);
        menuItems.removeAt(index);
        paidMenuCounts.removeAt(index);
        return index;
    }

    /**
     * 메뉴 아이템을 넣습니다.
     * @param menuItem
     * @param index
     */
    fun insert(menuItem: MenuItem, index:Int){
        menuItems.add(index, menuItem)
        paidMenuCounts.add(index, 0)
    }

    /**
     * 메뉴 아이템을 다 지우고
     * 더치 페이 설정도 다 초기화 합니다.
     */
    fun clearAll(){
        menuItems.removeAll(menuItems)
        resetSplitPay()
    }

    /**
     * 결제가 종료되었는지를 알려줍니다.
     * @return
     */
    fun isPurchaseDone():Boolean{
        if (paidMoney == getTotalPrice()){
            return true
        }else{
            return false
        }
    }

    /**
     * 결제한 명수를 표시하기 위한 문자열입니다.
     * @return
     */
    fun splitPeopleRemainString():String{
        return "${splitPeopleCount_}명 중 ${paidPersonCount}명 결제함";
    }

    /**
     * 결제가 조금이라도 진행됬는지 표시합니다.
     * @return
     */
    fun purchaseStarted():Boolean{
        if (paidMoney > 0){
            return true;
        }else{
            return false
        }
    }

    /**
     * 결제할 돈을 반환합니다.
     *
     * 항상 금액이 사람 수에 나눠 떨어지는건 아니라서 첫 사람이 나머지 돈까지 같이 내게 만들었다.
     * @return
     */
    fun splitMoney():Int{
        val total_money = getTotalPrice()
        if (paidPersonCount == 0){
            return total_money/splitPeopleCount_ + (total_money%splitPeopleCount_)
        }else{
            return total_money/splitPeopleCount_
        }
    }

    /**
     * 결제한 돈을 추가합니다.
     * @param amount
     */
    fun pay(amount:Int){
        paidMoney += amount
    }

    /**
     * 메뉴를 계산합니다.
     */
    fun purchaseMenu(){
        paidMenuCounts[splitMenuIndex]+=splitMenuCount_;
        if (splitMenuIndex > 0){
            splitMenuIndex--
        }
    }

    /**
     * 더치 페이 설정을 초기화합니다.
     */
    fun resetSplitPay(){
        splitPayMethod = SplitPayMethod.PayByOne
        paidMoney = 0;
        paidPersonCount = 0;
        splitPeopleCount_ = 2;
        splitMenuIndex = 0;
        resetPaidMenuCounts()
        splitMenuCount_ = 1
    }

    /**
     * 결제한 메뉴 개수를 초기화 합니다.
     */
    fun resetPaidMenuCounts(){
        for (index in 0..menuItems.count()-1){
            paidMenuCounts[index]=0;
        }
    }

    /**
     * 결제하지 않은 메뉴아이템을 가져옵니다.
     * @param index
     * @return
     */
    fun getNotPaidMenuItem(index:Int):MenuItem?{
        var i = 0;
        if (getMenuCount() == getPaidMenuCount()){
            return null
        }
        for (menuItemIndex in 0..menuItems.count()-1){
            val menuItem = menuItems[menuItemIndex];
            if (paidMenuCounts[menuItemIndex] != menuItem.itemCount){
                if (i == index){
                    return menuItem
                }else{
                    i++;
                }
            }
        }
        return null
    }

    /**
     * 현재 선택된 메뉴 아이템을 가져옵니다.
     * @return
     */
    fun getCurrentPayMenu():MenuItem?{
        return getNotPaidMenuItem(splitMenuIndex)
    }

    /**
     * 결제할 금액을 가져옵니다.
     * @return
     */
    fun getCurrentPrice():Int{
        val price = when (splitPayMethod){
            SplitPayMethod.PayByOne -> getTotalPrice()
            SplitPayMethod.PayByMenu -> getMenuPrice()
            SplitPayMethod.PayBySplit -> splitMoney()
        }
        return price
    }

    /**
     * 총액 문자열로 표시합니다.
     * @return
     */
    fun getCurrentPriceString():String{
        return "총액 : ${getCurrentPrice()}원"
    }

    /**
     * 1인당 금액을 문자열로 표시합니다.
     */
    fun getSplitPayString():String{
        return "1인당 ${splitMoney()}원";
    }

    /**
     * 현재 결제해야할 금액을 결제합니다.
     */
    fun payCurrentPrice(){
        pay(getCurrentPrice())
    }

    /**
     * 현재 선택된 메뉴를 결제합니다.
     */
    fun purchaseCurrentMenu(){
        val current_menu = getCurrentPayMenu()
        if (current_menu != null){
            purchaseMenu()
        }
    }

    /**
     * 메뉴 아이템 인덱스를 높입니다.
     */
    fun increaseSplitMenuIndex(){
        val menuItem = getNotPaidMenuItem(splitMenuIndex+1)
        if (menuItem != null){
            splitMenuIndex++;
        }
    }

    /**
     * 메뉴 아이템 인덱스를 낮춥니다.
     */
    fun decreaseSplitMenuIndex(){
        if (splitMenuIndex>0){
            splitMenuIndex--
        }
    }

    /**
     * 메뉴 아이템이 비어있는지 확인합니다.
     * @return
     */
    fun isEmpty():Boolean{
        return menuItems.isEmpty()
    }

    /**
     * 주문 번호를 반환합니다.
     */
    fun orderIdString():String{
        return "${orderId++}번";
    }

    /**
     * 몇 명이서 나눠 결제할 지 정합니다.
     */
    fun setSplitPeopleCount(num:Int){
        splitPeopleCount_ = num;
    }

    /**
     * 메뉴 몇개 결제 했는지 문자열로 반환한다.
     */
    fun splitPayMenusString():String{
        return "${getMenuCount()}개 중 ${getPaidMenuCount()}개 결제함";
    }

    /**
     * 메뉴 개수를 문자열로 반환한다.
     */
    fun splitPayMenuString():String{
        return "${splitMenuCount_}개";
    }

    /**
     * 메뉴 총 개수를 가져온다.
     */
    fun getMenuCount():Int{
        var total = 0
        for (menu in menuItems){
            total += menu.itemCount;
        }
        return total;
    }

    /**
     * 결제한 메뉴 개수를 반환한다.
     */
    fun getPaidMenuCount():Int{
        var total = 0;
        for (num in paidMenuCounts){
            total +=num;
        }
        return total;
    }

    /**
     * 메뉴의 남은 개수를 반환한다.
     */
    fun getRemainMenuCount():Int{
        val itemCount = menuItems[splitMenuIndex].itemCount;
        val paidMenuCount = paidMenuCounts[splitMenuIndex];
        return itemCount - paidMenuCount
    }

    /**
     * 결제할 메뉴 가격을 가져온다.
     */
    fun getMenuPrice():Int{
        val menuItemSinglePrice = menuItems[splitMenuIndex].getSinglePrice();
        return menuItemSinglePrice * splitMenuCount_;
    }

    /**
     * 결제할 메뉴 개수를 정합니다.
     */
    fun setSplitMenuCount(num:Int){
        splitMenuCount_ = num;
    }

}