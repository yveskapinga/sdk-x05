package com.hftech.doorx.activity;


import android.hibory.DoorApi;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.eyecool.irissdk_uvc.R;


public class DoorActivity extends AppCompatActivity implements View.OnClickListener  {


    private Button btnOpen, btnClose ;
    private Toolbar toolbar;
    private EditText etTimeout;

    private DoorApi doorApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_door);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        initViews();

        doorApi = new DoorApi();
        doorApi.doorInit();

    }


    private void initViews(){
        toolbar = (Toolbar)this.findViewById(R.id.toolbar);
        btnOpen = (Button)this.findViewById(R.id.btn_open);
        btnClose = (Button)this.findViewById(R.id.btn_close);
        etTimeout = (EditText) this.findViewById(R.id.et_timeout);


        btnOpen.setOnClickListener(this);
        btnClose.setOnClickListener(this);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DoorActivity.this.finish();
            }
        });

    }

    @Override
    public void onClick(View view) {
        // TODO Auto-generated method vstub
        if( view == btnOpen) {
            String str = etTimeout.getText().toString().trim();
            if(!TextUtils.isEmpty(str)){
                doorApi.doorOpen(Integer.parseInt(str));
            }

        }
        else if(view == btnClose)
        {
            doorApi.doorClose();
        }

    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        doorApi.doorClose();
        doorApi.doorDeinit();
    }
}
