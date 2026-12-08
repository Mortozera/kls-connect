package com.kls.connect;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.widget.*;
import android.view.Gravity;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle state) {
 super.onCreate(state);
 LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(32,64,32,32); root.setBackgroundColor(0xff101010);
 TextView title=new TextView(this); title.setText("KLS CONNECT"); title.setTextColor(0xffe8be65); title.setTextSize(30); root.addView(title);
 TextView status=new TextView(this); status.setText("Nenhuma multimídia vinculada"); status.setTextColor(Color.WHITE); status.setTextSize(18); root.addView(status);
 TextView info=new TextView(this); info.setText("A vinculação segura será disponibilizada em uma próxima versão do KLSLauncher."); info.setTextColor(0xffcccccc); info.setPadding(0,24,0,24); root.addView(info);
 setContentView(root);
 }
}
