package com.js.kioskapp

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.View.GONE
import android.view.View.OnClickListener
import android.view.View.VISIBLE
import android.view.ViewGroup.LayoutParams
import android.widget.CheckBox
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ImageView.ScaleType
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.tabs.TabLayout
import com.js.kioskapp.data.DataManager
import com.js.kioskapp.data.EasterEgg
import com.js.kioskapp.data.MenuItemData
import com.js.kioskapp.data.OptionData
import com.js.kioskapp.data.OptionValueData
import com.js.kioskapp.databinding.ActivityMenuBinding
import com.js.kioskapp.shopping_list.MenuItem
import com.js.kioskapp.shopping_list.ShoppingList
import java.io.IOException

/**
 * 메뉴를 관리하는 액티비티입니다.
 *
 * @author ehrl1234
 * @property binding 뷰 바인딩을 위한 변수입니다.
 * @property optionOkClickEvent 옵션 레이아웃에서 확인 버튼을 눌렀을 때의 이벤트입니다.
 * @property optionCancelClickEvent 옵션 레이아웃에서 취소 버튼을 눌렀을 때의 이벤트입니다.
 * @property optionLeftClickEvent 옵션 레이아웃에서 왼쪽 화살표를 눌렀을 때의 이벤트입니다.
 * @property optionRightClickEvent 옵션 레이아웃에서 오른쪽 화살표를 눌렀을 때의 이베트입니다.
 * @property backPressed 뒤로가기 버튼을 눌렀을 때의 이벤트입니다.
 * @property shoppingList 장바구니입니다.
 * @property resultLauncher 결제 액티비티에서 결과를 가져오게 하는 변수입니다.
 * @property dataManager 메뉴 아이템의 정보와 옵션의 상태값을 저장합니다.
 * @property easterEgg 이스터 에그용 데이터를 저장합니다.
 *
 */
class MenuActivity:AppCompatActivity() {

    lateinit var binding: ActivityMenuBinding;
    val optionOkClickEvent = OptionOkClickEvent()
    val optionCancelClickEvent = OptionCancelClickEvent()
    val optionLeftClickEvent = OptionLeftClickEvent()
    val optionRightClickEvent = OptionRightClickEvent()
    val backPressed = BackPressed()
    lateinit var shoppingList:ShoppingList;
    lateinit var resultLauncher:ActivityResultLauncher<Intent>
    val dataManager = DataManager()
    val easterEgg = EasterEgg()

    /**
     * 액티비티가 생성되었을 때 실행됩니다.
     * json 파일에서 데이터를 가져오고 탭에서 첫번째 카테고리인 커피 카테고리의 메뉴들을 세팅합니다.
     *
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setJson()
        receiveShoppingList()
        for (tab_index in 0..binding.tab.tabCount){
            val clickEvent = TabClickEvent()
            binding.tab.addOnTabSelectedListener(clickEvent)
        }

        val initial_category_name = dataManager.data[0].category_name
        setCategoryView(initial_category_name)


        binding.okMenu.setOnClickListener(MenuOkClickEvent())
        binding.cancelMenu.setOnClickListener(MenuCancelClickEvent())

        binding.okOption.setOnClickListener(optionOkClickEvent)
        binding.cancelOption.setOnClickListener(optionCancelClickEvent)

        binding.optionLeft.setOnClickListener(optionLeftClickEvent)
        binding.optionRight.setOnClickListener(optionRightClickEvent)

        this.onBackPressedDispatcher.addCallback(backPressed)
        setResultLauncher()

        binding.okWarningMenu.setOnClickListener(WarningMenuOkClickEvent())
        binding.cancelWarningMenu.setOnClickListener(WarningMenuCancelClickEvent())

    }

    /**
     * 다시 돌아왔을 때 데이터가 바뀌었을 경우 다시 그려주기 위해 만들었는데
     *
     * @author ehrl1234
     */
    override fun onResume() {
        super.onResume()
        if (shoppingList.isDone){
            goInOut()
        }
        binding.selectedItems.removeAllViews()
        for (menuItem in shoppingList.getMenuItems()){
            val selectedView = getSelectedMenuItemView(menuItem);
            binding.selectedItems.addView(selectedView);
            binding.menuTotal.text = shoppingList.getTotalString()
        }
        val tab = binding.tab.getTabAt(0)
        if (tab != null){
            tab.select()
        }
    }

