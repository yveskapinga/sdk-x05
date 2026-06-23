package com.hftech.doorx.activity;


import android.hibory.CommonApi;
import android.hibory.Conversion;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.eyecool.irissdk_uvc.R;

import java.nio.ByteBuffer;


public class WiegandActivity extends AppCompatActivity implements View.OnClickListener {

    private String TAG = WiegandActivity.class.getSimpleName();
    private TextView tvState, tvRecv, cu;
    private EditText etSend;
    private Button btnOpen, btnClose,btnSend ;
    private RadioGroup rgFormat;
    private Toolbar toolbar;

    private CommonApi commonApi;
    private WiegandReadThread wiegandReadThread;
    private int WIEGAND_26 = 26;
    private int WIEGAND_34 = 34;
    private int WIEGAND_56 = 56;
    private int WIEGAND_58 = 58;
    private int WIEGAND_64 = 64;
    private int WIEGAND_66 = 66;
    private int WIEGAND_72 = 72;
    private int mCurrentFormat = 34;  //WG26-26   WG34-34 WG56-56  WG64-64

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_wiegand);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        initViews();

        commonApi = new CommonApi();

    }

    private void initViews(){
        toolbar = (Toolbar)this.findViewById(R.id.toolbar);
        btnOpen = (Button)this.findViewById(R.id.btn_open);
        btnOpen.setOnClickListener(this);
        btnClose = (Button)this.findViewById(R.id.btn_close);
        btnClose.setOnClickListener(this);
        btnSend = (Button)this.findViewById(R.id.btn_send);
        btnSend.setOnClickListener(this);

        rgFormat = (RadioGroup)this.findViewById(R.id.rg_format);
        etSend = (EditText) this.findViewById(R.id.et_send);

        tvState = (TextView)this.findViewById(R.id.tv_state);
        tvRecv  = (TextView)this.findViewById(R.id.tv_read);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                WiegandActivity.this.finish();
            }
        });

        rgFormat.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i){
                    case R.id.rd_wg26:
                        Log.d("hello","WG26");
                        mCurrentFormat = WIEGAND_26;
                        break;
                    case R.id.rd_wg34:
                        Log.d("hello","WG34");
                        mCurrentFormat = WIEGAND_34;
                        break;
                    case R.id.rd_wg56:
                        Log.d("hello","WG56");
                        mCurrentFormat = WIEGAND_56;
                        break;
                    case R.id.rd_wg58:
                        Log.d("hello","WG58");
                        mCurrentFormat = WIEGAND_58;
                        break;
                    case R.id.rd_wg64:
                        Log.d("hello","W64");
                        mCurrentFormat = WIEGAND_64;
                        break;
                    case R.id.rd_wg66:
                        Log.d("hello","W66");
                        mCurrentFormat = WIEGAND_66;
                        break;
                    case R.id.rd_wg72:
                        Log.d("hello","W72");
                        mCurrentFormat = WIEGAND_72;
                        break;
                }
            }
        });

        btnOpen.setEnabled(true);
        btnClose.setEnabled(false);
        btnSend.setEnabled(false);

    }


    private void wiegandOpen(){
        if(commonApi!=null){
            //1.Open
            int ret = commonApi.wiegandOpen();
            if(ret >= 0){
                //2.Set format
                commonApi.wiegandSetWriteFormat(mCurrentFormat);
                commonApi.wiegandSetReadFormat(mCurrentFormat);
                //3.start read
                wiegandReadThread = new WiegandReadThread();
                wiegandReadThread.startRead();
                tvRecv.setText(getString(R.string.wiegand_reading));

                btnOpen.setEnabled(false);
                btnClose.setEnabled(true);
                btnSend.setEnabled(true);
                rgFormat.setEnabled(false);
                rgFormat.setClickable(false);
                tvState.setText(getString(R.string.commom_open_success));
            }else{
                tvState.setText(getString(R.string.commom_open_fail));
            }

        }
    }
    private void wiegandClose(){
        if(commonApi!=null){
            commonApi.wiegandClose();
        }
        if(wiegandReadThread!=null){
            wiegandReadThread.stopRead();
            wiegandReadThread = null;
        }
        btnOpen.setEnabled(true);
        btnClose.setEnabled(false);
        btnSend.setEnabled(false);
        rgFormat.setEnabled(true);
        rgFormat.setClickable(true);
        tvState.setText("");
        tvRecv.setText("");
    }

    public static byte[] longToBytes(long x) {
        ByteBuffer buffer = ByteBuffer.allocate(8);
        buffer.putLong(0, x); return buffer.array();
    }

    public static long bytesToLong(byte[] data,int len){
        int i;
        long ml = 0;
        for(i = 0 ; i <len ;i++){
            ml = ml|((long)data[i]& 0xFF) << (len*8-8*(i+1)) ;
        }
        return ml;
    }
    private void wiegandSend(){
        String str = etSend.getText().toString().trim();
        if(TextUtils.isEmpty(str)){
            Toast.makeText(WiegandActivity.this,getString(R.string.commom_operation_fail),Toast.LENGTH_SHORT).show();
            return;
        }
        
        //byte[]data = longToBytes(Long.valueOf(str));
        byte[]data = Conversion.HexString2Bytes(str);
        Log.d(TAG, "wiegandSend: "+Conversion.Bytes2HexString(data));
        if(commonApi!=null){
            commonApi.wiegandWrite(data,data.length);
        }
    }


    private class  WiegandReadThread extends Thread{
        private boolean isStart;
        public void startRead(){
            this.isStart = true;
            Log.d(TAG,"WiegandReadThread start");
            this.start();

        }
        public void stopRead(){
            this.isStart = false;
        }
        @Override
        public void run() {
            super.run();
            while (isStart){
                if(commonApi==null){
                    isStart = false;
                    break;
                }
                byte[] data = new byte[16];
                int ret = commonApi.wiegandRead(data,data.length);
                //Log.d(TAG,"wiegandRead:"+ret);
                if(ret > 0){
                    byte recv[] = new byte[ret];
                    System.arraycopy(data,0,recv,0,ret);
                    Log.d(TAG,"wiegand recv:"+Conversion.Bytes2HexString(recv));
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if(tvRecv!=null){
                                //tvRecv.setText(Conversion.Bytes2HexString(recv)+"\n"+bytesToLong(recv,recv.length));
                                tvRecv.setText(Conversion.Bytes2HexString(recv));
                            }
                        }
                    });
                }else{

                }
                try{
                    Thread.sleep(100);
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public void onClick(View view) {
        // TODO Auto-generated method vstub
        switch (view.getId()){
            case R.id.btn_open:
                wiegandOpen();
                break;

            case R.id.btn_close:
                wiegandClose();
                break;
            case R.id.btn_send:
                wiegandSend();
                break;
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onStop() {
        super.onStop();
        //wiegandClose();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(wiegandReadThread!=null){
            wiegandReadThread.stopRead();
        }
        if(commonApi!=null){
            commonApi.wiegandClose();
        }
    }
}
