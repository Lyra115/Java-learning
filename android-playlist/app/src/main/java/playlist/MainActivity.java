package playlist;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import java.util.*;
import org.json.*;

public class MainActivity extends Activity {
    static final int INK=0xff202042, MINT=0xffabf7cf, PAPER=0xfff5f5fc, GRAY=0xff60617a;
    ArrayList<Playlist> lists=new ArrayList<>();
    Playlist current;
    String artist;
    int pending;
    LinearLayout page;

    public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(INK);
        getWindow().setNavigationBarColor(INK);
        if(state!=null) { pending=state.getInt("pending"); artist=state.getString("artist"); }
        load();
        render();
    }
    protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        out.putInt("pending",pending);
        out.putString("artist",artist);
    }
    SongRecord song(String title,String by,int m,int s,String file){
        SongRecord r=new SongRecord();
        r.setTitle(title); r.setArtist(by); r.setMinute(m); r.setSecond(s); r.setFilename(file);
        return r;
    }
    SharedPreferences prefs(){return getSharedPreferences("library",MODE_PRIVATE);}
    void load(){
        try {
            JSONArray data=new JSONArray(prefs().getString("lists","[]"));
            for(int i=0;i<data.length();i++){
                JSONArray items=data.getJSONArray(i);
                Playlist p=new Playlist(items.getString(0));
                for(int j=1;j<items.length();j++){
                    JSONArray t=items.getJSONArray(j);
                    p.addSong(song(t.getString(0),t.getString(1),t.getInt(2),t.getInt(3),t.getString(4)),j);
                }
                lists.add(p);
            }
            if(lists.isEmpty()){
                Playlist p=new Playlist("After class");
                p.addSong(song("Window Seat","Iris Vale",0,12,"demo"),1);
                p.addSong(song("Tidal Lines","North Garden",4,8,""),2);
                p.addSong(song("Last Tram","Iris Vale",2,51,""),3);
                lists.add(p);
            }
            current=lists.get(prefs().getInt("selected",0));
        } catch(Exception e){toast("Could not read saved playlists"); lists.clear(); lists.add(current=new Playlist("Library"));}
    }
    void save(){
        JSONArray data=new JSONArray();
        for(Playlist p:lists){
            JSONArray items=new JSONArray().put(p.getName());
            for(int i=1;i<=p.size();i++){
                SongRecord r=p.getSong(i);
                items.put(new JSONArray().put(r.getTitle()).put(r.getArtist()).put(r.getMinute()).put(r.getSecond()).put(r.getFilename()));
            }
            data.put(items);
        }
        prefs().edit().putString("lists",data.toString()).putInt("selected",lists.indexOf(current)).apply();
        artist=null;
        render();
    }
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    LinearLayout box(boolean vertical,int pad){
        LinearLayout b=new LinearLayout(this);
        b.setOrientation(vertical?1:0);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setPadding(dp(pad),dp(pad),dp(pad),dp(pad));
        return b;
    }
    void fill(View v,int color,int radius){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color); bg.setCornerRadius(dp(radius)); v.setBackground(bg);
    }
    TextView label(LinearLayout b,String s,int size,int color,boolean bold){
        TextView v=new TextView(this);
        v.setText(s); v.setTextSize(size); v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setPadding(0,dp(3),0,dp(3)); b.addView(v);return v;
    }
    void flex(View v){v.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));}
    void action(LinearLayout b,String s,int bg,int fg,Runnable task){
        TextView v=label(b,s,15,fg,true);
        v.setGravity(Gravity.CENTER); v.setMinHeight(dp(48)); fill(v,bg,14);
        v.setOnClickListener(x->task.run()); flex(v);
    }
    void gap(LinearLayout b,int n){b.addView(new Space(this),dp(n),dp(n));}
    String duration(long sec){return String.format(Locale.US,"%d:%02d",sec/60,sec%60);}
    long seconds(SongRecord r){return 60L*r.getMinute()+r.getSecond();}
    void render(){
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(PAPER);
        page=box(true,18); scroll.addView(page); setContentView(scroll);
        LinearLayout hero=box(true,20); fill(hero,INK,22); page.addView(hero);
        label(hero,"▮  ▎▌  ▍     PLAYLIST LAB",13,MINT,true);
        gap(hero,18);
        label(hero,current.getName(),30,Color.WHITE,true);
        long total=0;
        TreeSet<String> names=new TreeSet<>();
        for(int i=1;i<=current.size();i++){
            SongRecord r=current.getSong(i); total+=seconds(r); names.add(r.getArtist());
        }
        label(hero,current.size()+" / 50 tracks     •     "+duration(total)+" total",15,0xffdadaf7,false);
        gap(hero,18);
        LinearLayout bar=box(false,0); hero.addView(bar);
        action(bar,"＋ Add track",MINT,INK,this::add);
        gap(bar,10); action(bar,"Playlists  ▾",0xff44446a,Color.WHITE,this::manage);
        gap(page,16);
        LinearLayout tools=box(false,0); page.addView(tools);
        flex(label(tools,artist==null?"All tracks":artist,19,INK,true));
        action(tools,artist==null?"Filter by artist":"Clear filter",0xffe6e4ff,INK,()->{
            if(artist!=null){artist=null;render();}
            else if(names.isEmpty())toast("Add a track first");
            else choose("Filter by artist",names.toArray(new String[0]),s->{artist=s;render();});
        });
        if(current.size()==0)label(page,"Add your first track above.",16,GRAY,false);
        for(int i=1;i<=current.size();i++){
            final int pos=i;
            SongRecord r=current.getSong(i);
            if(artist!=null&&!artist.equals(r.getArtist()))continue;
            gap(page,10);
            LinearLayout row=box(false,14); page.addView(row); fill(row,Color.WHITE,16);
            TextView num=label(row,String.format(Locale.US,"%02d",i),15,INK,true);
            num.setGravity(Gravity.CENTER);num.setWidth(dp(42));num.setHeight(dp(46));
            fill(num,new int[]{0xffe6e4ff,MINT,0xffffdfce}[(i-1)%3],12);
            gap(row,12);
            LinearLayout info=box(true,0);row.addView(info);flex(info);
            label(info,r.getTitle(),17,INK,true); label(info,r.getArtist() + (r.getFilename().isEmpty() ? "" : "  •  ▶ Play"),14,GRAY,false);
            label(row,duration(seconds(r))+"  ›",15,GRAY,true);
            row.setOnClickListener(v->details(pos));
        }
        gap(page,14);label(page,"Tap a track for details, playback or removal.",13,GRAY,false);
    }

    interface Pick {void accept(String name);}
    void choose(String title,String[] options,Pick pick){
        new AlertDialog.Builder(this).setTitle(title).setItems(options,(d,i)->pick.accept(options[i])).show();
    }
    EditText field(LinearLayout form,String hint,String value){
        EditText e=new EditText(this);e.setSingleLine();e.setHint(hint);
        if(value!=null){e.setInputType(InputType.TYPE_CLASS_NUMBER);e.setText(value);}
        form.addView(e);return e;
    }
    void prompt(String title,LinearLayout form,Runnable submit){
        ScrollView sc=new ScrollView(this);sc.addView(form);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(title).setView(sc)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",null).show();
        dialog.getButton(-1).setOnClickListener(v->{
            try{submit.run();dialog.dismiss();save();}
            catch(NumberFormatException ex){toast("Enter whole numbers for time and position");}
            catch(IllegalArgumentException ex){toast(ex.getMessage());}
        });
    }
    String value(EditText e){return e.getText().toString().trim();}
    void add(){
        if(current.size()==Playlist.max){toast("Playlist full (50 tracks)");return;}
        LinearLayout f=box(true,20);
        EditText title=field(f,"Track title",null),by=field(f,"Artist",null);
        label(f,"Minutes                   Seconds (0–59)",14,GRAY,true);
        LinearLayout time=box(false,0);f.addView(time);
        EditText min=field(time,"Min","0"),sec=field(time,"Sec","0"); flex(min);flex(sec);
        label(f,"Insert at position (1–"+(current.size()+1)+")",14,GRAY,true);
        EditText pos=field(f,"Position",""+(current.size()+1));
        prompt("Add track",f,()->{
            if(value(title).isEmpty()||value(by).isEmpty())throw new IllegalArgumentException("Enter a title and artist");
            SongRecord r=song(value(title),value(by),Integer.parseInt(value(min)),Integer.parseInt(value(sec)),"");
            try{current.addSong(r,Integer.parseInt(value(pos)));}
            catch(FullPlaylistException e){throw new IllegalArgumentException(e.getMessage());}
        });
    }
    void manage(){
        choose("Playlists",new String[]{"Switch playlist","New playlist","Copy current","Compare with…"},op->{
            if(op.startsWith("Switch")||op.startsWith("Compare")){
                String[] names=new String[lists.size()];
                for(int i=0;i<names.length;i++)names[i]=lists.get(i).getName();
                choose(op,names,name->{
                    for(Playlist p:lists)if(p.getName().equals(name)){
                        if(op.startsWith("Switch")){current=p;save();}
                        else toast(current.equals(p)?"Same tracks in the same order":"The playlists differ");
                        break;
                    }
                });
            }else{
                LinearLayout f=box(true,18); EditText name=field(f,"Playlist name",null);
                prompt(op,f,()->{
                    if(value(name).isEmpty())throw new IllegalArgumentException("Enter a name");
                    for(Playlist p:lists)if(p.getName().equalsIgnoreCase(value(name)))throw new IllegalArgumentException("Name already in use");
                    current=op.startsWith("Copy")?(Playlist)current.clone():new Playlist();
                    current.setName(value(name));lists.add(current);
                });
            }
        });
    }
    void details(int pos){
        SongRecord r=current.getSong(pos);
        AlertDialog.Builder d=new AlertDialog.Builder(this).setTitle(pos+". "+r.getTitle())
            .setMessage(r.getArtist()+"   •   "+duration(seconds(r)))
            .setNegativeButton("Remove",(a,b)->new AlertDialog.Builder(this).setTitle("Remove this track?")
                .setNegativeButton("Cancel",null).setPositiveButton("Remove",(x,y)->{current.removeSong(pos);save();}).show())
            .setNeutralButton("Attach audio",(a,b)->{
                pending=pos;
                try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*"),1);}
                catch(ActivityNotFoundException e){toast("File picker unavailable");}
            });
        if(!r.getFilename().isEmpty())d.setPositiveButton("Play",(a,b)->{
            play(r);
        });
        d.show();
    }
    private android.media.MediaPlayer player;
    private AlertDialog playback;
    private void stopAudio(){
        if(player!=null){ player.release(); player=null; }
        if(playback!=null && playback.isShowing()) playback.dismiss();
        playback=null;
    }
    @Override protected void onStop(){
        stopAudio();
        super.onStop();
    }
    private void play(SongRecord track){
        stopAudio();
        player=new android.media.MediaPlayer();
        try{
            if("demo".equals(track.getFilename())){
                try(android.content.res.AssetFileDescriptor fd=getAssets().openFd("window.wav")){
                    player.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());
                }
            }else player.setDataSource(this,Uri.parse(track.getFilename()));
            playback=new AlertDialog.Builder(this).setTitle(track.getTitle())
                .setMessage("Loading audio…").setPositiveButton("Stop",null)
                .setOnDismissListener(d->{if(d==playback)stopAudio();}).show();
            player.setOnPreparedListener(mp->{
                if(player==mp){mp.start();playback.setMessage("Now playing  •  "+track.getArtist());}
            });
            player.setOnCompletionListener(mp->{if(player==mp)stopAudio();});
            player.setOnErrorListener((mp,what,extra)->{
                if(player==mp){stopAudio();toast("Cannot play audio. Attach a different file.");}
                return true;
            });
            player.prepareAsync();
        }catch(Exception e){stopAudio();toast("Audio unavailable. Attach a local file.");}
    }
    protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(code==1&&result==RESULT_OK&&data!=null&&data.getData()!=null){
            Uri uri=data.getData();
            try{
                getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
                current.getSong(pending).setFilename(uri.toString()); save();toast("Audio attached");
            }catch(RuntimeException e){toast("Choose a local audio file with lasting read access");}
        }
    }
}