    /**
     * dataManager 변수를 설정합니다.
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
     * 결제 액티비티에서 돌아올 때 shoppingList 변수를 받아옵니다.
     */
    fun setResultLauncher(){
        resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
            result ->
            if (result.resultCode == Activity.RESULT_OK){
                val shl = result.data?.getSerializableExtra(ShoppingList.name, ShoppingList::class.java)
                if (shl != null){
                    shoppingList = shl
                }
            }
        }
    }

    /**
     * 메뉴 아이템이 뭐냐에 따라 동작이 달라지는 클릭 이벤트들의 메뉴 아이템을 설정해줍니다.
     * @param menuItemData_
     */
    fun setMenuItemData(menuItemData_: MenuItemData){
        optionOkClickEvent.setMenuItemData(menuItemData_)
        optionCancelClickEvent.setMenuItemData(menuItemData_)
        optionLeftClickEvent.setMenuItemData(menuItemData_)
        optionRightClickEvent.setMenuItemData(menuItemData_)
        backPressed.setMenuItemData(menuItemData_)
        easterEgg.setMenuItemName(menuItemData_.name)
    }

    /**
     * 카테고리 클릭 되었을 때 카테고리의 메뉴 아이템을 표시한다.
     * @param category_name
     */
    fun setCategoryView(category_name:String){
        val data = dataManager.getCategory(category_name);
        binding.menuItemScroll.removeAllViews()
        var layout = LinearLayout(this@MenuActivity)
        layout.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

        data.menuItems.forEachIndexed{
            index, menuItemData ->
            val menuItemView = getMenuItemView(menuItemData)
            if (index%2 == 0){
                layout.addView(menuItemView)
                binding.menuItemScroll.addView(layout)
            }else{
                layout.addView(menuItemView)
                layout = LinearLayout(this@MenuActivity)
                layout.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            }
        }
    }

    /**
     * 메뉴 아이템 뷰를 만들어 반환합니다.
     * @param menuItemData
     * @return
     */
    fun getMenuItemView(menuItemData: MenuItemData):View{
        val menuItemView = LinearLayout(this@MenuActivity);
        val imageButton = ImageButton(this@MenuActivity);
        val nameButton = AppCompatButton(this@MenuActivity);
        val priceButton = AppCompatButton(this@MenuActivity)
        val buttonEvent = MenuItemClickEvent(menuItemData);

        menuItemView.orientation = LinearLayout.VERTICAL;
        menuItemView.layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        imageButton.setImageResource(getImageResource(menuItemData.img));
        imageButton.layoutParams = LayoutParams(500, 500)
        imageButton.scaleType = ScaleType.FIT_CENTER
        nameButton.text = menuItemData.name
        nameButton.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        priceButton.text = menuItemData.getPriceText()
        priceButton.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

        imageButton.setOnClickListener(buttonEvent);
        nameButton.setOnClickListener(buttonEvent);
        priceButton.setOnClickListener(buttonEvent);

        menuItemView.addView(imageButton)
        menuItemView.addView(nameButton)
        menuItemView.addView(priceButton)

        return menuItemView;
    }

    /**
     * 이미지 주소를 넣으면 이미지를 가져옵니다.
     * @param img_url
     * @return
     */
    fun getImageResource(img_url:String):Int{
        val imageResource = resources.getIdentifier(img_url, null, packageName)
        return imageResource
    }

    /**
     * 옵션 데이터 뷰를 스크롤 뷰에 넣어 줍니다.
     * @param optionData
     */
    fun setOptionDataView(optionData:OptionData){
        val option_type_view = TextView(this@MenuActivity)
        option_type_view.text = optionData.option_type
        option_type_view.textSize = 30.0F
        option_type_view.gravity = Gravity.CENTER
        option_type_view.setTextColor(Color.BLACK)

        val requirement = TextView(this@MenuActivity)
        requirement.text = optionData.getRequirementString()
        requirement.gravity = Gravity.CENTER
        requirement.setTextColor(Color.BLACK)


        val optionValuesScroll = HorizontalScrollView(this@MenuActivity)
        val optionValuesLayout = LinearLayout(this@MenuActivity)
        optionValuesLayout.layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
        optionValuesLayout.orientation = LinearLayout.HORIZONTAL
        optionValuesScroll.addView(optionValuesLayout)

        for (optionValue in optionData.optionValues){
            val optionValueView = getOptionValueView(optionData,optionValue)
            optionValuesLayout.addView(optionValueView)
        }

        binding.options.addView(option_type_view)
        binding.options.addView(requirement)
        binding.options.addView(optionValuesScroll)
    }

    /**
     * 옵션 값 뷰를 만들어 반환합니다.
     * @param optionData
     * @param optionValueData
     * @return
     */
    fun getOptionValueView(optionData: OptionData, optionValueData: OptionValueData):View{
        val layout = LinearLayout(this@MenuActivity)
        val imageResource = getImageResource(optionValueData.img)
        val imageButton = ImageButton(this@MenuActivity)
        val nameButton = AppCompatButton(this@MenuActivity)
        val priceButton = AppCompatButton(this@MenuActivity)
        val checkBox = CheckBox(this@MenuActivity)
        val clickEvent = OptionValueClickEvent(optionData, optionValueData, checkBox)

        layout.orientation = LinearLayout.VERTICAL
        imageButton.setImageResource(imageResource)
        imageButton.layoutParams = LayoutParams(300, 300)
        imageButton.scaleType = ScaleType.FIT_CENTER
        nameButton.text = optionValueData.option_name
        nameButton.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 150)
        priceButton.text = optionValueData.getPriceText()

        imageButton.setOnClickListener(clickEvent)
        nameButton.setOnClickListener(clickEvent)
        priceButton.setOnClickListener(clickEvent)
        checkBox.setOnClickListener(clickEvent)
        checkBox.layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply { gravity = Gravity.CENTER }

        layout.addView(imageButton)
        layout.addView(nameButton)
        layout.addView(priceButton)
        layout.addView(checkBox)

        return layout
    }

    /**
     * 옵션 창을 닫습니다.
     */
    fun hideOption(){
        binding.optionBackground.visibility = LinearLayout.GONE
        binding.optionLayout.visibility = LinearLayout.GONE
        binding.options.removeAllViews()
    }

    /**
     * 메뉴 아이템을 장바구니에 넣고 표시합니다.
     * @param menuItem
     */
    fun addMenuItemView(menuItem: MenuItem){
        if (shoppingList.getSameMenuItem(menuItem) == null){
            val selectedMenuItemView = getSelectedMenuItemView(menuItem)
            binding.selectedItems.addView(selectedMenuItemView)
        }
        shoppingList.addMenuItem(menuItem)
        binding.menuTotal.text = shoppingList.getTotalString()
    }

    /**
     * 장바구니에서 메뉴 아이템을 삭제합니다.
     * @param menuItem
     */
    fun removeMenuItemView(menuItem:MenuItem){
        val index= shoppingList.popIndexOf(menuItem)
        binding.selectedItems.removeViewAt(index)
        binding.menuTotal.text = shoppingList.getTotalString()
    }

    /**
     * 선택한 메뉴 아이템 뷰를 만들어 반환합니다.
     * @param menuItem
     * @return
     */
    fun getSelectedMenuItemView(menuItem: MenuItem):View{
        val layout = LinearLayout(this@MenuActivity)
        layout.layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
        layout.orientation = LinearLayout.VERTICAL


        val imageView = ImageView(this@MenuActivity)
        imageView.setImageResource(getImageResource(menuItem.img))
        imageView.layoutParams = LayoutParams(300, 300)
        imageView.scaleType = ScaleType.FIT_CENTER

        val textView = TextView(this@MenuActivity)
        textView.text = menuItem.name
        textView.setSingleLine(true)
        textView.ellipsize = TextUtils.TruncateAt.END
        textView.setTextColor(Color.BLACK)
        textView.gravity = Gravity.CENTER_HORIZONTAL

        val x_btn = AppCompatButton(this@MenuActivity)
        x_btn.text = "X"
        x_btn.setOnClickListener(SelectedDeleteClickEvent(menuItem))

        layout.addView(imageView)
        layout.addView(textView)
        layout.addView(x_btn)

        return layout
    }

    /**
     * 결제 액티비티로 이동하며 장비구니 객체를 전달합니다.
     */
    fun changeActivity(){
        val intent = Intent(this, PurchaseActivity::class.java)
        intent.putExtra(ShoppingList.name, shoppingList)
        resultLauncher.launch(intent)
    }

    /**
     * 이스터 에그인 뜨거운 아이스 아메리카노를 표시합니다.
     *
     */
    fun setHotIcedAmericano(){
        val imageView = ImageView(this@MenuActivity)
        imageView.setImageResource(R.drawable.hot_iced_americano)
        imageView.layoutParams = LinearLayout.LayoutParams(600, 600).apply { gravity=Gravity.CENTER_HORIZONTAL }
        imageView.scaleType = ScaleType.FIT_CENTER
        binding.options.addView(imageView, 0)
    }

    /** api 33 이상 작동함
     * 결제 액티비티에서 장바구니를 받아옵니다.
     */
    fun receiveShoppingList(){
        val shl = intent.getSerializableExtra(ShoppingList.name, ShoppingList::class.java)
        if (shl != null){
            shoppingList = shl
        }
    }

    /**
     * InOut 액티비티에게 장바구니 객체를 전송합니다.
     */
    fun sendShoppingList(){
        intent.putExtra(ShoppingList.name, shoppingList);
    }

    /**
     * 경고창을 닫습니다.
     */
    fun hideWarning(){
        binding.warningMenuLayout.visibility = GONE
        binding.warningMenuBackground.visibility = GONE
    }

    /**
     * InOut 액티비티로 이동합니다.
     */
    fun goInOut(){
        if (shoppingList.isEmpty()) {
            sendShoppingList()
            setResult(RESULT_OK, intent)
            finish()
        } else if (binding.warningMenuBackground.visibility == VISIBLE){
            hideWarning()
        } else{
            binding.warningMenuBackground.visibility = VISIBLE
            binding.warningMenuLayout.visibility = VISIBLE
        }
    }

    // 이 밑은 버튼 클릭을 다룹니다.

    /**
     * 탭을 클릭했을 때의 동작입니다.
     */
    inner class TabClickEvent:TabLayout.OnTabSelectedListener{
        /**
         *
         */
        override fun onTabSelected(p0: TabLayout.Tab?) {
            if (p0!=null){
                setCategoryView(p0.text.toString())
            }
        }

        // 사실상 쓸일 없음
        override fun onTabUnselected(p0: TabLayout.Tab?) {}

        // 사실상 쓸일 없음
        override fun onTabReselected(p0: TabLayout.Tab?) {}
    }

    /**
     * 메뉴를 클릭했을 때의 동작입니다.
     * @property menuItemData
     */
    inner class MenuItemClickEvent(
        val menuItemData: MenuItemData
    ):OnClickListener{
        /**
         *
         */
        override fun onClick(v: View?) {
            binding.optionBackground.visibility = LinearLayout.VISIBLE;
            binding.optionLayout.visibility = LinearLayout.VISIBLE;
            for (optionData in menuItemData.options){
                setOptionDataView(optionData);
            }
            setMenuItemData(menuItemData)
        }
    }

    /**
     * 옵션 값을 눌렀을 때의 동작입니다.
     * @property optionData
     * @property optionValueData
     * @property checkBox
     * @property toast 이전 토스트 메시지를 지우기 위해 저장합니다.
     */
    inner class OptionValueClickEvent(
        val optionData: OptionData,
        val optionValueData: OptionValueData,
        val checkBox: CheckBox
    ):OnClickListener{
        var toast:Toast? = null;

        /**
         *
         */
        override fun onClick(v: View?) {
            if (optionData.ableToToggle(optionValueData)){
                if (optionValueData.isChecked==false&&(!dataManager.hasRedundant(optionData, optionValueData ))){
                    optionValueData.toggle();
                }else if (optionValueData.isChecked){
                    optionValueData.toggle();
                }
                easterEgg.reset()
            }else {
                val ret = easterEgg.pressed(optionValueData.option_name)
                toast?.cancel();
                if (ret){
                    setHotIcedAmericano()
                    toast = Toast.makeText(applicationContext, "따뜻한 아이스 아메리카노라면...\n이걸 원하는 건가요?", Toast.LENGTH_SHORT);
                }else{
                    toast = Toast.makeText(applicationContext, "선택 가능한 최대 개수를 초과했습니다.\n선택한 옵션을 취소해주세요.", Toast.LENGTH_SHORT);
                }
                toast!!.show()
            }
            checkBox.isChecked=optionValueData.isChecked
        }
    }

    /**
     * 옵션 창에서 취소 버튼을 눌렀을 때의 동작입니다.
     */
    inner class OptionCancelClickEvent:OnClickListener{
        var  menuItemData_: MenuItemData? = null;

        fun setMenuItemData(menuItemData: MenuItemData){
            this.menuItemData_ = menuItemData;
        }

        /**
         *
         */
        override fun onClick(v: View?) {
            val data = menuItemData_
            if (data != null){
                data.itemCount = 1
                binding.menuItemCount.setText(data.getItemCountString())
                binding.optionScroll.fullScroll(ScrollView.FOCUS_UP);
                hideOption()
                data.clearOption()
            }
        }
    }

    /**
     * 옵션 창에서 담기 버튼을 눌렀을 때의 동작입니다.
     */
    inner class OptionOkClickEvent:OnClickListener{
        var menuItemData_: MenuItemData? = null;
        var toast: Toast? = null;

        fun setMenuItemData(menuItemData: MenuItemData){
            this.menuItemData_ = menuItemData
        }


        /**
         *
         */
        override fun onClick(v: View?) {
            val data = menuItemData_
            if (data != null){
                if (data.checkAllOptionCount()){
                    val menuItem = dataManager.menuItemData2menuItem(data);
                    hideOption()
                    data.clearOption()
                    addMenuItemView(menuItem)
                    data.itemCount = 1
                    binding.menuItemCount.text = data.getItemCountString()
                    binding.optionScroll.fullScroll(ScrollView.FOCUS_UP);
                }else{
                    toast?.cancel()
                    toast = Toast.makeText(applicationContext, "필수 옵션을 선택하세요.", Toast.LENGTH_SHORT);
                    toast!!.show();
                }
            }
        }
    }

    /**
     * 메뉴 액티비티의 취소버튼을 눌렀을 때의 동작입니다.
     */
    inner class MenuCancelClickEvent:OnClickListener{
        /**
         *
         */
        override fun onClick(v: View?) {
            goInOut()
        }
    }

    /**
     * 결제 버튼을 눌렀을 때의 동작입니다.
     */
    inner class MenuOkClickEvent:OnClickListener{
        var toast: Toast? = null
        /**
         *
         */
        override fun onClick(v: View?) {
            if (shoppingList.isEmpty()){
                toast?.cancel()
                toast = Toast.makeText(applicationContext, "구매할 메뉴를 선택해 주세요", Toast.LENGTH_SHORT);
                toast!!.show()
            }else{
                changeActivity()
            }
        }
    }

    /**
     * 선택한 메뉴 아이템의 x 버튼을 눌렀을 떄의 동작입니다.
     */
    inner class SelectedDeleteClickEvent(val menuItem: MenuItem):OnClickListener{
        /**
         *
         */
        override fun onClick(v: View?) {
            removeMenuItemView(menuItem);
        }
    }

    /**
     * 메뉴 개수 왼쪽 버튼을 눌렀을 때의 동작입니다.
     */
    inner class OptionLeftClickEvent:OnClickListener{
        var menuItemData_:MenuItemData? = null

        /**
         *
         */
        fun setMenuItemData(menuItemData_: MenuItemData){
            this.menuItemData_ = menuItemData_;
        }

        /**
         *
         */
        override fun onClick(v: View?) {
            val data = menuItemData_
            if (data != null){
                data.decrease()
                binding.menuItemCount.text = data.getItemCountString()
            }
        }
    }

    /**
     * 옵션 개수 오른쪽 버튼을 눌렀을 때의 동작입니다.
     */
    inner class OptionRightClickEvent:OnClickListener{
        var menuItemData_:MenuItemData? = null

        /**
         *
         */
        fun setMenuItemData(menuItemData_: MenuItemData){
            this.menuItemData_ = menuItemData_;
        }

        /**
         *
         */
        override fun onClick(v: View?) {
            val data = menuItemData_
            if (data!=null){
                data.increase()
                binding.menuItemCount.text = data.getItemCountString()
            }
        }
    }

    /**
     * 뒤로가기 눌렀을 때의 동작입니다.
     */
    inner class BackPressed:OnBackPressedCallback(true){
        var  menuItemData_: MenuItemData? = null;

        /**
         *
         */
        fun setMenuItemData(menuItemData: MenuItemData){
            this.menuItemData_ = menuItemData;
        }

        /**
         *
         */
        override fun handleOnBackPressed() {
            if (binding.optionBackground.visibility == VISIBLE){
                val data = menuItemData_
                if (data != null){
                    hideOption()
                    data.clearOption()
                }
            }else{
                goInOut()
            }
        }
    }

    /**
     * 경고창 확인 버튼을 눌렀을 때의 동작입니다.
     */
    inner class WarningMenuOkClickEvent:OnClickListener{
        override fun onClick(v: View?) {
            shoppingList.clearAll()
            goInOut()
        }
    }

    /**
     * 경고 창 취소 버튼을 눌렀을 떄의 동작입니다.
     */
    inner class WarningMenuCancelClickEvent:OnClickListener{
        override fun onClick(v: View?) {
            hideWarning()
        }
    }
}