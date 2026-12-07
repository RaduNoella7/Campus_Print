package com.example.printcentre;
import android.content.*;
public class Session {
 private final SharedPreferences p;
 public Session(Context c){p=c.getSharedPreferences("session",Context.MODE_PRIVATE);}
 public void save(int id,String name,String username,String password,String role){p.edit().putInt("user_id",id).putString("full_name",name).putString("username",username).putString("password",password).putString("role",role).apply();}
 public void clear(){p.edit().clear().apply();} public boolean isLoggedIn(){return p.contains("user_id");}
 public int id(){return p.getInt("user_id",0);} public String name(){return p.getString("full_name","");} public String username(){return p.getString("username","");} public String password(){return p.getString("password","");} public String role(){return p.getString("role","");}
}
