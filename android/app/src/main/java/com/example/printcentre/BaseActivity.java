package com.example.printcentre;
import androidx.appcompat.app.AppCompatActivity;import android.os.Bundle;import android.view.*;import android.widget.*;
public class BaseActivity extends AppCompatActivity {
 protected TextView heading,subtitle,info; protected EditText f1,f2,f3; protected Button b1,b2,b3; protected ProgressBar progress; protected ListView list;
 protected void screen(String title){setContentView(R.layout.activity_screen);heading=findViewById(R.id.heading);subtitle=findViewById(R.id.subtitle);info=findViewById(R.id.info);f1=findViewById(R.id.field1);f2=findViewById(R.id.field2);f3=findViewById(R.id.field3);b1=findViewById(R.id.action1);b2=findViewById(R.id.action2);b3=findViewById(R.id.action3);progress=findViewById(R.id.progress);list=findViewById(R.id.list);heading.setText(title);}
 protected void busy(boolean on){progress.setVisibility(on?View.VISIBLE:View.GONE);b1.setEnabled(!on);b2.setEnabled(!on);b3.setEnabled(!on);} protected String val(EditText e){return e.getText().toString().trim();} protected void hide(EditText...es){for(EditText e:es)e.setVisibility(View.GONE);} protected void msg(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
