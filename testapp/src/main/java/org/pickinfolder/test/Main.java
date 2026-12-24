package org.pickinfolder.test;

import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

/** am start --es t <種類> で各方式の選択画面を開き、結果を logcat (PickerTest) に出す。 */
public class Main extends Activity {
    private TextView v;
    @Override protected void onCreate(Bundle b) { super.onCreate(b); v = new TextView(this); v.setPadding(40, 200, 40, 40); setContentView(v); run(getIntent()); }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); run(i); }
    private void run(Intent from) {
        String t = from.getStringExtra("t");
        if (t == null) return;
        Intent get = new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
        Intent pick = new Intent("android.provider.action.PICK_IMAGES");
        Intent i = switch (t) {
            case "pick1" -> pick.setType("image/*");
            case "pick2" -> pick.setType("image/*").putExtra("android.provider.extra.PICK_IMAGES_MAX", 2);
            case "pickall" -> pick;
            case "get" -> get.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            case "chooser" -> Intent.createChooser(get, "選択");
            case "camera" -> Intent.createChooser(get, "選択").putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{new Intent("android.media.action.IMAGE_CAPTURE")});
            case "pdf" -> new Intent(Intent.ACTION_GET_CONTENT).setType("application/pdf").addCategory(Intent.CATEGORY_OPENABLE);
            default -> throw new IllegalArgumentException(t);
        };
        startActivityForResult(i, 7);
    }
    @Override protected void onActivityResult(int q, int r, Intent d) {
        StringBuilder s = new StringBuilder("result=" + r);
        if (d != null) {
            ClipData c = d.getClipData();
            s.append(" data=").append(d.getData()).append(" clip=").append(c == null ? -1 : c.getItemCount());
            for (int k = 0; c != null && k < c.getItemCount(); k++) s.append(read(c.getItemAt(k).getUri()));
            if (c == null && d.getData() != null) s.append(read(d.getData()));
        }
        v.setText(s); Log.i("PickerTest", s.toString());
    }
    private String read(Uri u) {
        try (var in = getContentResolver().openInputStream(u)) { return "\n" + Uri.decode(u.toString()) + " bytes=" + in.readAllBytes().length; }
        catch (Exception e) { return "\n" + u + " " + e; }
    }
}
