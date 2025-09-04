package com.js.kioskapp

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.View.GONE
import android.view.View.OnClickListener
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.ImageView.ScaleType
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.js.kioskapp.data.DataManager
import com.js.kioskapp.data.OptionData
import android.view.ViewGroup.LayoutParams
import android.view.inputmethod.InputMethodManager
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView.VISIBLE
import android.widget.ScrollView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.text.isDigitsOnly
import androidx.core.view.forEach
import com.js.kioskapp.data.MenuItemData
import com.js.kioskapp.data.OptionValueData
import com.js.kioskapp.databinding.ActivityPurchaseBinding
import com.js.kioskapp.shopping_list.MenuItem
import com.js.kioskapp.shopping_list.ShoppingList
import com.js.kioskapp.shopping_list.SplitPayMethod
import java.io.IOException

/**
 * 결제하기 위한 액티비티다.
 *
 * @author ehrl1234
 * @property binding 뷰 바인딩을 위한 변수다.
 * @property optionLeftClickEvent 옵션 레이아웃에서 왼쪽 화살표를 눌렀을 때 이벤트다.
 * @property optionRightClickEvent 옵션 레이아웃에서 오른쪽 화살표를 눌렀을 때 이벤트다.
 * @property editOptionOkClickEvent 옵션 레이아웃에서 확인을 눌렀을 때의 이벤트다.
 * @property shoppingList 메뉴 액티비티에서 받아온 shoppingList다.
 * @property dataManager 메뉴 아이템 값과 옵션 상태 값을 가지는 변수다.
 * @property warningRefundClickEvent 경고 창의 환불 버튼을 눌렀을 때의 이벤트다.
 */
class PurchaseActivity: AppCompatActivity() {
    lateinit var binding: ActivityPurchaseBinding
    val optionLeftClickEvent = OptionLeftClickEvent()
    val optionRightClickEvent = OptionRightClickEvent()
    val editOptionOkClickEvent = EditOptionOkClickEvent()
    lateinit var shoppingList: ShoppingList
    val dataManager = DataManager()
    val warningRefundClickEvent = WarningRefundClickEvent()

    /**
     * 변수의 값들을 초기화 하거나 버튼 클릭을 설정합니다.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPurchaseBinding.inflate(layoutInflater)
        setContentView(binding.root)
        receiveShoppingList()

        setMenuItems()
        setJson()
        binding.okPurchase.setOnClickListener(PurchaseOkClickEvent())
        binding.cancelPurchase.setOnClickListener(PurchaseCancelClickEvent())

        binding.okEditOption.setOnClickListener(editOptionOkClickEvent)
        binding.cancelEditOption.setOnClickListener(EditOptionCancelClickEvent())

        binding.optionEditLeft.setOnClickListener(optionLeftClickEvent)
        binding.optionEditRight.setOnClickListener(optionRightClickEvent)

        binding.payCardBtn.setOnClickListener(PayCardClickEvent())
        binding.payCardImgBtn.setOnClickListener(PayCardClickEvent())

        binding.okPurchaseConfirm.setOnClickListener(PurchaseConfirmOkClickEvent())

        binding.cancelPayMethod.setOnClickListener(PayMethodCancelClickEvent())
        binding.cancelPurchaseConfirm.setOnClickListener(PayConfirmCancelClickEvent())

        this.onBackPressedDispatcher.addCallback(BackPressed())

        binding.splitPayRadio.setOnClickListener(SplitPayRadioClickEvent())
        binding.chooseSplitPay.setOnClickListener(ChooseSplitPayClickEvent())
        binding.changeSplitPay.setOnClickListener(ChangeSplitPayClickEvent())

        binding.okSplitPay.setOnClickListener(OkSplitPayClickEvent())
        binding.cancelSplitPay.setOnClickListener(CancelSplitPayClickEvent())

        binding.splitPayPeopleLeft.setOnClickListener(SplitPayPeopleLeftClickEvent())
        binding.splitPayPeopleRight.setOnClickListener(SplitPayPeopleRightClickEvent())

        binding.payByMenuLeft.setOnClickListener(PayByMenuLeftClickEvent())
        binding.payByMenuRight.setOnClickListener(PayByMenuRightClickEvent())

        val radio = binding.splitPayRadio
        radio.forEach {
                view ->
            view.setOnClickListener(SplitPayRadioClickEvent())
        }

        binding.refundWarning.setOnClickListener(warningRefundClickEvent)
        binding.cancelWarning.setOnClickListener(WarningCancelClickEvent())

        binding.splitPayPeopleLeftLeft.setOnClickListener(SplitPayPeopleLeftLeftClickEvent())

        binding.okOrderBtn.setOnClickListener(OrderIdOkClickEvent())

        binding.splitMenuCountLeft.setOnClickListener(SplitMenuCountLeftClickEvent())
        binding.splitMenuCountRight.setOnClickListener(SplitMenuCountRightClickEvent())
    }

    /**
     * getSerializableExtra로 shoppingList를 가져옵니다.
     */
    fun receiveShoppingList(){
        val shl = intent.getSerializableExtra(ShoppingList.name, ShoppingList::class.java)
        if (shl != null){
            shoppingList = shl
        }
    }

