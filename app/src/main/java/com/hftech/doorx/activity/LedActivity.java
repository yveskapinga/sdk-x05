package com.hftech.doorx.activity;

import android.hibory.LedApi;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.eyecool.irissdk_uvc.R;


public class LedActivity extends AppCompatActivity implements View.OnClickListener  {


    private Button btnW;
    private Button btnR;
    private Button btnG;
    private Toolbar toolbar;


    private LedApi ledApi =null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_led);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        initViews();

        ledApi = new LedApi();


    }


    private void initViews(){
        toolbar = (Toolbar)this.findViewById(R.id.toolbar);
        btnW = (Button)this.findViewById(R.id.btn_w);
        btnR = (Button)this.findViewById(R.id.btn_r);
        btnG = (Button)this.findViewById(R.id.btn_g);



        btnW.setOnClickListener(this);
        btnR.setOnClickListener(this);
        btnG.setOnClickListener(this);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                LedActivity.this.finish();
            }
        });

    }

    private void ledCloseAll(){
        ledApi.ledControl(LedApi.GPIO_LED_WHITE,LedApi.LED_OFF);
        ledApi.ledControl(LedApi.GPIO_LED_RED,LedApi.LED_OFF);
        ledApi.ledControl(LedApi.GPIO_LED_GREED,LedApi.LED_OFF);
    }



    @Override
    public void onClick(View view) {
        // TODO Auto-generated method vstub
        if( view == btnW) {
            ledCloseAll();
            ledApi.ledControl(LedApi.GPIO_LED_WHITE,LedApi.LED_ON);
        }
        else if(view == btnR)
        {
            ledCloseAll();
            ledApi.ledControl(LedApi.GPIO_LED_RED,LedApi.LED_ON);
        }
        else if(view == btnG)
        {
            ledCloseAll();
            ledApi.ledControl(LedApi.GPIO_LED_GREED,LedApi.LED_ON);
        }

    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        ledCloseAll();
    }
}
