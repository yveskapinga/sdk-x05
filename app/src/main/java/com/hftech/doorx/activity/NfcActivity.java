package com.hftech.doorx.activity;

import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.hibory.Conversion;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.eyecool.irissdk_uvc.R;
import com.hftech.doorx.utils.NFCUtils;

public class NfcActivity extends AppCompatActivity {

    //NFC
    private NfcAdapter mNfcAdapter;
    private PendingIntent mPendingIntent;
    private IntentFilter[] mFilters;
    private String[][] mTechLists;
    private PendingIntent pi;
    private TextView tvValue;

    private Toolbar toolbar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_nfc);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        initViews();

    }

    private void initViews(){
        toolbar = (Toolbar)this.findViewById(R.id.toolbar);
        tvValue = (TextView) this.findViewById(R.id.tv_read);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NfcActivity.this.finish();
            }
        });

    }

    @Override
    protected void onStart() {
        super.onStart();
        mNfcAdapter = NfcAdapter.getDefaultAdapter(this);//设备的NfcAdapter对象
        if (mNfcAdapter == null) {//判断设备是否支持NFC功能
            //toastMsg("设备不支持NFC功能!");
        }
        if (!mNfcAdapter.isEnabled()) {//判断设备NFC功能是否打开
            //toastMsg("请到系统设置中打开NFC功能!");
        }
        mPendingIntent = PendingIntent.getActivity(this, 0, new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_MUTABLE);//创建PendingIntent对象,当检测到一个Tag标签就会执行此Intent

    }

    @Override
    protected void onResume() {
        super.onResume();
        mNfcAdapter.enableForegroundDispatch(this, mPendingIntent, null,
                null);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        Log.d("hello", "nfc:" + intent.getAction());
        if (tvValue != null) {

            String data = NFCUtils.processNfcIntent(intent);
            tvValue.setText(""+data);


            //获取ID
//            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
//            String id = Conversion.Bytes2HexString(tag.getId());
//            Log.d("hello", "onNewIntent: " + id);
            //showDatas(id);
            //tvValue.setText("" + Conversion.Bytes2HexString(tag.getId()));
        }


    }



}