    /**
     * putExtra로 shoppintList를 메뉴 액티비티로 줍니다.
     */
    fun sendShoppingList(){
        intent.putExtra(ShoppingList.name, shoppingList)
    }

    /**
     * dataManager 변수의 값을 세팅합니다.
     */
    fun setJson(){
        val jsonString:String;
        try{
            jsonString = assets.open(DataManager.fileName).bufferedReader().use { it.readText() }

        }catch (e: IOException){
            e.printStackTrace()
            return
        }
        dataManager.setJson(jsonString)
    }

    /**
     * 메뉴 아이템을 표시합니다.
     */
    fun setMenuItems(){
        binding.shoppingList.removeAllViews()
        for (menuItem in shoppingList.getMenuItems()){
            val menuItemView = getMenuItemView(menuItem)
            binding.shoppingList.addView(menuItemView)
        }
        binding.purchaseTotal.text = shoppingList.getTotalString()
    }

    /**
     * 메뉴 아이템 view를 반환합니다.
     * @param menuItem 메뉴 아이템
     * @return 메뉴 아이템 view
     */
    fun getMenuItemView(menuItem: MenuItem):View{
        val layout = LinearLayout(this@PurchaseActivity)
        val info_layout = LinearLayout(this@PurchaseActivity)
        val imageView = ImageView(this@PurchaseActivity)
        val name = TextView(this@PurchaseActivity)
        val count = TextView(this@PurchaseActivity)
        val price = TextView(this@PurchaseActivity)
        val selectedOptions = TextView(this@PurchaseActivity)
        val editBtn = AppCompatButton(this@PurchaseActivity)
        val delBtn = AppCompatButton(this@PurchaseActivity)

        info_layout.orientation = LinearLayout.VERTICAL

        imageView.setImageResource(getImageResource(menuItem.img))
        imageView.layoutParams = LayoutParams(300, 300)
        imageView.scaleType = ScaleType.FIT_CENTER

        name.text = menuItem.getName_()
        price.text = menuItem.getPriceText()
        count.text = menuItem.getItemCountString()
        selectedOptions.text = menuItem.getCheckedOptionCountString()
        editBtn.text = "수정"
        editBtn.setOnClickListener(MenuItemEditClickEvent(menuItem))
        delBtn.setOnClickListener(MenuItemDeleteClickEvent(menuItem))
        delBtn.text = "X"

        layout.addView(imageView)
        info_layout.addView(name)
        info_layout.addView(price)
        info_layout.addView(selectedOptions)
        info_layout.addView(count)
        layout.addView(info_layout)
        layout.addView(editBtn)
        layout.addView(delBtn)

        return layout
    }

    /**
     * 이미지 주소 String 값을 ImageResource 값으로 반환한다.
     * @param img_url 이미지 주소 String 값
     * @return ImageResource
     */
    fun getImageResource(img_url:String):Int{
        val imageResource = resources.getIdentifier(img_url, null, packageName)
        return imageResource
    }

    /**
     * 메뉴 아이템의 옵션 값들을 싹 다 동기화시키는 함수
     * @param menuItem
     */
    fun setEditOption(menuItem: MenuItem){
        val menuItemData_ = dataManager.menuItem2menuItemData(menuItem);
        if (menuItemData_!= null){
            binding.editMenuBackground.visibility = LinearLayout.VISIBLE
            binding.editMenuLayout.visibility = LinearLayout.VISIBLE
            binding.editMenuItemCount.text = menuItem.getItemCountString()
            optionLeftClickEvent.setMenuItemData(menuItemData_)
            optionRightClickEvent.setMenuItemData(menuItemData_)
            editOptionOkClickEvent.setMenuItemData(menuItemData_)
            editOptionOkClickEvent.setMenuItem_(menuItem)

            binding.editOptions.removeAllViews()
            for (optionData in menuItemData_.options) {
                setOptionData(optionData)
            }
        }
    }

