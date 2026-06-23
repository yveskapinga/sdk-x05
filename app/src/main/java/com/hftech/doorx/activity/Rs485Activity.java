package com.hftech.doorx.activity;

import android.hibory.CommonApi;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.eyecool.irissdk_uvc.R;

public class Rs485Activity extends AppCompatActivity implements View.OnClickListener {
    private static final String TAG = Rs485Activity.class.getSimpleName();
    private CommonApi mCommonApi = null;
    private volatile boolean isStart = false;
    private String COM_RS232 = "/dev/ttyS1"; //RS232:ttyS0    RS485:ttyS1
    private final int MAX_RECV_BUF_SIZE = 512;
    private int mComFd = -1;
    private RecvThread recvThread = null;

    private Button btnOpen, btnClose,btnSend ;
    private Toolbar toolbar;
    private EditText etSend;
    private TextView tvRecv;
    private TextView tvState;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rs485);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        mCommonApi = new CommonApi();
        initViews();
    }

    private void initViews(){
        toolbar = (Toolbar)this.findViewById(R.id.toolbar);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        tvRecv = (TextView) this.findViewById(R.id.tv_recv);
        tvState = (TextView) this.findViewById(R.id.tv_state);
        etSend = (EditText) this.findViewById(R.id.et_send);

        btnOpen =(Button)this.findViewById(R.id.btn_open);
        btnOpen.setOnClickListener(this);
        btnClose =(Button)this.findViewById(R.id.btn_close);
        btnClose.setOnClickListener(this);
        btnSend =(Button)this.findViewById(R.id.btn_send);
        btnSend.setOnClickListener(this);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Rs485Activity.this.finish();
            }
        });

    }

    private boolean open (){
        mComFd = mCommonApi.openCom(COM_RS232, 115200, 8, 'N', 1);
        if (mComFd < 0) {
            Log.e(TAG, "open com[" + COM_RS232 + "] failed!");
            return false;
        }
        return true;
    }

    private void close (){
        if (mComFd > 0) {
            mCommonApi.closeCom(mComFd);
        }
    }

    public void sendData(byte[]data,int len){
        if (mCommonApi != null && mComFd > 0) {
            mCommonApi.writeCom(mComFd, data, len);
        }
    }

    public int send(String str){
        if(TextUtils.isEmpty(str)) return -1;
        byte[]data = str.getBytes();
        if (mCommonApi != null && mComFd > 0) {
            return  mCommonApi.writeCom(mComFd, data, data.length);
        }
        return -1;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()){
            case R.id.btn_open:
                if(open()){
                    //open recv
                    //recvThread = new RecvThread();
                    //recvThread.setStart(true);
                    //recvThread.start();

                    tvState.setText("Open Success");
                    btnOpen.setEnabled(false);
                }else{
                    tvState.setText("Open Failed");
                    btnOpen.setEnabled(true);
                }

                break;
            case R.id.btn_close:
                close();
                //if(recvThread!=null){
                //    recvThread.setStart(false);
                //}
                btnOpen.setEnabled(true);
                break;
            case R.id.btn_send:
                String str = etSend.getText().toString();
                int result = send(str);
                if(result > 0){
                    tvState.setText("Send Success");
                }else{
                    tvState.setText("Send Failed");
                }
                break;
        }
    }

    private class RecvThread extends Thread {

        private volatile boolean isStartThread = false;

        public boolean isStart() {
            return isStartThread;
        }

        public void setStart(boolean start) {
            isStartThread = start;
        }

        @Override
        public void run() {
            int ret = 0;
            byte[] buf = new byte[MAX_RECV_BUF_SIZE + 1];

            while (isStartThread) {
                ret = mCommonApi.readComEx(mComFd, buf, MAX_RECV_BUF_SIZE, 0, 0);
                if (ret <= 0) {
                    try {
                        sleep(10);
                    } catch (InterruptedException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                    continue;
                }

                try {
                    byte[] mData = new byte[ret];
                    System.arraycopy(buf, 0, mData, 0, ret);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            //show data
                            tvRecv.append(""+new String(mData)+"\n");
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    continue;
                }

            }
            Log.d(TAG,"Com recv thread[" + getId() + "] exit!!!!!!!!!");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        close();
        if(recvThread!=null){
            recvThread.setStart(false);
        }
    }
}
