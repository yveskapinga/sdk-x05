package com.hftech.doorx;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.hibory.DoorApi;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;


import com.eyecool.irissdk_uvc.R;
import com.hftech.doorx.activity.DoorActivity;
import com.hftech.doorx.activity.LedActivity;
import com.hftech.doorx.activity.NfcActivity;
import com.hftech.doorx.activity.Rs232Activity;
import com.hftech.doorx.activity.Rs485Activity;
import com.hftech.doorx.activity.WiegandActivity;
import com.hftech.doorx.activity.fp.FingerPrintWithDBActivity;
import com.hftech.doorx.activity.iris.IrisMainActivity;


import java.util.ArrayList;
import java.util.List;


public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private Toolbar mToolbar;
    private LinearLayout llFinger;
    private LinearLayout llWiegand;
    private LinearLayout llDoor;
    private LinearLayout llIris;
    private LinearLayout llNfc;
    private LinearLayout llFace;
    private LinearLayout llRs232;
    private LinearLayout llRs485;
    private LinearLayout llLed;

    //devinfo
    private TextView tvDevName;
    private TextView tvDevSn;
    private TextView tvDevRomVer;
    private TextView tvDevAppVer;

    private int tamper_state = 0;
    private int exit_state   = 0;

    private boolean permissionOk = false;

    private void initViews(){

        llWiegand = (LinearLayout) this.findViewById(R.id.ll_wiegand);
        llFinger = (LinearLayout) this.findViewById(R.id.ll_finger);
        llDoor = (LinearLayout) this.findViewById(R.id.ll_door);
        llIris = (LinearLayout) this.findViewById(R.id.ll_iris);
        llNfc = (LinearLayout) this.findViewById(R.id.ll_nfc);
        llFace = (LinearLayout) this.findViewById(R.id.ll_face);
        llRs232= (LinearLayout) this.findViewById(R.id.ll_rs232);
        llRs485 = (LinearLayout) this.findViewById(R.id.ll_rs485);
        llLed = (LinearLayout) this.findViewById(R.id.ll_led);


        tvDevName = (TextView) this.findViewById(R.id.tv_model);
        tvDevSn = (TextView) this.findViewById(R.id.tv_sn);
        tvDevRomVer = (TextView) this.findViewById(R.id.tv_rom_ver);
        tvDevAppVer = (TextView) this.findViewById(R.id.tv_app_ver);

    }

    private void initListener(){
        llWiegand.setOnClickListener(this);
        llFinger.setOnClickListener(this);
        llDoor.setOnClickListener(this);
        llIris.setOnClickListener(this);
        llNfc.setOnClickListener(this);
        llFace.setOnClickListener(this);
        llRs232.setOnClickListener(this);
        llRs485.setOnClickListener(this);
        llRs485.setOnClickListener(this);
        llLed.setOnClickListener(this);

    }

    private void initDevInfo(){

        String model = android.os.Build.MODEL;
        tvDevName.setText(""+model);
        //String sn = Build.SERIAL;
        //tvDevSn.setText("sn:"+sn);
        String romVer = Build.DISPLAY;
        tvDevRomVer.setText("rom : "+romVer);
        try{
            String appVer = getPackageManager().getPackageInfo( getPackageName(), 0).versionName;
            tvDevAppVer.setText("app : "+appVer);
        }catch (Exception e){
            e.printStackTrace();
            tvDevAppVer.setText("app : ");
        }

        DoorApi doorApi = new DoorApi();
        tamper_state = doorApi.doorTamperDetect();
        exit_state = doorApi.doorExitButtonDetect();
        updateDetectState();


    }

    private void updateDetectState(){
        tvDevSn.setText(getString(R.string.tamper_button)+":"
                +(tamper_state==1?getString(R.string.button_on):getString(R.string.button_off))
                +" "+getString(R.string.exit_button)+":"+(exit_state==1?getString(R.string.button_on):getString(R.string.button_off)));
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        initViews();
        initListener();
        initDevInfo();
        requestPermissions();


    }

    private void requestPermissions() {
        EasyPermission easyPermission = new EasyPermission(this);
        if (easyPermission.manage_storage(MainActivity.this)) {
            easyPermission.storageAndCamera(new EasyPermission.IPermissionResult() {
                @Override
                public void result(boolean allGranted) {
                    if (allGranted) {
                        permissionOk = true;
                    } else {
                        permissionOk = false;
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(MainActivity.this, "未授权", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                }
            });
        }
    }


    @Override
    public void onClick(View view) {
        if(!permissionOk){
            Toast.makeText(MainActivity.this, "未授权", Toast.LENGTH_SHORT).show();
            requestPermissions();
            return;
        }
        switch (view.getId()){

            case R.id.ll_wiegand:


                startActivity(new Intent(MainActivity.this, WiegandActivity.class));
                break;
            case R.id.ll_finger:

                startActivity(new Intent(MainActivity.this, FingerPrintWithDBActivity.class));
                break;

            case R.id.ll_door:

                startActivity(new Intent(MainActivity.this, DoorActivity.class));
                break;
            case R.id.ll_iris:

                startActivity(new Intent(MainActivity.this, IrisMainActivity.class));
                break;

            case R.id.ll_nfc:

                startActivity(new Intent(MainActivity.this, NfcActivity.class));
                break;
            case R.id.ll_rs232:
                startActivity(new Intent(MainActivity.this, Rs232Activity.class));
                break;
            case R.id.ll_rs485:
                startActivity(new Intent(MainActivity.this, Rs485Activity.class));
                break;
            case R.id.ll_led:
                startActivity(new Intent(MainActivity.this, LedActivity.class));
                break;
            case R.id.ll_face:
                try{
                    Intent intent = new Intent();
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    ComponentName comp = new ComponentName("megvii.testfacepass", "megvii.testfacepass.SplashActivity");
                    intent.setComponent(comp);
                     startActivity(intent);
                }catch (Exception e){
                    Toast.makeText(MainActivity.this,"please install app",Toast.LENGTH_SHORT).show();
                }

                break;
        }
    }

    private BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if(action.equals(DoorApi.HBYAPI_ACTION_TAMPER_ALARM)){
                tamper_state = intent.getIntExtra("state",0);
                //state=1 开，0=关
                Toast.makeText(MainActivity.this,"HBYAPI_ACTION_TAMPER_ALARM:"+tamper_state,Toast.LENGTH_SHORT).show();
            }
            else if(action.equals(DoorApi.HBYAPI_ACTION_EXIT_BUTTON)){
                //state=1 按下，0=抬起
                exit_state = intent.getIntExtra("state",0);
                Toast.makeText(MainActivity.this,"HBYAPI_ACTION_EXIT_BUTTON:"+exit_state,Toast.LENGTH_SHORT).show();
            }
            updateDetectState();
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("hello","onResume");
        IntentFilter filter = new IntentFilter();
        filter.addAction(DoorApi.HBYAPI_ACTION_TAMPER_ALARM);
        filter.addAction(DoorApi.HBYAPI_ACTION_EXIT_BUTTON);
        registerReceiver(broadcastReceiver,filter);

    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d("hello","onStop");

        unregisterReceiver(broadcastReceiver);
    }


    @Override
    protected void onPause() {
        super.onPause();
        Log.d("hello","onPause");
    }

    @Override
    protected void onDestroy() {
        Log.d("hello","onDestroy");
        super.onDestroy();
    }
}