    /**
     * 옵션 데이터를 그려주는 함수
     * @param optionData
     */
    fun setOptionData(optionData: OptionData){
        val option_type_view2 = TextView(this@PurchaseActivity)
        option_type_view2.text = optionData.option_type;
        option_type_view2.textSize = 30.0F
        option_type_view2.gravity = Gravity.CENTER
        option_type_view2.setTextColor(Color.BLACK)

        val requirementView = TextView(this@PurchaseActivity)
        requirementView.text = optionData.getRequirementString()
        requirementView.gravity = Gravity.CENTER
        requirementView.setTextColor(Color.BLACK)

        val optionValuesScroll2 = HorizontalScrollView(this@PurchaseActivity)
        val optionValueLayout2 = LinearLayout(this@PurchaseActivity)
        optionValueLayout2.layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT,
            LayoutParams.MATCH_PARENT)
        optionValueLayout2.orientation = LinearLayout.HORIZONTAL
        optionValuesScroll2.addView(optionValueLayout2)

        for (optionValue in optionData.optionValues){
            val optionValueView = getOptionValueView(optionData, optionValue);
            optionValueLayout2.addView(optionValueView)
        }
        binding.editOptions.addView(option_type_view2)
        binding.editOptions.addView(requirementView)
        binding.editOptions.addView(optionValuesScroll2)

    }

    /**
     * option value 값의 view를 만드는 함수
     * @param optionData
     * @param optionValueData
     * @return
     */
    fun getOptionValueView(optionData: OptionData, optionValueData: OptionValueData):View{
        val layout = LinearLayout(this@PurchaseActivity)
        val imageResource = getImageResource(optionValueData.img)
        val imageButton = ImageButton(this@PurchaseActivity)
        val nameButton = AppCompatButton(this@PurchaseActivity)
        val priceButton = AppCompatButton(this@PurchaseActivity)
        val checkBox = CheckBox(this@PurchaseActivity)
        val clickEvent = OptionValueClickEvent(optionData, optionValueData, checkBox);

        layout.orientation = LinearLayout.VERTICAL
        imageButton.setImageResource(imageResource)
        imageButton.layoutParams = LayoutParams(300,300)
        imageButton.scaleType = ScaleType.FIT_CENTER
        nameButton.text = optionValueData.option_name
        nameButton.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 150)
        priceButton.text = optionValueData.getPriceText()
        checkBox.isChecked = optionValueData.isChecked
        checkBox.layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT).apply { gravity = Gravity.CENTER }

        imageButton.setOnClickListener(clickEvent)
        nameButton.setOnClickListener(clickEvent)
        priceButton.setOnClickListener(clickEvent)
        checkBox.setOnClickListener(clickEvent)

        layout.addView(imageButton)
        layout.addView(nameButton)
        layout.addView(priceButton)
        layout.addView(checkBox)

        return layout
    }

    /**
     * 메뉴 아이템을 장바구니에서 삭제하는 함수
     * @param menuItem
     */
    fun removeMenuItem(menuItem: MenuItem){
        val index = shoppingList.popIndexOf(menuItem)
        binding.shoppingList.removeViewAt(index);
        binding.purchaseTotal.text = shoppingList.getTotalString()
    }

    /**
     * 메뉴 아이템을 교체한다.
     * @param menuItemData_
     * @param menuItem
     */
    fun replaceMenuItem(menuItemData_: MenuItemData, menuItem: MenuItem){
        val newMenuItem = dataManager.menuItemData2menuItem(menuItemData_);
        val index = shoppingList.popIndexOf(menuItem)
        shoppingList.insert(newMenuItem, index)
        setMenuItems()

    }

    /**
     * 결제 수단 창을 띄우는 함수
     */
    fun setVisiblePayMethod(){
        binding.payMethodBackground.visibility = VISIBLE
        binding.payMethodLayout.visibility = VISIBLE
    }

    /**
     * 마지막 결제하는 창 띄우는 함수
     */
    fun setVisiblePayConfirm(){
        binding.payConfirmBackground.visibility = VISIBLE
        binding.payConfirmLayout.visibility = VISIBLE
        binding.payTotal.text = shoppingList.getCurrentPriceString()
    }

    /**
     * 결제 수단 창을 닫는 함수
     */
    fun setGonePayMethod(){
        binding.payMethodBackground.visibility = GONE
        binding.payMethodLayout.visibility = GONE
    }

    /**
     * 마지막 결제하는 창 닫는 함수
     */
    fun setGonePayConfirm(){
        binding.payConfirmBackground.visibility = GONE
        binding.payConfirmLayout.visibility = GONE
    }

    /**
     * 옵션 수정창 닫는 함수
     */
    fun setGoneEditOption(){
        binding.editMenuBackground.visibility = GONE
        binding.editMenuLayout.visibility = GONE
    }

    /**
     * 결제 방식 창 띄우는 함수
     */
    fun setVisibleSplitPay(){
        binding.splitPayBackground.visibility = VISIBLE
        binding.splitPayLayout.visibility = VISIBLE

    }

    /**
     * 결제 방식 창 닫는 함수
     */
    fun setGoneSplitPay(){
        binding.splitPayBackground.visibility = GONE
        binding.splitPayLayout.visibility = GONE
    }

    /**
     * 사람 n빵 에 맞게 설정하는 함수
     */
    fun setSplitPayPeopleCountView(num:Int){
        if (binding.splitPayPeopleCount.text.toString() != ""){
            binding.splitPayPeopleCount.setText(num.toString())
        }
        binding.splitPayPeopleCount.setHint(num.toString())
        shoppingList.setSplitPeopleCount(getSplitPayPeopleCount())
        binding.splitPayPeoplePrice.text = shoppingList.getSplitPayString()
    }

    /**
     * 젹혀있는 사람 수 확인하는 함수(안 적었으면 힌트로 보이는 사람 수)
     */
    fun getSplitPayPeopleCount():Int{
        val text = binding.splitPayPeopleCount.text.toString()
        val hint = binding.splitPayPeopleCount.hint.toString()
        if (text.isEmpty()){
            return Integer.parseInt(hint)
        }else{
            return Integer.parseInt(text)
        }
    }

    /**
     * 경고 창 띄우는 함수
     */
    fun setVisibleWarning(){
        binding.warningBackground.visibility = VISIBLE
        binding.warningLayout.visibility = VISIBLE
    }

    /**
     * 경고창 닫는 함수
     */
    fun setGoneWarning(){
        binding.warningBackground.visibility = GONE
        binding.warningLayout.visibility = GONE
    }

    /**
     * 주문번호 띄우는 함수
     */
    fun setVisibleOrderId(){
        binding.orderIdLayout.visibility = VISIBLE
        binding.orderIdBackground.visibility = VISIBLE
        binding.orderIdText.setText(shoppingList.orderIdString())
    }

    /**
     * 창을 없애거나 경고창을 띄우거나 전 액티비티로 이동합니다.
     */
    fun goBack(){

        if (binding.orderIdBackground.visibility == VISIBLE){
//            finishAll()
            goMenu()
        }else if (binding.payConfirmBackground.visibility == VISIBLE){
            keyboardDown(binding.purchaseConfirmEdit)
            setGonePayConfirm()
        }else if (binding.payMethodBackground.visibility == VISIBLE) {
            setGonePayMethod()
        }else if (binding.warningBackground.visibility == VISIBLE){
            setGoneWarning()
        } else if (binding.splitPayBackground.visibility == VISIBLE){
            keyboardDown(binding.splitPayPeopleCount)
            if (!shoppingList.purchaseStarted()){
                resetSplitPay()
                setGoneWarning()
                setGoneSplitPay()
            }else{
                setVisibleWarning()
            }
        }else if (binding.editMenuBackground.visibility == VISIBLE){
            setGoneEditOption()
        }else {
            sendShoppingList()
            setResult(RESULT_OK, intent)
            finish()
        }
    }

    /**
     * 전 액티비티로 이동합니다.
     */
    fun goMenu(){
        sendShoppingList()
        setResult(RESULT_OK, intent)
        finish()
    }

    /**
     * 결제를 진행하는 함수입니다.
     */
    fun purchase(){
        val purchase_confirm_text = binding.purchaseConfirmEdit.text.toString()
        if (purchase_confirm_text.isDigitsOnly() && purchase_confirm_text != ""){
            val purchaseConfirmInt = Integer.parseInt(purchase_confirm_text)
            if (shoppingList.getCurrentPrice() == purchaseConfirmInt){
                Toast.makeText(applicationContext, "결제 완료했습니다", Toast.LENGTH_SHORT).show();
                shoppingList.payCurrentPrice()
                binding.purchaseConfirmEdit.setText("")
                shoppingList.splitMenuCount_ = 1
                binding.splitMenuCountText.text = shoppingList.splitPayMenuString()
                if (shoppingList.isPurchaseDone()){
                    shoppingList.clearAll()
                    shoppingList.isDone = true
                    setVisibleOrderId()
                }else{
                    setGonePayConfirm()
                    setGonePayMethod()
                    when (shoppingList.splitPayMethod){
                        SplitPayMethod.PayByOne -> {}
                        SplitPayMethod.PayByMenu -> {
                            shoppingList.purchaseCurrentMenu()
                            setPayByMenuLayout()
                            setPayBySplitText()
                        }
                        SplitPayMethod.PayBySplit -> {
                            shoppingList.paidPersonCount++
                            setPayBySplitText()
                        }
                    }
                }
            }
        }
    }

    /**
     * 결제 방식 레이아웃을 초기화 하는 함수입니다.
     */
    fun resetSplitPay(){
        val radio = binding.splitPayRadio
        radio.check(radio.getChildAt(0).id)
        setRadioButtonIsEnabled(true)
        binding.splitPayPeopleLayout.visibility = GONE
        binding.splitPayPeoplePrice.visibility = GONE
        binding.splitPayPeopleCount.setText("")
        binding.splitPayPeopleCount.setHint("2")
        binding.chooseSplitPay.visibility = VISIBLE
        binding.changeSplitPay.visibility = GONE
        binding.payByMenuLayout.visibility = GONE
        binding.splitPayRemains.visibility = GONE
        binding.splitPayPeopleLeft.isEnabled = true
        binding.splitPayPeopleLeftLeft.isEnabled = true
        binding.splitPayPeopleRight.isEnabled = true
        binding.splitPayPeopleCount.isEnabled = true
    }

    /**
     * 라디오 버튼의 활성화를 정하는 함수입니다.
     */
    fun setRadioButtonIsEnabled(state:Boolean){
        val radio = binding.splitPayRadio
        radio.forEach {
            view ->
            view.isEnabled = state
        }
    }

    /**
     * 각 결제 방식을 선택했을 때 보여야 하는 것과 보이지 말아야 할 것을 설정합니다.
     */
    fun setVisibleChooseSplitPay(){
        when (shoppingList.splitPayMethod){
            SplitPayMethod.PayByOne -> {
                binding.splitPayRemains.visibility = GONE
            }
            SplitPayMethod.PayByMenu -> {
                binding.splitPayRemains.visibility = VISIBLE
                setPayBySplitText()
            }
            SplitPayMethod.PayBySplit -> {
                binding.splitPayRemains.visibility = VISIBLE
                setPayBySplitText()
            }
        }
    }

    /**
     * 현재 선택한 메뉴에 맞게 설정하는 함수
     */
    fun setPayByMenuLayout(){
        val menuItem = shoppingList.getCurrentPayMenu()
        if (menuItem != null){
            val imageResource = getImageResource(menuItem.img)
            binding.splitMenuImg.setImageResource(imageResource)
            binding.splitMenuName.setText(menuItem.name)
            binding.splitMenuOptions.setText(menuItem.getOptionString())
        }
    }

    /**
     * 메뉴로 나눌 경우는 몇개가 남았는지
     *
     * 사람 수로 나눌 경우 몇 명이 남았는지 표시합니다.
     */
    fun setPayBySplitText(){
        when (shoppingList.splitPayMethod){
            SplitPayMethod.PayByOne -> {}
            SplitPayMethod.PayByMenu -> {
                binding.splitPayRemains.text = shoppingList.splitPayMenusString();
            }
            SplitPayMethod.PayBySplit -> {
                binding.splitPayRemains.text = shoppingList.splitPeopleRemainString()
            }
        }
        binding.splitPayPeoplePrice.text = shoppingList.getSplitPayString()
    }

    /**
     * 결정 버튼 눌렀을 때 뜨는 것 지우는 함수
     */
    fun setGoneChooseSplitPay(){
        binding.splitPayRemains.visibility = GONE
        binding.payByMenuLayout.visibility = GONE
    }

    /**
     * 혼자 계산하는 경우가 아닌 경우 여러번 계산 해야 하는데 계산 하는 중에 계산 방식이 바뀌어 버리면 문제가 발생하기에 고정시켜버리는 함수
     */
    fun chooseSplitPay(){
        binding.changeSplitPay.visibility = VISIBLE
        binding.chooseSplitPay.visibility = GONE
        setRadioButtonIsEnabled(false)
        binding.splitPayPeopleLeft.isEnabled = false
        binding.splitPayPeopleLeftLeft.isEnabled = false
        binding.splitPayPeopleRight.isEnabled = false
        binding.splitPayPeopleCount.isEnabled = false
        setVisibleChooseSplitPay()
    }

    /**
     * 키보드를 쓰는 view에서 키보드가 올라간 상태로 다른 화면으로 넘어가는데 키보드를 내려주는 함수
     * @param view editText와 같이 키보드를 사용하는 view
     */
    fun keyboardDown(view:View){
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager;
        if (view.isFocused){
            imm.hideSoftInputFromWindow(view.windowToken, 0);
        }
    }

    /**
     * 계산 방식이 고정되어있는데 고정을 풀어주는 함수
     */
    fun changeSplitPay(){
        binding.chooseSplitPay.visibility = VISIBLE
        binding.changeSplitPay.visibility = GONE
        setRadioButtonIsEnabled(true)
        setGoneChooseSplitPay()
        binding.splitPayPeopleLeft.isEnabled = true
        binding.splitPayPeopleLeftLeft.isEnabled = true
        binding.splitPayPeopleRight.isEnabled = true
        binding.splitPayPeopleCount.isEnabled = true
    }

    /**
     * 사람 당 얼마를 내야하는지 표시합니다.
     */
    fun setSplitPayPeoplePrice(){
        binding.splitPayPeoplePrice.text = shoppingList.getSplitPayString();
    }

    /**
     * 앱을 종료하는 함수입니다.
     *
     * 사용되지는 않습니다.
     */
    fun finishAll(){
        finishAffinity();
        System.runFinalization();
        System.exit(0);
    }

    // 이 밑은 버튼 클릭 이벤트를 다룹니다.

    /**
     * 메뉴 아이템 수정 버튼을 클릭했을 때 동작하는 겁니다.
     *
     * 옵션 수정 창을 띄웁니다.
     */
    inner class MenuItemEditClickEvent(
        val menuItem: MenuItem
    ):OnClickListener{

        override fun onClick(v: View?) {
            setEditOption(menuItem)
        }
    }

    /**
     * 메뉴 아이템 x 버튼을 클릭했을 때 동작하는 겁니다.
     *
     * 메뉴 아이템을 삭제합니다.
     */
    inner class MenuItemDeleteClickEvent(
        val menuItem: MenuItem
    ):OnClickListener{

        override fun onClick(v: View?) {
            removeMenuItem(menuItem);
        }
    }

    /**
     * 첫번째 결제 버튼을 눌렀을 때의 동작입니다.
     *
     * 결제 방식 창을 띄웁니다.
     */
    inner class PurchaseOkClickEvent:OnClickListener{
        override fun onClick(v: View?) {
            setVisibleSplitPay()
        }
    }

    /**
     * 첫번째 취소 버튼을 눌렀을 때의 동작입니다.
     *
     * 메뉴 액티비티로 이동합니다.
     */
    inner class PurchaseCancelClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            goMenu()
        }
    }

    /**
     * 옵션을 클릭했을 때의 동작입니다.
     *
     * 옵션을 체크합니다.
     */
    inner class OptionValueClickEvent(
        val optionData: OptionData,
        val optionValueData: OptionValueData,
        val checkBox: CheckBox
    ) :OnClickListener{

        override fun onClick(v: View?) {
            if (optionData.ableToToggle(optionValueData)){
                if (!optionValueData.isChecked && !dataManager.hasRedundant(
                        optionData, optionValueData)){
                    optionValueData.toggle()
                }else if (optionValueData.isChecked){
                    optionValueData.toggle()
                }
            }
            checkBox.isChecked = optionValueData.isChecked
        }
    }

    /**
     * 옵션 수정 창에서 확인 버튼 눌렀을 때의 동작입니다.
     *
     * 선택한 옵션으로 바꿔주고 옵션 수정 창을 맨 위로 스크롤 합니다.
     */
    inner class EditOptionOkClickEvent:OnClickListener{
        var menuItemData_:MenuItemData? = null;
        var menuItem2:MenuItem? = null

        // 이 밑 두개 함수 하나로 했으면 어떘을까 생각이 듭니다.
        fun setMenuItemData(menuItemData_: MenuItemData){
            this.menuItemData_ = menuItemData_
        }

        fun setMenuItem_(menuItem_: MenuItem){
            this.menuItem2 = menuItem_
        }

        override fun onClick(v: View?) {
            val data1 = menuItemData_
            val data2 = menuItem2
            if (data1!=null && data2 != null){
                replaceMenuItem(data1, data2)
                setGoneEditOption()
                binding.editOptionScroll.fullScroll(ScrollView.FOCUS_UP);
            }
        }
    }

    /**
     * 옵션 수정 창에서 취소 버튼을 눌렀을 때의 동작입니다.
     *
     * 옵션 수정 창을 닫고 옵션 수정 창을 맨 위로 스크롤 합니다.
     */
    inner class EditOptionCancelClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            setGoneEditOption()
            binding.editOptionScroll.fullScroll(ScrollView.FOCUS_UP);
        }
    }

    /**
     * 옵션 수정 창에서 왼쪽 버튼을 눌렀을 때의 동작입니다.
     */
    inner class OptionLeftClickEvent:OnClickListener{
        var menuItemData_:MenuItemData? = null;

        fun setMenuItemData(menuItemData_: MenuItemData){
            this.menuItemData_ = menuItemData_
        }

        override fun onClick(v: View?) {
            val data = menuItemData_
            if (data != null){
                data.decrease();
                binding.editMenuItemCount.text = data.getItemCountString()
            }
        }
    }

    /**
     * 옵션 수정창에서 오른쪽 버튼을 눌렀을 때의 동작입니다.
     */
    inner class OptionRightClickEvent:OnClickListener{
        var menuItemData_:MenuItemData? = null;

        fun setMenuItemData(menuItemData_: MenuItemData){
            this.menuItemData_ = menuItemData_
        }

        override fun onClick(v: View?) {
            val data = menuItemData_
            if (data != null){
                data.increase();
                binding.editMenuItemCount.text = data.getItemCountString()
            }
        }
    }

    /**
     * 카드 결제 버튼을 눌렀을 떄의 동작입니다.
     */
    inner class PayCardClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            setVisiblePayConfirm()
        }
    }

    /**
     * 마지막 결제 확인 버튼을 눌렀을 때의 동작입니다.
     */
    inner class PurchaseConfirmOkClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            val view = binding.purchaseConfirmEdit
            keyboardDown(view)
            purchase()
        }
    }

    /**
     * 결제 수단 취소 버튼을 눌렀을 때의 동작입니다.
     */
    inner class PayMethodCancelClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            goBack()
        }
    }

    /**
     * 마지막 결제 화면에서 취소를 눌렀을 때의 동작입니다.
     */
    inner class PayConfirmCancelClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            goBack()
        }
    }

    /**
     * 뒤로가기 버튼을 눌렀을 때의 동작입니다.
     */
    inner class BackPressed:OnBackPressedCallback(true){

        override fun handleOnBackPressed() {
            goBack()
        }
    }

    /**
     * 결제 방법 라디오 버튼을 눌렀을 때의 동작입니다.
     */
    inner class SplitPayRadioClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            val radioButtonId = binding.splitPayRadio.checkedRadioButtonId
            when (radioButtonId){
                R.id.pay_by_one -> {
                    binding.splitPayPeopleLayout.visibility = GONE
                    binding.payByMenuLayout.visibility = GONE
                    shoppingList.splitPayMethod = SplitPayMethod.PayByOne
                    binding.splitPayPeoplePrice.visibility = GONE
                }
                R.id.pay_by_menu -> {
                    binding.splitPayPeopleLayout.visibility = GONE
                    binding.payByMenuLayout.visibility = VISIBLE
                    shoppingList.splitPayMethod = SplitPayMethod.PayByMenu
                    binding.splitPayPeoplePrice.visibility = GONE
                    setPayByMenuLayout()
                }
                R.id.pay_by_split -> {
                    binding.splitPayPeopleLayout.visibility = VISIBLE
                    binding.payByMenuLayout.visibility = GONE
                    shoppingList.splitPayMethod = SplitPayMethod.PayBySplit
                    binding.splitPayPeoplePrice.visibility = VISIBLE
                    setSplitPayPeoplePrice()
                }
            }
        }
    }

    /**
     * 결제 방법에서 결정 버튼을 눌렀을 때의 동작입니다.
     */
    inner class ChooseSplitPayClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            chooseSplitPay()
        }
    }

    /**
     * 결제 방법에서 변경 버튼을 눌렀을 때의 동작입니다.
     */
    inner class ChangeSplitPayClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            if (!shoppingList.purchaseStarted()){
                changeSplitPay()
            }else{
                warningRefundClickEvent.setShouldGoBack(false)
                setVisibleWarning()
            }
        }
    }

    /**
     * 결제 방법 창에서 취소 버튼을 눌렀을 때의 동작입니다.
     */
    inner class CancelSplitPayClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            goBack()
        }
    }

    /**
     * 결제 방법 창에서 결제 버튼을 눌렀을 때의 동작입니다.
     */
    inner class OkSplitPayClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            val view = binding.splitPayPeopleCount;
            keyboardDown(view)
            chooseSplitPay()
            setVisiblePayMethod()
        }
    }

    /**
     * 사람 수로 나눌 때 왼쪽 버튼을 눌렀을 때의 동작입니다.
     */
    inner class SplitPayPeopleLeftClickEvent:OnClickListener{

        override fun onClick(v: View?) {
            var num = getSplitPayPeopleCount()
            if (num>2){
                num -= 1
            }
            val view = binding.splitPayPeopleCount
            keyboardDown(view);
            setSplitPayPeopleCountView(num)
        }
    }

    /**
     * 사람 수로 나눌 때 오른쪽 버튼을 눌렀을 때의 동작입니다.
     */
    inner class SplitPayPeopleRightClickEvent:OnClickListener{
        override fun onClick(v: View?) {
            val num = getSplitPayPeopleCount() + 1
            val view = binding.splitPayPeopleCount;
            keyboardDown(view)
            setSplitPayPeopleCountView(num)
            if (num == 100){
                Toast.makeText(applicationContext, "100명이나 있어요? 신기하네요.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * 메뉴 선택 왼쪽 버튼을 눌렀을 때의 동작입니다.
     */
    inner class PayByMenuLeftClickEvent:OnClickListener{
        override fun onClick(v: View?) {
            shoppingList.decreaseSplitMenuIndex()
            setPayByMenuLayout()
            shoppingList.setSplitMenuCount(1);
            binding.splitMenuCountText.text = shoppingList.splitPayMenuString()
        }
    }

    /**
     * 메뉴 선택 오른쪽 버튼을 눌렀을 때의 동작입니다.
     */
    inner class PayByMenuRightClickEvent:OnClickListener{
        override fun onClick(v: View?) {
            shoppingList.increaseSplitMenuIndex()
            setPayByMenuLayout()
            shoppingList.setSplitMenuCount(1);
            binding.splitMenuCountText.text = shoppingList.splitPayMenuString()
        }
    }

    /**
     * 경고창에서 환불을 눌렀을 때의 동작입니다.
     */
    inner class WarningRefundClickEvent:OnClickListener{
        var shouldGoBack_ = true;

        fun setShouldGoBack(state:Boolean){
            shouldGoBack_ = state
        }

        override fun onClick(v: View?) {
            Toast.makeText(applicationContext, "${shoppingList.paidMoney}원 환불 되었습니다.", Toast.LENGTH_SHORT).show();
            shoppingList.resetSplitPay()
            resetSplitPay()
            setGoneWarning()
            if (shouldGoBack_){
                goBack()
            }else{
                shouldGoBack_ = true
                setGoneWarning()
            }
        }
    }

    /**
     * 경고창에서 취소 버튼을 눌렀을 때의 동작입니다.
     */
    inner class WarningCancelClickEvent:OnClickListener{
        override fun onClick(v: View?) {
            setGoneWarning()
            warningRefundClickEvent.setShouldGoBack(true)
        }
    }

    /**
     * 사람 수로 나눌 때 왼쪽 왼쪽 버튼을 눌렀을 때의 동작입니다.
     *
     *
     */
    inner class SplitPayPeopleLeftLeftClickEvent:OnClickListener{
        override fun onClick(v: View?) {
            setSplitPayPeopleCountView(2)
            val view = binding.splitPayPeopleCount;
            keyboardDown(view)
        }
    }

    /**
     * 주문번호 확인 버튼을 눌렀을 때의 동작입니다.
     *
     * 메뉴 액티비티로 이동한다.
     */
    inner class OrderIdOkClickEvent:OnClickListener{
        override fun onClick(v: View?) {
//            finishAll() // 만약 결제가 끝나면 앱을 종료해야하는 경우
            goMenu()
        }
    }

    /**
     * 결제할 메뉴 개수 왼쪽 버튼을 눌렀을 때의 동작입니다.
     *
     * 결제할 메뉴 개수를 낮춥니다.
     */
    inner class SplitMenuCountLeftClickEvent:OnClickListener{
        override fun onClick(v: View?) {
            if (shoppingList.splitMenuCount_>1){
                shoppingList.splitMenuCount_--
            }
            binding.splitMenuCountText.text = shoppingList.splitPayMenuString()
        }
    }

    /**
     * 결제할 메뉴 개수 오른쪽 버튼을 눌렀을 때의 동작입니다.
     *
     * 결제할 메뉴 개수를 올립니다.
     */
    inner class SplitMenuCountRightClickEvent:OnClickListener{
        override fun onClick(v: View?) {
            if (shoppingList.splitMenuCount_<shoppingList.getRemainMenuCount()){
                shoppingList.splitMenuCount_++
            }
            binding.splitMenuCountText.text = shoppingList.splitPayMenuString()
        }
    }
}