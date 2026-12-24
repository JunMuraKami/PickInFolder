package org.pickinfolder;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Parcelable;
import android.provider.DocumentsContract;
import android.widget.Toast;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** 画像・動画の選択を、写真選択ツールからフォルダをたどる画面（OPEN_DOCUMENT）に置き換える。 */
public class Hook implements IXposedHookLoadPackage {
    private static final String PICK_IMAGES = "android.provider.action.PICK_IMAGES";
    private static final String PICK_IMAGES_GMS = "com.google.android.gms.provider.action.PICK_IMAGES";
    private static final String EXTRA_MAX = "android.provider.extra.PICK_IMAGES_MAX";
    private static final String EXTRA_MAX_GMS = "com.google.android.gms.provider.extra.PICK_IMAGES_MAX";
    private static final String STORAGE = "com.android.externalstorage.documents";
    private static final String PREFS = "org.pickinfolder";

    /** 置き換えた選択の、要求番号 → 選べる枚数。0 は制限なし。 */
    private final Map<Integer, Integer> limits = new ConcurrentHashMap<>();

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        // 同じプロセスに複数のパッケージが読み込まれても、フックは1回だけ
        if (!p.isFirstApplication || "android".equals(p.packageName)) return;
        XposedBridge.hookAllMethods(Instrumentation.class, "execStartActivity", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam m) {
                try {
                    onStart(m.args);
                } catch (Throwable t) { // 失敗しても元の画面が開くだけにする
                    XposedBridge.log(t);
                }
            }
        });
        XposedBridge.hookAllMethods(Activity.class, "dispatchActivityResult", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam m) {
                try {
                    // (String who, int requestCode, int resultCode, Intent data, ...)
                    Integer max = limits.remove((Integer) m.args[1]);
                    if (max != null && m.args[3] instanceof Intent data) onResult((Activity) m.thisObject, data, max);
                } catch (Throwable t) {
                    XposedBridge.log(t);
                }
            }
        });
    }

    private void onStart(Object[] args) {
        for (int i = 0; i < args.length; i++) {
            if (!(args[i] instanceof Intent)) continue;
            Context c = (Context) args[0];
            Intent original = (Intent) args[i], now = replace(c, original);
            if (now == null) return;
            args[i] = now;
            if (i + 1 < args.length && args[i + 1] instanceof Integer code && code >= 0) limits.put(code, max(original));
            return;
        }
    }

    /** 置き換え後の Intent。対象外なら null。 */
    private static Intent replace(Context c, Intent i) {
        if (Intent.ACTION_CHOOSER.equals(i.getAction())) {
            Parcelable inner = i.getParcelableExtra(Intent.EXTRA_INTENT);
            Intent now = inner instanceof Intent ? replace(c, (Intent) inner) : null;
            if (now == null) return null;
            // カメラなど他の選択肢がある場合は、選択肢の画面を残す
            return i.hasExtra(Intent.EXTRA_INITIAL_INTENTS) ? new Intent(i).putExtra(Intent.EXTRA_INTENT, now) : now;
        }
        boolean picker = isPicker(i);
        if (!picker && !(Intent.ACTION_GET_CONTENT.equals(i.getAction()) && i.getComponent() == null && i.getPackage() == null)) return null;

        String[] types = i.getStringArrayExtra(Intent.EXTRA_MIME_TYPES);
        if (types == null || types.length == 0) {
            types = i.getType() != null ? new String[]{i.getType()} : picker ? new String[]{"image/*", "video/*"} : new String[0];
        }
        if (types.length == 0) return null;
        for (String t : types) if (t == null || !(t.startsWith("image/") || t.startsWith("video/"))) return null;

        Intent now = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType(types.length == 1 ? types[0] : "*/*")
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, picker ? max(i) != 1 : i.getBooleanExtra(Intent.EXTRA_ALLOW_MULTIPLE, false))
                .putExtra(Intent.EXTRA_LOCAL_ONLY, i.getBooleanExtra(Intent.EXTRA_LOCAL_ONLY, false))
                .putExtra(DocumentsContract.EXTRA_INITIAL_URI, DocumentsContract.buildDocumentUri(STORAGE,
                        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("folder", "primary:")));
        if (types.length > 1) now.putExtra(Intent.EXTRA_MIME_TYPES, types);
        return now;
    }

    private static boolean isPicker(Intent i) {
        return PICK_IMAGES.equals(i.getAction()) || PICK_IMAGES_GMS.equals(i.getAction());
    }

    private static int max(Intent i) {
        return isPicker(i) ? Math.max(1, i.getIntExtra(EXTRA_MAX, i.getIntExtra(EXTRA_MAX_GMS, 1))) : 0;
    }

    private static void onResult(Activity a, Intent data, int max) {
        ClipData clip = data.getClipData();
        Uri first = clip != null && clip.getItemCount() > 0 ? clip.getItemAt(0).getUri() : data.getData();
        if (first == null) return;
        rememberFolder(a, first);
        if (max <= 1) return;
        // 写真選択ツールと同じく、複数選択の結果は必ず ClipData に入れ、上限を超えた分は外す
        ClipData out = ClipData.newRawUri(null, first);
        int n = clip == null ? 1 : clip.getItemCount();
        for (int k = 1; k < Math.min(n, max); k++) out.addItem(clip.getItemAt(k));
        data.setClipData(out);
        if (n > max) Toast.makeText(a, limitMessage(a, max), Toast.LENGTH_LONG).show();
    }

    /** 対象アプリの中で動くため、モジュールの文字列リソースは使えない。 */
    private static String limitMessage(Context c, int max) {
        return "ja".equals(c.getResources().getConfiguration().getLocales().get(0).getLanguage())
                ? "選べるのは" + max + "枚までのため、先頭の" + max + "枚だけ使います"
                : "Only the first " + max + " items are used (limit: " + max + ")";
    }

    private static void rememberFolder(Context c, Uri u) {
        if (!STORAGE.equals(u.getAuthority())) return;
        String id = DocumentsContract.getDocumentId(u); // 例: primary:DCIM/Camera/a.jpg
        int cut = Math.max(id.lastIndexOf('/'), id.indexOf(':') + 1);
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("folder", id.substring(0, cut)).apply();
    }
}
