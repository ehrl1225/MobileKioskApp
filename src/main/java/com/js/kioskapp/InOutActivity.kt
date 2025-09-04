package com.js.kioskapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.widget.AdapterView
import android.widget.AdapterView.OnItemClickListener
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.js.kioskapp.databinding.ActivityInOutBinding
import com.js.kioskapp.shopping_list.ShoppingList

/**
 * 매장에서 마실지 테이크아웃 할건지 정하는 액티비티입니다.
 * @property binding 뷰 바인딩을 사용할 때 사용합니다.
 * @property shoppingList
 * @property resultLauncher
 */
class InOutActivity:AppCompatActivity() {
    lateinit var binding: ActivityInOutBinding;
    var shoppingList = ShoppingList();
    lateinit var resultLauncher: ActivityResultLauncher<Intent>

    /**
     * 생성 되었을 때의 함수입니다.
     * 버튼 설정을 합니다.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInOutBinding.inflate(layoutInflater);
        setContentView(binding.root)
        setResultLauncher()
        binding.eatIn.setOnClickListener(InClickEvent());
        binding.eatOut.setOnClickListener(OutClickEvent());
    }

    /**
     * 돌아왔을 때 동작할 걸 설정합니다.
     */
    fun setResultLauncher(){
        resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
                result ->
            if (result.resultCode == Activity.RESULT_OK){
                val shl = result.data?.getSerializableExtra(ShoppingList.name, ShoppingList::class.java)
                if (shl != null){
                    if (shl.isDone){
                        finish()
                    }
                    shl.clearAll()
                    shoppingList = shl
                }
            }
        }
    }

    /**
     * 메뉴 액티비티로 이동합니다.
     */
    fun changeActivity(){
        val intent = Intent(this, MenuActivity::class.java)
        intent.putExtra(ShoppingList.name, shoppingList)
        resultLauncher.launch(intent)
    }

    /**
     * 매장에서 먹는다고 선택하면 동작합니다.
     */
    inner class InClickEvent():OnClickListener{
        override fun onClick(v: View?) {
            shoppingList.setEatInside(true);
            changeActivity()
        }
    }

    /**
     * 매장 밖에서 먹겠다고 선택하면 동작합니다.
     */
    inner class OutClickEvent():OnClickListener{
        override fun onClick(v: View?) {
            shoppingList.setEatInside(false);
            changeActivity()
        }
    }
}