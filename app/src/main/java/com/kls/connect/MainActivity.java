package com.kls.connect;
import android.app.Activity;
import android.os.Bundle;
import android.net.Uri;
import android.util.Base64;
import android.widget.*;
import android.text.InputType;
import java.net.*;
import java.io.*;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import org.json.*;
import java.nio.charset.StandardCharsets;
public class MainActivity extends Activity {
 volatile boolean running; volatile ServerSocket server; volatile Socket peer; TextView status; EditText input;
 static byte[] mac(byte[] k,String label,byte[]... parts)throws Exception{Mac m=Mac.getInstance("HmacSHA256");m.init(new SecretKeySpec(k,"HmacSHA256"));m.update(label.getBytes(StandardCharsets.US_ASCII));for(byte[] p:parts)m.update(p);return m.doFinal();}
 static String b64(byte[] b){return Base64.encodeToString(b,Base64.NO_WRAP);}
 static byte[] dec(String s){return Base64.decode(s,Base64.DEFAULT);}
 static String line(InputStream in,int max)throws Exception{ByteArrayOutputStream b=new ByteArrayOutputStream();for(int i=0;i<=max;i++){int x=in.read();if(x<0)throw new EOFException();if(x==10)return b.toString("UTF-8");if(i==max)throw new IOException("Mensagem longa");b.write(x);}throw new IOException();}
 static void send(OutputStream out,String s)throws Exception{out.write((s+"\n").getBytes(StandardCharsets.UTF_8));out.flush();}
 static byte[] crypt(int mode,byte[] key,long count,byte[] data)throws Exception{byte[] nonce=new byte[12];java.nio.ByteBuffer.wrap(nonce).putLong(4,count);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(mode,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,nonce));return c.doFinal(data);}
 void show(String s){runOnUiThread(()->status.setText(s));}
 @Override public void onCreate(Bundle b){super.onCreate(b);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(32,64,32,32);root.setBackgroundColor(0xff101010);TextView title=new TextView(this);title.setText("KLS CONNECT");title.setTextColor(0xffe8be65);title.setTextSize(30);root.addView(title);status=new TextView(this);status.setText("Cole o conteúdo do QR da multimídia. Use a mesma rede Wi-Fi.");root.addView(status);input=new EditText(this);input.setHint("Endereço do QR");input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);root.addView(input);Button start=new Button(this);start.setText("Vincular");root.addView(start);start.setOnClickListener(v->{if(running)return;try{Uri u=Uri.parse(input.getText().toString().trim());if(!"litedash".equals(u.getScheme())||!"link".equals(u.getHost())||!"1".equals(u.getQueryParameter("v")))throw new Exception();String id=u.getQueryParameter("id");byte[] k=Base64.decode(u.getQueryParameter("k"),Base64.URL_SAFE|Base64.NO_WRAP);if(id==null||!id.matches("[0-9a-f]{16}")||k.length!=32)throw new Exception();input.setText("");running=true;new Thread(()->listen(id,k)).start();}catch(Exception e){show("QR inválido");}});Button stop=new Button(this);stop.setText("Desconectar");root.addView(stop);stop.setOnClickListener(v->stop());setContentView(root);}
 void listen(String id,byte[] key){try(ServerSocket ss=new ServerSocket(47600)){server=ss;show("Aguardando KLSLauncher na rede local");while(running){try(Socket s=ss.accept()){peer=s;if(!running)break;s.setSoTimeout(10000);InputStream in=new BufferedInputStream(s.getInputStream());OutputStream out=s.getOutputStream();JSONObject h=new JSONObject(line(in,1024));if(!"hello".equals(h.optString("t"))||h.optInt("v")!=1||!id.equals(h.optString("id")))continue;byte[] nc=dec(h.getString("nc")),ns=new byte[16];if(nc.length!=16)continue;new SecureRandom().nextBytes(ns);send(out,new JSONObject().put("t","hello").put("v",1).put("ns",b64(ns)).put("mac",b64(mac(key,"LD-LINK-1 srv",nc,ns))).toString());JSONObject a=new JSONObject(line(in,1024));if(!"auth".equals(a.optString("t"))||!MessageDigest.isEqual(dec(a.getString("mac")),mac(key,"LD-LINK-1 cli",nc,ns)))continue;byte[] tx=mac(key,"LD-LINK-1 s2c",nc,ns),rx=mac(key,"LD-LINK-1 c2s",nc,ns);long sent=0,received=0;send(out,b64(crypt(Cipher.ENCRYPT_MODE,tx,sent++,new JSONObject().put("t","info").put("name","KLS Connect").put("app","0.2.0").put("caps",new JSONArray()).toString().getBytes(StandardCharsets.UTF_8))));show("Conexão autenticada");s.setSoTimeout(60000);while(running){JSONObject msg=new JSONObject(new String(crypt(Cipher.DECRYPT_MODE,rx,received++,dec(line(in,262144))),StandardCharsets.UTF_8));if("bye".equals(msg.optString("t")))break;if("ping".equals(msg.optString("t")))send(out,b64(crypt(Cipher.ENCRYPT_MODE,tx,sent++,new JSONObject().put("t","pong").toString().getBytes(StandardCharsets.UTF_8))));}}catch(Exception e){if(running)show("Aguardando reconexão");}}}catch(Exception e){show("Não foi possível abrir a conexão");}finally{running=false;java.util.Arrays.fill(key,(byte)0);}}
 void stop(){running=false;try{if(peer!=null)peer.close();}catch(Exception ignored){}try{if(server!=null)server.close();}catch(Exception ignored){}show("Desconectado");}
 @Override protected void onDestroy(){stop();super.onDestroy();}
}
